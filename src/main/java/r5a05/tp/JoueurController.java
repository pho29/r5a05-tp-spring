package r5a05.tp;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/joueurs")
@PreAuthorize("hasAnyRole('ENTRAINEUR','MODERATEUR')")
public class JoueurController {

    private static final Set<String> STATUTS = Set.of("Actif", "Blessé", "Suspendu", "Absent");

    private final JoueurRepository joueurRepository;
    private final AccesEquipe acces;

    public JoueurController(JoueurRepository joueurRepository, AccesEquipe acces) {
        this.joueurRepository = joueurRepository;
        this.acces = acces;
    }


    @GetMapping
    public List<Joueur> lister(@RequestParam(required = false) Integer equipe) {
        Integer idEquipe = acces.filtreEquipe(equipe);
        return idEquipe == null ? joueurRepository.findAll() : joueurRepository.findByEquipeIdEquipe(idEquipe);
    }

    @GetMapping("/{id}")
    public Joueur detail(@PathVariable Integer id) {
        return chercher(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Joueur creer(@RequestBody Joueur donnees, @RequestParam(required = false) Integer equipe) {
        verifier(donnees);
        Equipe equipeCible = acces.equipePourCreation(equipe);
        if (joueurRepository.existsByNumeroLicence(donnees.getNumeroLicence().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce numéro de licence existe déjà");
        }
        Joueur joueur = new Joueur();
        copier(donnees, joueur);
        joueur.setEquipe(equipeCible);
        return joueurRepository.save(joueur);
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
        joueurRepository.deleteById(id);
    }

    private Joueur chercher(Integer id) {
        Joueur joueur = joueurRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Joueur introuvable"));
        if (!acces.peutAcceder(joueur.getEquipe())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Joueur introuvable");
        }
        return joueur;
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
}