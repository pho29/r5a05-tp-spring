package r5a05.tp;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {

    public record ConnexionRequest(String nomUtilisateur, String motDePasse) {}
    public record InscriptionRequest(String nomUtilisateur, String motDePasse, String nomEquipe) {}

    private final AuthenticationManager authenticationManager;
    private final TokenGenerator tokenGenerator;
    private final UtilisateurRepository utilisateurRepository;
    private final EquipeRepository equipeRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager, TokenGenerator tokenGenerator,
                          UtilisateurRepository utilisateurRepository, EquipeRepository equipeRepository,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.tokenGenerator = tokenGenerator;
        this.utilisateurRepository = utilisateurRepository;
        this.equipeRepository = equipeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public JwtDTO login(@RequestBody ConnexionRequest req) {
        if (vide(req.nomUtilisateur()) || vide(req.motDePasse())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "nom_utilisateur et mot_de_passe sont obligatoires");
        }
        try {
            return authentifier(req.nomUtilisateur().trim(), req.motDePasse());
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants incorrects");
        }
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public JwtDTO inscrire(@RequestBody InscriptionRequest req) {
        if (vide(req.nomUtilisateur()) || vide(req.motDePasse()) || vide(req.nomEquipe())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "nom_utilisateur, mot_de_passe et nom_equipe sont obligatoires");
        }
        String nom = req.nomUtilisateur().trim();
        if (nom.length() < 3 || nom.length() > 50) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le nom d'utilisateur doit faire entre 3 et 50 caractères");
        }
        if (req.motDePasse().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Le mot de passe doit faire au moins 8 caractères");
        }
        if (utilisateurRepository.existsByNomUtilisateur(nom)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce nom d'utilisateur existe déjà");
        }

        Equipe equipe = equipeRepository.save(new Equipe(req.nomEquipe().trim()));

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNomUtilisateur(nom);
        utilisateur.setMotDePasse(passwordEncoder.encode(req.motDePasse()));
        utilisateur.setRole(Utilisateur.ROLE_ENTRAINEUR);
        utilisateur.setEquipe(equipe);
        utilisateurRepository.saveAndFlush(utilisateur);

        return authentifier(nom, req.motDePasse());
    }

    private JwtDTO authentifier(String nom, String motDePasse) {
        Authentication authentification = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(nom, motDePasse));
        String token = tokenGenerator.generateJwtToken(authentification);
        List<String> roles = authentification.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList();
        return new JwtDTO(token, authentification.getName(), roles);
    }

    private boolean vide(String s) {
        return s == null || s.isBlank();
    }
}