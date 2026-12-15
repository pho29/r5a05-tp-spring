package r5a05.tp;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/matchs/{idMatch}/feuille")
public class FeuilleMatchController {

    public record LigneFeuille(Integer idJoueur, String nomJoueur, String prenomJoueur,
                               String statutParticipation, String roleJoueur) {}

    private final MatchsRepository matchsRepository;
    private final ParticiperRepository participerRepository;

    public FeuilleMatchController(MatchsRepository matchsRepository, ParticiperRepository participerRepository) {
        this.matchsRepository = matchsRepository;
        this.participerRepository = participerRepository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<LigneFeuille> consulter(@PathVariable Integer idMatch) {
        if (!matchsRepository.existsById(idMatch)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match introuvable");
        }
        return participerRepository.findByMatchIdMatch(idMatch)
                .stream()
                .map(this::versLigne)
                .toList();
    }

    private LigneFeuille versLigne(Participer p) {
        Joueur j = p.getJoueur();
        return new LigneFeuille(j.getIdJoueur(), j.getNomJoueur(), j.getPrenomJoueur(),
                p.getStatutParticipation(), p.getRoleJoueur());
    }
}