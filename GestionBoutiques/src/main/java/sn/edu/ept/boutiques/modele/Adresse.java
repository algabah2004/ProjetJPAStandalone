package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;

@Embeddable
public class Adresse {
    @Column(nullable = false)
    private String rue;
    @Column(nullable = false, length = 80)
    private String ville;
    @Column(nullable = false, length = 80)
    private String pays;

    protected Adresse() {}

    public Adresse(String rue, String ville, String pays) {
        this.rue = rue;
        this.ville = ville;
        this.pays = pays;
    }
}
