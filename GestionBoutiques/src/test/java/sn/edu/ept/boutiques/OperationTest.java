package sn.edu.ept.boutiques;

import org.junit.jupiter.api.Test;
import sn.edu.ept.boutiques.modele.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class OperationTest {
    private final Adresse adresse = new Adresse("Rue 1", "Thiès", "Sénégal");
    private final Boutique boutique = new Boutique("Centre", adresse);
    private final Employe employe = new Employe("S", "Diop", "s@example.org", adresse);
    private final Client client = new Client("A", "Bah", "a@example.org", adresse);
    private final Film film = new Film("Rivages", 2024, "Wolof", "Au port");
    private final LocalDateTime debut = LocalDateTime.of(2026, 12, 18, 10, 0);

    private Exemplaire dvd(Boutique magasin, int tarif) {
        Offre offre = new Offre(magasin, film, BigDecimal.valueOf(tarif), BigDecimal.valueOf(3000), 3);
        return new Exemplaire("A-1", offre);
    }

    private Affectation vendeur(Boutique magasin) {
        return new Affectation(employe, magasin, Affectation.Fonction.VENDEUR);
    }

    @Test
    void memeFilmDeuxPrixLocaux() {
        var autre = new Boutique("Nord", adresse);
        var a = new Operation(client, dvd(boutique, 500), vendeur(boutique), Operation.Nature.LOCATION, debut);
        var b = new Operation(client, dvd(autre, 750), vendeur(autre), Operation.Nature.LOCATION, debut);
        assertEquals(BigDecimal.valueOf(500), a.getPrix());
        assertEquals(BigDecimal.valueOf(750), b.getPrix());
    }

    @Test
    void refuseUnEmployeExterieurAuMagasin() {
        var autre = new Boutique("Sud", adresse);
        assertThrows(IllegalArgumentException.class,
            () -> new Operation(client, dvd(boutique, 500), vendeur(autre), Operation.Nature.VENTE, debut));
    }

    @Test
    void uneVenteNeSeRestituePas() {
        var vente = new Operation(client, dvd(boutique, 500), vendeur(boutique), Operation.Nature.VENTE, debut);
        assertEquals(BigDecimal.valueOf(3000), vente.getPrix());
        assertThrows(IllegalStateException.class, () -> vente.restituer(debut.plusDays(1)));
    }

    @Test
    void refuseUnRetourAnticipeOuEnDouble() {
        var loc = new Operation(client, dvd(boutique, 500), vendeur(boutique), Operation.Nature.LOCATION, debut);
        assertThrows(IllegalStateException.class, () -> loc.restituer(debut.minusHours(1)));
        loc.restituer(debut.plusDays(2));
        assertThrows(IllegalStateException.class, () -> loc.restituer(debut.plusDays(3)));
    }
}
