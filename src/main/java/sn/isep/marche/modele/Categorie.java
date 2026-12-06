package sn.isep.marche.modele;

import java.math.BigDecimal;

public class Categorie {
    private Long id;
    private String nom;
    private Long parentId;
    private BigDecimal tauxCommission;

    public Categorie() {
    }

    public Categorie(String nom, Long parentId) {
        this.nom = nom;
        this.parentId = parentId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public BigDecimal getTauxCommission() { return tauxCommission; }
    public void setTauxCommission(BigDecimal tauxCommission) { this.tauxCommission = tauxCommission; }
}
