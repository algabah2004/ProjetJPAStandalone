package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;

@Entity
public class Categorie extends Entite {
    @Column(nullable = false, unique = true, length = 60)
    private String libelle;

    protected Categorie() {}

    public Categorie(String libelle) {
        this.libelle = libelle;
    }
}
