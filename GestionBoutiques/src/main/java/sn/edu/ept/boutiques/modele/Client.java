package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Client extends Personne {
    @ManyToMany
    @JoinTable(name = "adhesion",
        joinColumns = @JoinColumn(name = "client_id"),
        inverseJoinColumns = @JoinColumn(name = "boutique_id"))
    private Set<Boutique> boutiques = new HashSet<>();

    protected Client() {}

    public Client(String prenom, String nom, String email, Adresse adresse) {
        super(prenom, nom, email, adresse);
    }

    public void adherer(Boutique boutique) {
        boutiques.add(boutique);
    }
}
