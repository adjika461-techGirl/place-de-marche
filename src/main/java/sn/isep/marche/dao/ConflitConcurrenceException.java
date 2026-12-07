package sn.isep.marche.dao;

/** L'enregistrement a été modifié par quelqu'un d'autre depuis sa lecture (verrou optimiste). */
public class ConflitConcurrenceException extends RuntimeException {
    public ConflitConcurrenceException(String message) {
        super(message);
    }
}
