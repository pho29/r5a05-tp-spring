package r5a05.tp;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;
import java.util.Set;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/matchs")
public class MatchsController {

    private final MatchsRepository matchsRepository;
    private static final Set<String> LIEUX = Set.of("Domicile", "Extérieur");
    private static final Set<String> RESULTATS = Set.of("Victoire", "Défaite", "Nul", "À venir");
    private static final Set<String> STATUTS = Set.of("À venir", "Terminé", "Préparé");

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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Matchs creer(@RequestBody Matchs donnees) {
        verifier(donnees);
        Matchs match = new Matchs();
        copier(donnees, match);
        return matchsRepository.save(match);
    }

    private void verifier(Matchs m) {
        String erreur = null;
        if (m.getDateHeureMatch() == null) erreur = "La date et l'heure du match sont obligatoires";
        else if (m.getEquipeAdverse() == null || m.getEquipeAdverse().isBlank()) erreur = "L'équipe adverse est obligatoire";
        else if (m.getLieuMatch() == null || !LIEUX.contains(m.getLieuMatch())) erreur = "Lieu invalide (Domicile ou Extérieur)";
        else if (m.getResultatMatch() != null && !RESULTATS.contains(m.getResultatMatch())) erreur = "Résultat invalide (Victoire, Défaite, Nul ou À venir)";
        else if (m.getStatutMatch() != null && !STATUTS.contains(m.getStatutMatch())) erreur = "Statut invalide (À venir, Terminé ou Préparé)";
        if (erreur != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, erreur);
        }
    }

    private void copier(Matchs source, Matchs cible) {
        cible.setDateHeureMatch(source.getDateHeureMatch());
        cible.setEquipeAdverse(source.getEquipeAdverse().trim());
        cible.setLieuMatch(source.getLieuMatch());
        if (source.getResultatMatch() != null) cible.setResultatMatch(source.getResultatMatch());
        if (source.getScoreEquipe() != null) cible.setScoreEquipe(source.getScoreEquipe());
        if (source.getScoreAdverse() != null) cible.setScoreAdverse(source.getScoreAdverse());
        if (source.getStatutMatch() != null) cible.setStatutMatch(source.getStatutMatch());
        if (source.getSchemaTactique() != null) cible.setSchemaTactique(source.getSchemaTactique());
        cible.setCommentairesMatch(source.getCommentairesMatch());
    }

    @PutMapping("/{id}")
    public Matchs modifier(@PathVariable Integer id, @RequestBody Matchs donnees) {
        Matchs match = chercher(id);
        verifier(donnees);
        copier(donnees, match);
        return matchsRepository.save(match);
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Integer id) {
        chercher(id);
        matchsRepository.deleteById(id);
    }
}