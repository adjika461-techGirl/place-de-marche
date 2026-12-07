package sn.isep.marche.modele;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OffreTest {

    private Offre offre() {
        return new Offre(1L, 1L, new BigDecimal("1000"), 10, 2, EtatOffre.NEUF);
    }

    @Test
    void rg03_stockDisponibleEstPhysiqueMoinsReserve() {
        Offre o = offre();
        o.reserver(3);
        assertEquals(7, o.stockDisponible());
    }

    @Test
    void rg03_reserverPlusQueLeDisponibleEstRefuse() {
        Offre o = offre();
        assertThrows(StockInsuffisantException.class, () -> o.reserver(11));
    }

    @Test
    void rg03_leStockDisponibleNeDevientJamaisNegatif() {
        Offre o = offre();
        o.reserver(10);
        assertEquals(0, o.stockDisponible());
        assertThrows(StockInsuffisantException.class, () -> o.reserver(1));
    }

    @Test
    void ef14_decrementerAuPaiement() {
        Offre o = offre();
        o.reserver(4);
        o.decrementer(4);
        assertEquals(6, o.getStockPhysique());
        assertEquals(0, o.getStockReserve());
        assertEquals(6, o.stockDisponible());
    }

    @Test
    void ef14_libererRendLeStock() {
        Offre o = offre();
        o.reserver(4);
        o.liberer(4);
        assertEquals(10, o.stockDisponible());
    }

    @Test
    void ef15_alerteSousLeSeuil() {
        Offre o = offre();
        assertFalse(o.estSousSeuilAlerte());
        o.reserver(9);
        assertTrue(o.estSousSeuilAlerte());
    }
}
