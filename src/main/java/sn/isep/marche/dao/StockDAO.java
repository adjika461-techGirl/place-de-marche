package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import sn.isep.marche.modele.StockInsuffisantException;
import sn.isep.marche.modele.TypeMouvement;

/**
 * Opérations de stock destinées à une transaction gérée par le service
 * (EF-13, EF-14, RG-03, RG-07). Chaque méthode reçoit la connexion de la transaction.
 */
public class StockDAO {

    /** RG-07 : la condition dans le WHERE rend la réservation atomique. */
    private static final String RESERVER =
            "UPDATE offre SET stock_reserve = stock_reserve + ?, version = version + 1 "
            + "WHERE id = ? AND active = TRUE AND stock_physique - stock_reserve >= ?";

    private static final String LIBERER =
            "UPDATE offre SET stock_reserve = stock_reserve - ?, version = version + 1 "
            + "WHERE id = ? AND stock_reserve >= ?";

    private static final String DECREMENTER =
            "UPDATE offre SET stock_reserve = stock_reserve - ?, stock_physique = stock_physique - ?, "
            + "version = version + 1 WHERE id = ? AND stock_reserve >= ?";

    private static final String MOUVEMENT =
            "INSERT INTO mouvement_stock (offre_id, type_mouvement, quantite, motif) VALUES (?, ?, ?, ?)";

    /** EF-14 : réservation à la création de la commande. */
    public void reserver(Connection c, long offreId, int quantite, String motif) throws SQLException {
        verifier(quantite);
        try (PreparedStatement ps = c.prepareStatement(RESERVER)) {
            ps.setInt(1, quantite);
            ps.setLong(2, offreId);
            ps.setInt(3, quantite);
            if (ps.executeUpdate() == 0) {
                throw new StockInsuffisantException(
                        "Stock insuffisant ou offre indisponible (offre " + offreId + ").");
            }
        }
        enregistrerMouvement(c, offreId, TypeMouvement.RESERVATION, quantite, motif);
    }

    /** EF-14 et RG-06 : libération du stock réservé (annulation ou expiration). */
    public void liberer(Connection c, long offreId, int quantite, String motif) throws SQLException {
        verifier(quantite);
        try (PreparedStatement ps = c.prepareStatement(LIBERER)) {
            ps.setInt(1, quantite);
            ps.setLong(2, offreId);
            ps.setInt(3, quantite);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Impossible de libérer plus que le stock réservé (offre " + offreId + ").");
            }
        }
        enregistrerMouvement(c, offreId, TypeMouvement.LIBERATION, quantite, motif);
    }

    /** EF-14 : décrément définitif au paiement. */
    public void decrementer(Connection c, long offreId, int quantite, String motif) throws SQLException {
        verifier(quantite);
        try (PreparedStatement ps = c.prepareStatement(DECREMENTER)) {
            ps.setInt(1, quantite);
            ps.setInt(2, quantite);
            ps.setLong(3, offreId);
            ps.setInt(4, quantite);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Impossible de décrémenter plus que le stock réservé (offre " + offreId + ").");
            }
        }
        enregistrerMouvement(c, offreId, TypeMouvement.SORTIE, quantite, motif);
    }

    /** EF-13 : chaque mouvement de stock est historisé. */
    public void enregistrerMouvement(Connection c, long offreId, TypeMouvement type, int quantite, String motif)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(MOUVEMENT)) {
            ps.setLong(1, offreId);
            ps.setString(2, type.name());
            ps.setInt(3, quantite);
            ps.setString(4, motif);
            ps.executeUpdate();
        }
    }

    private void verifier(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }
    }
}
