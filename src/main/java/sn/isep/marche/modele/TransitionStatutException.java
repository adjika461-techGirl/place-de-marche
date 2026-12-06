package sn.isep.marche.modele;

/** RG-11 et RG-13 : changement de statut refusé. */
public class TransitionStatutException extends RuntimeException {
    public TransitionStatutException(String message) {
        super(message);
    }
}
