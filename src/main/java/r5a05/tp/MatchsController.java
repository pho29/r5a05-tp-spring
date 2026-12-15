package r5a05.tp;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}