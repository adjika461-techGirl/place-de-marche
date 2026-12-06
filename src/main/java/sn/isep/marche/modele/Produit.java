package sn.isep.marche.modele;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Produit {
    private Long id;
    private Long categorieId;
    private String nom;
    private String description;
    private String marque;
    private LocalDateTime dateCreation;
    private List<AttributProduit> attributs = new ArrayList<>();

    public Produit() {
    }

    public Produit(Long categorieId, String nom, String description, String marque) {
        this.categorieId = categorieId;
        this.nom = nom;
        this.description = description;
        this.marque = marque;
    }

    public void ajouterAttribut(String nom, String valeur) {
        attributs.add(new AttributProduit(nom, valeur));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCategorieId() { return categorieId; }
    public void setCategorieId(Long categorieId) { this.categorieId = categorieId; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public List<AttributProduit> getAttributs() { return attributs; }
    public void setAttributs(List<AttributProduit> attributs) { this.attributs = attributs; }
}
