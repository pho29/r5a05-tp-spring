package r5a05.tp;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/equipes")
public class EquipeController {

    public record EquipeResume(Integer idEquipe, String nomEquipe) {}
    public record MatchCalendrier(Integer idMatch, LocalDateTime dateHeureMatch, String equipeAdverse,
                                  String lieuMatch, String resultatMatch, Integer scoreEquipe,
                                  Integer scoreAdverse, String statutMatch) {}

    private final EquipeRepository equipeRepository;
    private final MatchsRepository matchsRepository;

    public EquipeController(EquipeRepository equipeRepository, MatchsRepository matchsRepository) {
        this.equipeRepository = equipeRepository;
        this.matchsRepository = matchsRepository;
    }

    @GetMapping
    public List<EquipeResume> lister() {
        return equipeRepository.findAll().stream()
                .map(e -> new EquipeResume(e.getIdEquipe(), e.getNomEquipe()))
                .toList();
    }

    @GetMapping("/{idEquipe}/calendrier")
    public List<MatchCalendrier> calendrier(@PathVariable Integer idEquipe) {
        if (!equipeRepository.existsById(idEquipe)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Équipe introuvable");
        }
        return matchsRepository.findByEquipeIdEquipeOrderByDateHeureMatch(idEquipe).stream()
                .map(m -> new MatchCalendrier(m.getIdMatch(), m.getDateHeureMatch(), m.getEquipeAdverse(),
                        m.getLieuMatch(), m.getResultatMatch(), m.getScoreEquipe(), m.getScoreAdverse(),
                        m.getStatutMatch()))
                .toList();
    }
}