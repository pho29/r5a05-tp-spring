package r5a05.tp;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Set;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

public interface JoueurRepository extends JpaRepository<Joueur, Integer> {
    boolean existsByNumeroLicence(String numeroLicence);
    boolean existsByNumeroLicenceAndIdJoueurNot(String numeroLicence, Integer idJoueur);
}