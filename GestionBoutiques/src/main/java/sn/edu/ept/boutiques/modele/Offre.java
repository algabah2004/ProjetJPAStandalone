package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"boutique_id", "film_id"}),
    check = @CheckConstraint(constraint = "prix_location >= 0 and prix_vente >= 0 and duree_jours > 0"))
public class Offre extends Entite {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "boutique_id")
    private Boutique boutique;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "film_id")
    private Film film;

    @Column(name = "prix_location", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixLocation;
    @Column(name = "prix_vente", nullable = false, precision = 12, scale = 2)
    private BigDecimal prixVente;
    @Column(name = "duree_jours", nullable = false)
    private int dureeJours;

    protected Offre() {}

    public Offre(Boutique boutique, Film film, BigDecimal location, BigDecimal vente, int jours) {
        this.boutique = boutique;
        this.film = film;
        this.prixLocation = location;
        this.prixVente = vente;
        this.dureeJours = jours;
    }

    public Boutique getBoutique() { return boutique; }
    public BigDecimal getPrixLocation() { return prixLocation; }
    public BigDecimal getPrixVente() { return prixVente; }
    public int getDureeJours() { return dureeJours; }
}
