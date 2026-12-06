package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Offre {
    private Long id;
    private Long produitId;
    private Long boutiqueId;
    private BigDecimal prix;
    private int stockPhysique;
    private int stockReserve;
    private int seuilAlerte;
    private EtatOffre etat = EtatOffre.NEUF;
    private boolean active = true;
    private int version;
    private LocalDateTime dateCreation;

    public Offre() {
    }

    public Offre(Long produitId, Long boutiqueId, BigDecimal prix, int stockPhysique, int seuilAlerte, EtatOffre etat) {
        this.produitId = produitId;
        this.boutiqueId = boutiqueId;
        this.prix = prix;
        this.stockPhysique = stockPhysique;
        this.seuilAlerte = seuilAlerte;
        this.etat = etat;
    }

    /** RG-03 : stock disponible = stock physique moins stock réservé. */
    public int stockDisponible() {
        return stockPhysique - stockReserve;
    }

    /** EF-14 : le stock est réservé à la création de la commande. */
    public void reserver(int quantite) {
        verifierQuantite(quantite);
        if (quantite > stockDisponible()) {
            throw new StockInsuffisantException("Stock insuffisant : " + stockDisponible()
                    + " disponible(s), " + quantite + " demandé(s).");
        }
        stockReserve += quantite;
    }

    /** EF-14 et RG-06 : libération du stock réservé (annulation ou expiration). */
    public void liberer(int quantite) {
        verifierQuantite(quantite);
        if (quantite > stockReserve) {
            throw new IllegalStateException("Impossible de libérer plus que le stock réservé.");
        }
        stockReserve -= quantite;
    }

    /** EF-14 : décrément définitif du stock au paiement. */
    public void decrementer(int quantite) {
        verifierQuantite(quantite);
        if (quantite > stockReserve) {
            throw new IllegalStateException("Impossible de décrémenter plus que le stock réservé.");
        }
        stockReserve -= quantite;
        stockPhysique -= quantite;
    }

    /** EF-13 : ajustement du stock physique par le vendeur. */
    public void ajusterStockPhysique(int nouveauStock) {
        if (nouveauStock < stockReserve) {
            throw new StockInsuffisantException("Le stock physique ne peut pas être inférieur au stock réservé ("
                    + stockReserve + ").");
        }
        stockPhysique = nouveauStock;
    }

    /** EF-15 : alerte lorsque le stock disponible passe sous le seuil d'alerte. */
    public boolean estSousSeuilAlerte() {
        return stockDisponible() < seuilAlerte;
    }

    public void activer() { active = true; }
    public void desactiver() { active = false; }

    private void verifierQuantite(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProduitId() { return produitId; }
    public void setProduitId(Long produitId) { this.produitId = produitId; }
    public Long getBoutiqueId() { return boutiqueId; }
    public void setBoutiqueId(Long boutiqueId) { this.boutiqueId = boutiqueId; }
    public BigDecimal getPrix() { return prix; }
    public void setPrix(BigDecimal prix) { this.prix = prix; }
    public int getStockPhysique() { return stockPhysique; }
    public void setStockPhysique(int stockPhysique) { this.stockPhysique = stockPhysique; }
    public int getStockReserve() { return stockReserve; }
    public void setStockReserve(int stockReserve) { this.stockReserve = stockReserve; }
    public int getSeuilAlerte() { return seuilAlerte; }
    public void setSeuilAlerte(int seuilAlerte) { this.seuilAlerte = seuilAlerte; }
    public EtatOffre getEtat() { return etat; }
    public void setEtat(EtatOffre etat) { this.etat = etat; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}
