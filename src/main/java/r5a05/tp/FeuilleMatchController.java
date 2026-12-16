package r5a05.tp;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/matchs/{idMatch}/feuille")
public class FeuilleMatchController {

    private static final int NB_TITULAIRES = 11;
    private static final int NB_REMPLACANTS_MAX = 7;
    private static final String GARDIEN = "Gardien de but";
    // Valeurs de l'ENUM role_joueur de la table Participer
    private static final Set<String> POSTES = Set.of("Gardien de but", "Défenseur central", "Arrière",
            "Milieu défensif", "Milieu relayeur", "Milieu offensif", "Ailier", "Avant-centre");

    public record Selection(Integer idJoueur, String roleJoueur) {}
    public record FeuilleRequest(List<Selection> titulaires, List<Selection> remplacants) {}
    public record LigneFeuille(Integer idJoueur, String nomJoueur, String prenomJoueur,
                               String statutParticipation, String roleJoueur) {}

    private final MatchsRepository matchsRepository;
    private final JoueurRepository joueurRepository;
    private final ParticiperRepository participerRepository;

    public FeuilleMatchController(MatchsRepository matchsRepository, JoueurRepository joueurRepository,
                                  ParticiperRepository participerRepository) {
        this.matchsRepository = matchsRepository;
        this.joueurRepository = joueurRepository;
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

    @PutMapping
    @Transactional
    public List<LigneFeuille> enregistrer(@PathVariable Integer idMatch, @RequestBody FeuilleRequest feuille) {
        Matchs match = matchsRepository.findById(idMatch)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match introuvable"));

        List<Selection> titulaires = feuille.titulaires() == null ? List.of() : feuille.titulaires();
        List<Selection> remplacants = feuille.remplacants() == null ? List.of() : feuille.remplacants();

        if (titulaires.size() != NB_TITULAIRES) {
            throw refuser("Il faut exactement " + NB_TITULAIRES + " titulaires (reçus : " + titulaires.size() + ")");
        }
        if (remplacants.size() > NB_REMPLACANTS_MAX) {
            throw refuser("Maximum " + NB_REMPLACANTS_MAX + " remplaçants (reçus : " + remplacants.size() + ")");
        }

        List<Selection> toutes = new ArrayList<>(titulaires);
        toutes.addAll(remplacants);
        Set<Integer> ids = new HashSet<>();
        for (Selection s : toutes) {
            if (s == null || s.idJoueur() == null || s.roleJoueur() == null) {
                throw refuser("Chaque joueur doit avoir un id_joueur et un role_joueur (poste)");
            }
            if (!POSTES.contains(s.roleJoueur().trim())) {
                throw refuser("Poste invalide : « " + s.roleJoueur() + " » (postes possibles : " + String.join(", ", POSTES) + ")");
            }
            if (!ids.add(s.idJoueur())) {
                throw refuser("Le joueur " + s.idJoueur() + " est sélectionné plusieurs fois");
            }
        }

        long nbGardiens = titulaires.stream().filter(s -> GARDIEN.equals(s.roleJoueur().trim())).count();
        if (nbGardiens != 1) {
            throw refuser("Il faut exactement un gardien de but parmi les titulaires (reçus : " + nbGardiens + ")");
        }

        Map<Integer, Joueur> joueurs = joueurRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Joueur::getIdJoueur, j -> j));
        for (Integer id : ids) {
            Joueur j = joueurs.get(id);
            if (j == null) {
                throw refuser("Le joueur " + id + " n'existe pas");
            }
            if (!"Actif".equals(j.getStatutJoueur())) {
                throw refuser(j.getPrenomJoueur() + " " + j.getNomJoueur() + " n'est pas actif");
            }
        }

        // Tout est valide : on remplace l'ancienne feuille par la nouvelle
        participerRepository.deleteByMatchIdMatch(idMatch);
        participerRepository.flush();

        List<Participer> nouvelles = new ArrayList<>();
        for (Selection s : titulaires) {
            nouvelles.add(creer(match, joueurs.get(s.idJoueur()), s.roleJoueur(), "Titulaire"));
        }
        for (Selection s : remplacants) {
            nouvelles.add(creer(match, joueurs.get(s.idJoueur()), s.roleJoueur(), "Remplaçant"));
        }
        participerRepository.saveAll(nouvelles);

        return nouvelles.stream()
                .map(this::versLigne)
                .toList();
    }

    private ResponseStatusException refuser(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private Participer creer(Matchs match, Joueur joueur, String role, String statut) {
        Participer p = new Participer();
        p.setMatch(match);
        p.setJoueur(joueur);
        p.setRoleJoueur(role.trim());
        p.setStatutParticipation(statut);
        return p;
    }

    private LigneFeuille versLigne(Participer p) {
        Joueur j = p.getJoueur();
        return new LigneFeuille(j.getIdJoueur(), j.getNomJoueur(), j.getPrenomJoueur(),
                p.getStatutParticipation(), p.getRoleJoueur());
    }
}