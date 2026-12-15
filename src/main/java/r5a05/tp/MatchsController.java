package r5a05.tp;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/matchs")
public class MatchsController {

    private final MatchsRepository matchsRepository;

    public MatchsController(MatchsRepository matchsRepository) {
        this.matchsRepository = matchsRepository;
    }

    @GetMapping
    public List<Matchs> lister() {
        return matchsRepository.findAll();
    }

    @GetMapping("/{id}")
    public Matchs detail(@PathVariable Integer id) {
        return chercher(id);
    }

    private Matchs chercher(Integer id) {
        return matchsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match introuvable"));
    }
}