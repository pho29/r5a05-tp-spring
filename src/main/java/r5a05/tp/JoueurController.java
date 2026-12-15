package r5a05.tp;

import java.util.List;
import java.util.Set;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/joueurs")
public class JoueurController {
    private static final Set<String> STATUTS = Set.of("Actif", "Blessé", "Suspendu", "Absent");

    private final JoueurRepository joueurRepository;

    public JoueurController(JoueurRepository joueurRepository) {
        this.joueurRepository = joueurRepository;
    }

    @GetMapping
    public List<Joueur> lister() {
        return joueurRepository.findAll();
    }

    @GetMapping("/{id}")
    public Joueur detail(@PathVariable Integer id) {
        return chercher(id);
    }

    private Joueur chercher(Integer id) {
        return joueurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Joueur introuvable"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Joueur creer(@RequestBody Joueur donnees) {
        verifier(donnees);
        if (joueurRepository.existsByNumeroLicence(donnees.getNumeroLicence().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce numéro de licence existe déjà");
        }
        Joueur joueur = new Joueur();
        copier(donnees, joueur);
        return joueurRepository.save(joueur);
    }

    private void verifier(Joueur j) {
        String erreur = null;
        if (estVide(j.getNumeroLicence())) erreur = "Le numéro de licence est obligatoire";
        else if (estVide(j.getNomJoueur())) erreur = "Le nom est obligatoire";
        else if (estVide(j.getPrenomJoueur())) erreur = "Le prénom est obligatoire";
        else if (j.getDateNaissance() == null) erreur = "La date de naissance est obligatoire";
        else if (j.getTailleCm() == null) erreur = "La taille est obligatoire";
        else if (j.getPoidsKg() == null) erreur = "Le poids est obligatoire";
        else if (j.getStatutJoueur() != null && !STATUTS.contains(j.getStatutJoueur())) {
            erreur = "Statut invalide (Actif, Blessé, Suspendu ou Absent)";
        }
        if (erreur != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, erreur);
        }
    }

    private boolean estVide(String s) {
        return s == null || s.isBlank();
    }

    private void copier(Joueur source, Joueur cible) {
        cible.setNumeroLicence(source.getNumeroLicence().trim());
        cible.setNomJoueur(source.getNomJoueur().trim());
        cible.setPrenomJoueur(source.getPrenomJoueur().trim());
        cible.setDateNaissance(source.getDateNaissance());
        cible.setTailleCm(source.getTailleCm());
        cible.setPoidsKg(source.getPoidsKg());
        cible.setStatutJoueur(source.getStatutJoueur() != null ? source.getStatutJoueur() : "Actif");
        cible.setCommentairesJoueur(source.getCommentairesJoueur());
    }

    @PutMapping("/{id}")
    public Joueur modifier(@PathVariable Integer id, @RequestBody Joueur donnees) {
        Joueur joueur = chercher(id);
        verifier(donnees);
        if (joueurRepository.existsByNumeroLicenceAndIdJoueurNot(donnees.getNumeroLicence().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce numéro de licence existe déjà");
        }
        copier(donnees, joueur);
        return joueurRepository.save(joueur);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Integer id) {
        chercher(id);
        joueurRepository.deleteById(id); // ses participations sont supprimées par la BDD (ON DELETE CASCADE)
    }
}