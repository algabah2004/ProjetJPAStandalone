package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;

@Entity
public class Exemplaire extends Entite {
    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "offre_id", updatable = false)
    private Offre offre;

    protected Exemplaire() {}

    public Exemplaire(String code, Offre offre) {
        this.code = code;
        this.offre = offre;
    }

    public Offre getOffre() {
        return offre;
    }
}
