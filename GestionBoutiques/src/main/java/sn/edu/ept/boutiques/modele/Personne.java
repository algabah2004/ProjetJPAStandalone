package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;

@MappedSuperclass
public abstract class Personne extends Entite {
    @Column(nullable = false, length = 80)
    private String prenom;
    @Column(nullable = false, length = 80)
    private String nom;
    @Column(nullable = false, unique = true, length = 180)
    private String email;
    @Embedded
    private Adresse adresse;

    protected Personne() {}

    protected Personne(String prenom, String nom, String email, Adresse adresse) {
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
        this.adresse = adresse;
    }
}
