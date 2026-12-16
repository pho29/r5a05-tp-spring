package r5a05.tp;

import java.util.Locale;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class R505UserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public R505UserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByNomUtilisateur(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu : " + username));
        return User.withUsername(utilisateur.getNomUtilisateur())
                .password(utilisateur.getMotDePasse())
                .roles(utilisateur.getRole().toUpperCase(Locale.ROOT)) // ROLE_ENTRAINEUR ou ROLE_MODERATEUR
                .build();
    }
}