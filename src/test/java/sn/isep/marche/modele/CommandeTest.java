package sn.isep.marche.modele;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class CommandeTest {

    private LigneCommande ligne() {
        return new LigneCommande(1L, 1, new BigDecimal("1000.00"), new BigDecimal("0.10"));
    }

    private void avancerJusquaLivree(SousCommande sc) {
        sc.changerStatut(StatutSousCommande.EN_PREPARATION);
        sc.changerStatut(StatutSousCommande.EXPEDIEE);
        sc.changerStatut(StatutSousCommande.LIVREE);
    }

    @Test
    void ef17_decoupageParVendeur() {
        Commande c = new Commande(1L, 1L);
        c.ajouterLigne(1L, ligne());
        c.ajouterLigne(1L, ligne());
        c.ajouterLigne(2L, ligne());
        assertEquals(2, c.getSousCommandes().size());
        assertEquals(0, new BigDecimal("3000").compareTo(c.total()));
    }

    @Test
    void rg06_commandeNonPayeeExpireApres15Minutes() {
        Commande c = new Commande(1L, 1L);
        c.setDateCreation(LocalDateTime.of(2026, 12, 1, 10, 0));
        assertFalse(c.estExpiree(LocalDateTime.of(2026, 12, 1, 10, 14)));
        assertTrue(c.estExpiree(LocalDateTime.of(2026, 12, 1, 10, 15)));
        c.expirer();
        assertEquals(StatutCommande.EXPIREE, c.getStatut());
    }

    @Test
    void rg06_uneCommandePayeeNExpirePas() {
        Commande c = new Commande(1L, 1L);
        c.setDateCreation(LocalDateTime.of(2026, 12, 1, 10, 0));
        c.ajouterLigne(1L, ligne());
        c.marquerPayee();
        assertFalse(c.estExpiree(LocalDateTime.of(2026, 12, 1, 12, 0)));
    }

    @Test
    void rg11_annulationAutoriseeTantQuAucuneSousCommandeNEstExpediee() {
        Commande c = new Commande(1L, 1L);
        c.ajouterLigne(1L, ligne());
        c.marquerPayee();
        c.annuler();
        assertEquals(StatutCommande.ANNULEE, c.getStatut());
    }

    @Test
    void rg11_annulationRefuseeSiUneSousCommandeEstExpediee() {
        Commande c = new Commande(1L, 1L);
        c.ajouterLigne(1L, ligne());
        c.ajouterLigne(2L, ligne());
        c.marquerPayee();
        SousCommande sc = c.getSousCommandes().get(0);
        sc.changerStatut(StatutSousCommande.EN_PREPARATION);
        sc.changerStatut(StatutSousCommande.EXPEDIEE);
        assertThrows(TransitionStatutException.class, c::annuler);
    }

    @Test
    void rg12_commandeLivreeQuandToutesLesSousCommandesLeSont() {
        Commande c = new Commande(1L, 1L);
        c.ajouterLigne(1L, ligne());
        c.ajouterLigne(2L, ligne());
        c.marquerPayee();
        avancerJusquaLivree(c.getSousCommandes().get(0));
        assertEquals(StatutCommande.PAYEE, c.calculerStatut());
        avancerJusquaLivree(c.getSousCommandes().get(1));
        assertEquals(StatutCommande.LIVREE, c.calculerStatut());
    }
}
