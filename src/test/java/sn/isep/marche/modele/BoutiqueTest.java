package sn.isep.marche.modele;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BoutiqueTest {

    @Test
    void rg01_seuleUneBoutiqueValideePeutPublierDesOffres() {
        Boutique b = new Boutique(1L, "Ma boutique", "Description", "IBAN");
        assertFalse(b.peutPublierOffres());
        b.valider();
        assertTrue(b.peutPublierOffres());
        b.suspendre();
        assertFalse(b.peutPublierOffres());
        b.reactiver();
        assertTrue(b.peutPublierOffres());
    }

    @Test
    void ef03_validerUneBoutiqueDejaValideeEstRefuse() {
        Boutique b = new Boutique(1L, "Ma boutique", "Description", "IBAN");
        b.valider();
        assertThrows(IllegalStateException.class, b::valider);
    }
}
