package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class LigneCommande {
    private Long id;
    private Long sousCommandeId;
    private Long offreId;
    private int quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal tauxCommission;

    public LigneCommande() {
    }

    public LigneCommande(Long offreId, int quantite, BigDecimal prixUnitaire, BigDecimal tauxCommission) {
        this.offreId = offreId;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.tauxCommission = tauxCommission;
    }

    /** RG-05 : le prix unitaire est figé au moment de la commande. */
    public static LigneCommande depuis(Offre offre, int quantite, BigDecimal tauxCommission) {
        return new LigneCommande(offre.getId(), quantite, offre.getPrix(), tauxCommission);
    }

    /** RG-09 : sous-total de la ligne = prix unitaire x quantité. */
    public BigDecimal sousTotal() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite)).setScale(2, RoundingMode.HALF_UP);
    }

    /** RG-09 : commission = prix unitaire x quantité x taux. */
    public BigDecimal commission() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite))
                .multiply(tauxCommission).setScale(2, RoundingMode.HALF_UP);
    }

    /** RG-09 : montant net vendeur = sous-total de la ligne moins commission. */
    public BigDecimal montantNetVendeur() {
        return sousTotal().subtract(commission());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSousCommandeId() { return sousCommandeId; }
    public void setSousCommandeId(Long sousCommandeId) { this.sousCommandeId = sousCommandeId; }
    public Long getOffreId() { return offreId; }
    public void setOffreId(Long offreId) { this.offreId = offreId; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(BigDecimal prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public BigDecimal getTauxCommission() { return tauxCommission; }
    public void setTauxCommission(BigDecimal tauxCommission) { this.tauxCommission = tauxCommission; }
}
