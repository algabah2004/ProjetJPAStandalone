package sn.edu.ept.boutiques.modele;

import jakarta.persistence.Entity;

@Entity
public class Employe extends Personne {
    protected Employe() {}

    public Employe(String prenom, String nom, String email, Adresse adresse) {
        super(prenom, nom, email, adresse);
    }
}
