package r5a05.tp;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AccesEquipe {

    private final UtilisateurRepository utilisateurRepository;
    private final EquipeRepository equipeRepository;

    public AccesEquipe(UtilisateurRepository utilisateurRepository, EquipeRepository equipeRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.equipeRepository = equipeRepository;
    }

    public Utilisateur utilisateur() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentification requise");
        }
        return utilisateurRepository.findByNomUtilisateur(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur inconnu"));
    }

    public boolean estModerateur(Utilisateur u) {
        return Utilisateur.ROLE_MODERATEUR.equals(u.getRole());
    }

    public boolean peutAcceder(Equipe equipe) {
        Utilisateur u = utilisateur();
        if (estModerateur(u)) {
            return true;
        }
        return u.getEquipe() != null && equipe != null
                && u.getEquipe().getIdEquipe().equals(equipe.getIdEquipe());
    }

    public Integer filtreEquipe(Integer equipeDemandee) {
        Utilisateur u = utilisateur();
        if (estModerateur(u)) {
            return equipeDemandee;
        }
        return equipeDeLEntraineur(u).getIdEquipe();
    }

    public Equipe equipePourCreation(Integer equipeDemandee) {
        Utilisateur u = utilisateur();
        if (estModerateur(u)) {
            if (equipeDemandee == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Un modérateur doit préciser l'équipe avec le paramètre ?equipe=ID");
            }
            return equipeRepository.findById(equipeDemandee)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Équipe introuvable"));
        }
        return equipeDeLEntraineur(u);
    }

    private Equipe equipeDeLEntraineur(Utilisateur u) {
        if (u.getEquipe() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Aucune équipe n'est associée à ce compte");
        }
        return u.getEquipe();
    }
}