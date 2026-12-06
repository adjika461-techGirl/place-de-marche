package sn.isep.marche.modele;

/** RG-03 et RG-04 : le stock disponible ne peut jamais être négatif. */
public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(String message) {
        super(message);
    }
}
