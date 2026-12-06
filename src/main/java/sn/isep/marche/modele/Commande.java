package sn.isep.marche.modele;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Commande {
    /** RG-06 : une commande non payée expire après 15 minutes. */
    public static final Duration DELAI_EXPIRATION = Duration.ofMinutes(15);

    private Long id;
    private String numero;
    private Long utilisateurId;
    private Long adresseId;
    private StatutCommande statut = StatutCommande.EN_ATTENTE;
    private LocalDateTime dateCreation;
    private List<SousCommande> sousCommandes = new ArrayList<>();

    public Commande() {
    }

    public Commande(Long utilisateurId, Long adresseId) {
        this.utilisateurId = utilisateurId;
        this.adresseId = adresseId;
        this.dateCreation = LocalDateTime.now();
    }

    /** EF-17 : la ligne est rangée dans la sous-commande de son vendeur (créée si besoin). */
    public void ajouterLigne(Long boutiqueId, LigneCommande ligne) {
        SousCommande cible = null;
        for (SousCommande sc : sousCommandes) {
            if (sc.getBoutiqueId().equals(boutiqueId)) {
                cible = sc;
                break;
            }
        }
        if (cible == null) {
            cible = new SousCommande(boutiqueId);
            sousCommandes.add(cible);
        }
        cible.ajouterLigne(ligne);
    }

    public BigDecimal total() {
        BigDecimal somme = BigDecimal.ZERO;
        for (SousCommande sc : sousCommandes) {
            somme = somme.add(sc.sousTotal());
        }
        return somme;
    }

    /** RG-06 : non payée 15 minutes après sa création. */
    public boolean estExpiree(LocalDateTime maintenant) {
        return statut == StatutCommande.EN_ATTENTE
                && !maintenant.isBefore(dateCreation.plus(DELAI_EXPIRATION));
    }

    public void expirer() {
        if (statut != StatutCommande.EN_ATTENTE) {
            throw new TransitionStatutException("Seule une commande en attente peut expirer.");
        }
        statut = StatutCommande.EXPIREE;
    }

    /** Paiement confirmé : la commande et ses sous-commandes passent à PAYEE. */
    public void marquerPayee() {
        if (statut != StatutCommande.EN_ATTENTE) {
            throw new TransitionStatutException("Seule une commande en attente peut être payée.");
        }
        statut = StatutCommande.PAYEE;
        for (SousCommande sc : sousCommandes) {
            sc.changerStatut(StatutSousCommande.PAYEE);
        }
    }

    /** EF-19 et RG-11 : annulation possible tant qu'aucune sous-commande n'est expédiée ou livrée. */
    public void annuler() {
        if (statut != StatutCommande.EN_ATTENTE && statut != StatutCommande.PAYEE) {
            throw new TransitionStatutException("Cette commande ne peut plus être annulée.");
        }
        for (SousCommande sc : sousCommandes) {
            if (sc.estExpediee()) {
                throw new TransitionStatutException("Une sous-commande est déjà expédiée : annulation impossible.");
            }
        }
        statut = StatutCommande.ANNULEE;
    }

    /** RG-12 : la commande est LIVREE quand toutes ses sous-commandes le sont. */
    public StatutCommande calculerStatut() {
        if (statut == StatutCommande.PAYEE && !sousCommandes.isEmpty()) {
            boolean toutesLivrees = true;
            for (SousCommande sc : sousCommandes) {
                if (sc.getStatut() != StatutSousCommande.LIVREE) {
                    toutesLivrees = false;
                    break;
                }
            }
            if (toutesLivrees) {
                return StatutCommande.LIVREE;
            }
        }
        return statut;
    }

    public void mettreAJourStatut() {
        statut = calculerStatut();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Long getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(Long utilisateurId) { this.utilisateurId = utilisateurId; }
    public Long getAdresseId() { return adresseId; }
    public void setAdresseId(Long adresseId) { this.adresseId = adresseId; }
    public StatutCommande getStatut() { return statut; }
    public void setStatut(StatutCommande statut) { this.statut = statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public List<SousCommande> getSousCommandes() { return sousCommandes; }
    public void setSousCommandes(List<SousCommande> sousCommandes) { this.sousCommandes = sousCommandes; }
}
