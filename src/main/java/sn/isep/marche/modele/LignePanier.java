package sn.isep.marche.modele;

import java.math.BigDecimal;

public class LignePanier {
    private Long id;
    private Offre offre;
    private int quantite;

    public LignePanier() {
    }

    public LignePanier(Offre offre, int quantite) {
        this.offre = offre;
        this.quantite = quantite;
    }

    public BigDecimal sousTotal() {
        return offre.getPrix().multiply(BigDecimal.valueOf(quantite));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Offre getOffre() { return offre; }
    public void setOffre(Offre offre) { this.offre = offre; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
}
