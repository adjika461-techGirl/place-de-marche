package sn.isep.marche.modele;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class LigneCommandeTest {

    @Test
    void rg09_commissionEtMontantNet() {
        LigneCommande l = new LigneCommande(1L, 2, new BigDecimal("12500.00"), new BigDecimal("0.10"));
        assertEquals(new BigDecimal("25000.00"), l.sousTotal());
        assertEquals(new BigDecimal("2500.00"), l.commission());
        assertEquals(new BigDecimal("22500.00"), l.montantNetVendeur());
    }

    @Test
    void rg05_lePrixUnitaireEstFigeDansLaLigne() {
        Offre o = new Offre(1L, 1L, new BigDecimal("1000.00"), 10, 0, EtatOffre.NEUF);
        o.setId(1L);
        LigneCommande l = LigneCommande.depuis(o, 2, new BigDecimal("0.10"));
        o.setPrix(new BigDecimal("9999.00"));
        assertEquals(new BigDecimal("1000.00"), l.getPrixUnitaire());
    }
}
