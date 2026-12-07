package sn.isep.marche.modele;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PanierTest {

    private Offre offre(long id, long boutiqueId, String prix, int stock) {
        Offre o = new Offre(1L, boutiqueId, new BigDecimal(prix), stock, 0, EtatOffre.NEUF);
        o.setId(id);
        return o;
    }

    @Test
    void rg04_ajoutDansLaLimiteDuStock() {
        Panier p = new Panier(1L);
        Offre o = offre(1, 1, "1000", 10);
        p.ajouter(o, 10);
        assertEquals(10, p.getLignes().get(0).getQuantite());
    }

    @Test
    void rg04_ajoutAuDelaDuStockEstRefuse() {
        Panier p = new Panier(1L);
        Offre o = offre(1, 1, "1000", 10);
        assertThrows(StockInsuffisantException.class, () -> p.ajouter(o, 11));
    }

    @Test
    void rg04_ajoutsSuccessifsCumulesEtLimites() {
        Panier p = new Panier(1L);
        Offre o = offre(1, 1, "1000", 10);
        p.ajouter(o, 3);
        assertThrows(StockInsuffisantException.class, () -> p.ajouter(o, 8));
        p.ajouter(o, 7);
        assertEquals(10, p.getLignes().get(0).getQuantite());
    }

    @Test
    void ef16_totalEtRegroupementParVendeur() {
        Panier p = new Panier(1L);
        p.ajouter(offre(1, 1, "1000", 10), 2);
        p.ajouter(offre(2, 2, "500", 10), 1);
        assertEquals(0, new BigDecimal("2500").compareTo(p.total()));
        assertEquals(2, p.grouperParBoutique().size());
    }
}
