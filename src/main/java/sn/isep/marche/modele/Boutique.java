package sn.isep.marche.modele;

import java.math.BigDecimal;

public class Boutique {
    private Long id;
    private Long utilisateurId;
    private String nom;
    private String description;
    private String coordonneesReversement;
    private StatutBoutique statut = StatutBoutique.EN_ATTENTE;
    private BigDecimal tauxCommission;

    public Boutique() {
    }

    public Boutique(Long utilisateurId, String nom, String description, String coordonneesReversement) {
        this.utilisateurId = utilisateurId;
        this.nom = nom;
        this.description = description;
        this.coordonneesReversement = coordonneesReversement;
    }

    /** EF-03 : validation par l'administrateur (EN_ATTENTE vers VALIDEE). */
    public void valider() {
        if (statut != StatutBoutique.EN_ATTENTE) {
            throw new IllegalStateException("Seule une boutique en attente peut être validée.");
        }
        statut = StatutBoutique.VALIDEE;
    }

    /** EF-03 : suspension (VALIDEE vers SUSPENDUE). */
    public void suspendre() {
        if (statut != StatutBoutique.VALIDEE) {
            throw new IllegalStateException("Seule une boutique validée peut être suspendue.");
        }
        statut = StatutBoutique.SUSPENDUE;
    }

    /** EF-03 : réactivation (SUSPENDUE vers VALIDEE). */
    public void reactiver() {
        if (statut != StatutBoutique.SUSPENDUE) {
            throw new IllegalStateException("Seule une boutique suspendue peut être réactivée.");
        }
        statut = StatutBoutique.VALIDEE;
    }

    /** RG-01 : seule une boutique VALIDEE peut publier des offres. */
    public boolean peutPublierOffres() {
        return statut == StatutBoutique.VALIDEE;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCoordonneesReversement() { return coordonneesReversement; }
    public void setCoordonneesReversement(String c) { this.coordonneesReversement = c; }
    public StatutBoutique getStatut() { return statut; }
    public void setStatut(StatutBoutique statut) { this.statut = statut; }
    public BigDecimal getTauxCommission() { return tauxCommission; }
    public void setTauxCommission(BigDecimal tauxCommission) { this.tauxCommission = tauxCommission; }
}
