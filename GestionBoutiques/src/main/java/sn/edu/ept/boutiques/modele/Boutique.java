package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Boutique extends Entite {
    @Column(nullable = false, unique = true, length = 100)
    private String nom;

    @Embedded
    private Adresse adresse;

    @OneToMany(mappedBy = "boutique")
    private Set<Offre> offres = new HashSet<>();

    protected Boutique() {}

    public Boutique(String nom, Adresse adresse) {
        this.nom = nom;
        this.adresse = adresse;
    }
}
