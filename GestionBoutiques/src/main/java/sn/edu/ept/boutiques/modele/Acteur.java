package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;

@Entity
public class Acteur extends Entite {
    @Column(nullable = false, length = 80)
    private String prenom;
    @Column(nullable = false, length = 80)
    private String nom;

    protected Acteur() {}

    public Acteur(String prenom, String nom) {
        this.prenom = prenom;
        this.nom = nom;
    }
}
