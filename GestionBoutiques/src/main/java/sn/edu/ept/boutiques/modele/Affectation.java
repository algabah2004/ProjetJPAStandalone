package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"employe_id", "boutique_id"}))
public class Affectation extends Entite {
    public enum Fonction { RESPONSABLE, VENDEUR }

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "employe_id")
    private Employe employe;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "boutique_id")
    private Boutique boutique;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Fonction fonction;

    protected Affectation() {}

    public Affectation(Employe employe, Boutique boutique, Fonction fonction) {
        this.employe = employe;
        this.boutique = boutique;
        this.fonction = fonction;
    }

    public Boutique getBoutique() {
        return boutique;
    }
}
