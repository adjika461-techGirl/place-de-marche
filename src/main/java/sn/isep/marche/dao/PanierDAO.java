package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import sn.isep.marche.modele.EtatOffre;
import sn.isep.marche.modele.LignePanier;
import sn.isep.marche.modele.Offre;
import sn.isep.marche.modele.Panier;
import sn.isep.marche.util.ConnexionBD;

/** Persistance du panier (EF-16). */
public class PanierDAO {

    private static final String SELECT_PANIER = "SELECT id FROM panier WHERE utilisateur_id = ?";
    private static final String INSERT_PANIER = "INSERT INTO panier (utilisateur_id) VALUES (?)";
    private static final String SELECT_LIGNES =
            "SELECT lp.id AS ligne_id, lp.quantite, o.* FROM ligne_panier lp "
            + "JOIN offre o ON o.id = lp.offre_id WHERE lp.panier_id = ? ORDER BY lp.id";
    private static final String DELETE_LIGNES = "DELETE FROM ligne_panier WHERE panier_id = ?";
    private static final String INSERT_LIGNE =
            "INSERT INTO ligne_panier (panier_id, offre_id, quantite) VALUES (?, ?, ?)";

    /** Retourne le panier du client avec ses lignes, et le crée s'il n'existe pas encore. */
    public Panier chargerOuCreer(Long utilisateurId) throws SQLException {
        try (Connection c = ConnexionBD.obtenir()) {
            Panier panier = new Panier(utilisateurId);
            try (PreparedStatement ps = c.prepareStatement(SELECT_PANIER)) {
                ps.setLong(1, utilisateurId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        panier.setId(rs.getLong("id"));
                    }
                }
            }
            if (panier.getId() == null) {
                try (PreparedStatement ps = c.prepareStatement(INSERT_PANIER, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, utilisateurId);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            panier.setId(keys.getLong(1));
                        }
                    }
                }
                return panier;
            }
            try (PreparedStatement ps = c.prepareStatement(SELECT_LIGNES)) {
                ps.setLong(1, panier.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LignePanier ligne = new LignePanier();
                        ligne.setId(rs.getLong("ligne_id"));
                        ligne.setQuantite(rs.getInt("quantite"));
                        ligne.setOffre(lireOffre(rs));
                        panier.getLignes().add(ligne);
                    }
                }
            }
            return panier;
        }
    }

    /** Enregistre l'état actuel du panier : les lignes sont remplacées dans une transaction. */
    public void enregistrer(Panier panier) throws SQLException {
        if (panier.getId() == null) {
            throw new IllegalStateException("Le panier n'existe pas encore en base.");
        }
        try (Connection c = ConnexionBD.obtenir()) {
            boolean ancienAutoCommit = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                viderLignes(c, panier.getId());
                if (!panier.getLignes().isEmpty()) {
                    try (PreparedStatement ps = c.prepareStatement(INSERT_LIGNE)) {
                        for (LignePanier l : panier.getLignes()) {
                            ps.setLong(1, panier.getId());
                            ps.setLong(2, l.getOffre().getId());
                            ps.setInt(3, l.getQuantite());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(ancienAutoCommit);
            }
        }
    }

    /** À appeler dans la transaction de la commande, une fois celle-ci créée. */
    public void viderLignes(Connection c, Long panierId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(DELETE_LIGNES)) {
            ps.setLong(1, panierId);
            ps.executeUpdate();
        }
    }

    private Offre lireOffre(ResultSet rs) throws SQLException {
        Offre o = new Offre();
        o.setId(rs.getLong("id"));
        o.setProduitId(rs.getLong("produit_id"));
        o.setBoutiqueId(rs.getLong("boutique_id"));
        o.setPrix(rs.getBigDecimal("prix"));
        o.setStockPhysique(rs.getInt("stock_physique"));
        o.setStockReserve(rs.getInt("stock_reserve"));
        o.setSeuilAlerte(rs.getInt("seuil_alerte"));
        o.setEtat(EtatOffre.valueOf(rs.getString("etat")));
        o.setActive(rs.getBoolean("active"));
        o.setVersion(rs.getInt("version"));
        Timestamp t = rs.getTimestamp("date_creation");
        if (t != null) {
            o.setDateCreation(t.toLocalDateTime());
        }
        return o;
    }
}
