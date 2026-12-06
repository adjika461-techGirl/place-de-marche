package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Panier {
    private Long id;
    private Long utilisateurId;
    private List<LignePanier> lignes = new ArrayList<>();

    public Panier() {
    }

    public Panier(Long utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    /** EF-16 et RG-04 : la quantité ne peut pas dépasser le stock disponible. */
    public void ajouter(Offre offre, int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }
        if (!offre.isActive()) {
            throw new IllegalStateException("Cette offre n'est pas disponible.");
        }
        LignePanier existante = trouver(offre);
        int total = quantite + (existante == null ? 0 : existante.getQuantite());
        verifierStock(offre, total);
        if (existante == null) {
            lignes.add(new LignePanier(offre, quantite));
        } else {
            existante.setQuantite(total);
        }
    }

    /** EF-16 : modification de la quantité d'une offre déjà dans le panier. */
    public void modifierQuantite(Offre offre, int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }
        LignePanier existante = trouver(offre);
        if (existante == null) {
            throw new IllegalArgumentException("Cette offre n'est pas dans le panier.");
        }
        verifierStock(offre, quantite);
        existante.setQuantite(quantite);
    }

    /** EF-16 : retrait d'une offre du panier. */
    public void retirer(Offre offre) {
        lignes.removeIf(l -> sameOffre(l.getOffre(), offre));
    }

    public void vider() {
        lignes.clear();
    }

    public boolean estVide() {
        return lignes.isEmpty();
    }

    public BigDecimal total() {
        BigDecimal somme = BigDecimal.ZERO;
        for (LignePanier l : lignes) {
            somme = somme.add(l.sousTotal());
        }
        return somme;
    }

    /** EF-17 : regroupe les lignes par vendeur, pour découper la commande. */
    public Map<Long, List<LignePanier>> grouperParBoutique() {
        Map<Long, List<LignePanier>> groupes = new LinkedHashMap<>();
        for (LignePanier l : lignes) {
            groupes.computeIfAbsent(l.getOffre().getBoutiqueId(), k -> new ArrayList<>()).add(l);
        }
        return groupes;
    }

    private LignePanier trouver(Offre offre) {
        for (LignePanier l : lignes) {
            if (sameOffre(l.getOffre(), offre)) {
                return l;
            }
        }
        return null;
    }

    private boolean sameOffre(Offre a, Offre b) {
        if (a == b) {
            return true;
        }
        return a.getId() != null && a.getId().equals(b.getId());
    }

    private void verifierStock(Offre offre, int quantiteTotale) {
        if (quantiteTotale > offre.stockDisponible()) {
            throw new StockInsuffisantException("Stock insuffisant : " + offre.stockDisponible()
                    + " disponible(s), " + quantiteTotale + " demandé(s).");
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }
    public List<LignePanier> getLignes() { return lignes; }
    public void setLignes(List<LignePanier> lignes) { this.lignes = lignes; }
}
