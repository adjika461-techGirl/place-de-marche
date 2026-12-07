package sn.isep.marche.modele;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SousCommandeTest {

    @Test
    void rg13_transitionDansLOrdre() {
        SousCommande sc = new SousCommande(1L);
        sc.changerStatut(StatutSousCommande.PAYEE);
        sc.changerStatut(StatutSousCommande.EN_PREPARATION);
        sc.changerStatut(StatutSousCommande.EXPEDIEE);
        sc.changerStatut(StatutSousCommande.LIVREE);
        assertEquals(StatutSousCommande.LIVREE, sc.getStatut());
    }

    @Test
    void rg13_sauterUneEtapeEstRefuse() {
        SousCommande sc = new SousCommande(1L);
        assertThrows(TransitionStatutException.class,
                () -> sc.changerStatut(StatutSousCommande.EXPEDIEE));
    }

    @Test
    void rg13_retourEnArriereEstRefuse() {
        SousCommande sc = new SousCommande(1L);
        sc.changerStatut(StatutSousCommande.PAYEE);
        assertThrows(TransitionStatutException.class,
                () -> sc.changerStatut(StatutSousCommande.EN_ATTENTE));
    }
}
