package sn.edu.ept.boutiques.modele;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(check = @CheckConstraint(constraint = "montant > 0"))
public class Paiement extends Entite {
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Operation operation;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;
    @Column(nullable = false)
    private LocalDateTime datePaiement;

    protected Paiement() {}

    public Paiement(Operation operation, BigDecimal montant, LocalDateTime date) {
        this.operation = operation;
        this.montant = montant;
        this.datePaiement = date;
    }
}
