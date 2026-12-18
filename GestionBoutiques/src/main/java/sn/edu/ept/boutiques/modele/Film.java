package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Film extends Entite {
    @Column(nullable = false, length = 160)
    private String titre;
    @Column(nullable = false)
    private int annee;
    @Column(length = 2000)
    private String description;
    @Column(nullable = false, length = 40)
    private String langue;

    @ManyToMany
    @JoinTable(name = "film_acteur", joinColumns = @JoinColumn(name = "film_id"),
        inverseJoinColumns = @JoinColumn(name = "acteur_id"))
    private Set<Acteur> acteurs = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "film_categorie", joinColumns = @JoinColumn(name = "film_id"),
        inverseJoinColumns = @JoinColumn(name = "categorie_id"))
    private Set<Categorie> categories = new HashSet<>();

    protected Film() {}

    public Film(String titre, int annee, String langue, String description) {
        this.titre = titre;
        this.annee = annee;
        this.langue = langue;
        this.description = description;
    }

    public void ajouterActeur(Acteur acteur) {
        acteurs.add(acteur);
    }

    public void classer(Categorie categorie) {
        categories.add(categorie);
    }
}
