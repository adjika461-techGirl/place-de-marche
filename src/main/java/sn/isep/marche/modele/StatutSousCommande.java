package sn.isep.marche.modele;

public enum StatutSousCommande {
    EN_ATTENTE, PAYEE, EN_PREPARATION, EXPEDIEE, LIVREE;

    /** RG-13 : seule la transition vers le statut suivant est autorisée. */
    public boolean peutPasserA(StatutSousCommande cible) {
        return cible.ordinal() == this.ordinal() + 1;
    }
}
