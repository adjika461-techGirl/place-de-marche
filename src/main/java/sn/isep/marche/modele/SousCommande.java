package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SousCommande {
    private Long id;
    private Long commandeId;
    private Long boutiqueId;
    private StatutSousCommande statut = StatutSousCommande.EN_ATTENTE;
    private List<LigneCommande> lignes = new ArrayList<>();

    public SousCommande() {
    }

    public SousCommande(Long boutiqueId) {
        this.boutiqueId = boutiqueId;
    }

    public void ajouterLigne(LigneCommande ligne) {
        lignes.add(ligne);
    }

    public BigDecimal sousTotal() {
        BigDecimal somme = BigDecimal.ZERO;
        for (LigneCommande l : lignes) {
            somme = somme.add(l.sousTotal());
        }
        return somme;
    }

    public BigDecimal totalCommission() {
        BigDecimal somme = BigDecimal.ZERO;
        for (LigneCommande l : lignes) {
            somme = somme.add(l.commission());
        }
        return somme;
    }

    public BigDecimal montantNetVendeur() {
        return sousTotal().subtract(totalCommission());
    }

    /** RG-13 : EN_ATTENTE, PAYEE, EN_PREPARATION, EXPEDIEE, LIVREE, dans cet ordre uniquement. */
    public void changerStatut(StatutSousCommande nouveau) {
        if (!statut.peutPasserA(nouveau)) {
            throw new TransitionStatutException("Transition refusée : " + statut + " vers " + nouveau + ".");
        }
        statut = nouveau;
    }

    public boolean estExpediee() {
        return statut == StatutSousCommande.EXPEDIEE || statut == StatutSousCommande.LIVREE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCommandeId() { return commandeId; }
    public void setCommandeId(Long commandeId) { this.commandeId = commandeId; }
    public Long getBoutiqueId() { return boutiqueId; }
    public void setBoutiqueId(Long boutiqueId) { this.boutiqueId = boutiqueId; }
    public StatutSousCommande getStatut() { return statut; }
    public void setStatut(StatutSousCommande statut) { this.statut = statut; }
    public List<LigneCommande> getLignes() { return lignes; }
    public void setLignes(List<LigneCommande> lignes) { this.lignes = lignes; }
}
