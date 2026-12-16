package r5a05.tp;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
public class AuthController {

    public record ConnexionRequest(String nomUtilisateur, String motDePasse) {}

    private final AuthenticationManager authenticationManager;
    private final TokenGenerator tokenGenerator;

    public AuthController(AuthenticationManager authenticationManager, TokenGenerator tokenGenerator) {
        this.authenticationManager = authenticationManager;
        this.tokenGenerator = tokenGenerator;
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