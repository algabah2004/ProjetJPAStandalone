package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "operation_dvd", check = @CheckConstraint(constraint = """
        prix >= 0 and
        ((nature = 'VENTE' and echeance is null and retour is null)
        or (nature = 'LOCATION' and echeance is not null and echeance > debut
            and (retour is null or retour >= debut)))
        """))
public class Operation extends Entite {
    public enum Nature { VENTE, LOCATION }

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Client client;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Exemplaire exemplaire;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Affectation affectation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Nature nature;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prix;
    @Column(nullable = false)
    private LocalDateTime debut;
    private LocalDateTime echeance;
    private LocalDateTime retour;

    protected Operation() {}

    public Operation(Client client, Exemplaire exemplaire, Affectation affectation,
                     Nature nature, LocalDateTime debut) {
        Offre offre = exemplaire.getOffre();
        Boutique magasin = offre.getBoutique();
        if (magasin != affectation.getBoutique() && (magasin.getId() == null
                || !Objects.equals(magasin.getId(), affectation.getBoutique().getId()))) {
            throw new IllegalArgumentException("L'employé doit être affecté à la boutique de l'exemplaire");
        }
        this.client = client;
        this.exemplaire = exemplaire;
        this.affectation = affectation;
        this.nature = nature;
        this.debut = debut;
        // Le prix facturé reste inchangé quand le tarif de la boutique évolue.
        if (nature == Nature.LOCATION) {
            prix = offre.getPrixLocation();
            echeance = debut.plusDays(offre.getDureeJours());
        } else {
            prix = offre.getPrixVente();
        }
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void restituer(LocalDateTime date) {
        if (nature != Nature.LOCATION || retour != null || date.isBefore(debut)) {
            throw new IllegalStateException("Retour impossible pour cette opération");
        }
        retour = date;
    }
}
