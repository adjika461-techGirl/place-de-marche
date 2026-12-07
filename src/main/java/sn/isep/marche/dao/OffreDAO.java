package sn.isep.marche.dao;

import sn.isep.marche.modele.EtatOffre;
import sn.isep.marche.modele.Offre;
import sn.isep.marche.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OffreDAO {

    private static final String INSERT =
            "INSERT INTO offre (produit_id, boutique_id, prix, stock_physique, stock_reserve, "
            + "seuil_alerte, etat, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT_PAR_ID = "SELECT * FROM offre WHERE id = ?";
    private static final String SELECT_PAR_PRODUIT = "SELECT * FROM offre WHERE produit_id = ? ORDER BY prix";
    private static final String SELECT_PAR_BOUTIQUE = "SELECT * FROM offre WHERE boutique_id = ? ORDER BY id";
    private static final String UPDATE_AVEC_VERSION =
            "UPDATE offre SET prix = ?, stock_physique = ?, stock_reserve = ?, seuil_alerte = ?, "
            + "etat = ?, active = ?, version = version + 1 WHERE id = ? AND version = ?";
    private static final String DELETE = "DELETE FROM offre WHERE id = ?";

    /** Insère l'offre et renseigne son id généré (version à 0 par défaut en base). */
    public void ajouter(Offre o) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, o.getProduitId());
            ps.setLong(2, o.getBoutiqueId());
            ps.setBigDecimal(3, o.getPrix());
            ps.setInt(4, o.getStockPhysique());
            ps.setInt(5, o.getStockReserve());
            ps.setInt(6, o.getSeuilAlerte());
            ps.setString(7, o.getEtat().name());
            ps.setBoolean(8, o.isActive());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    o.setId(cles.getLong(1));
                }
            }
        }
    }

    public Optional<Offre> trouverParId(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_PAR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    public List<Offre> listerParProduit(Long produitId) throws SQLException {
        return lister(SELECT_PAR_PRODUIT, produitId);
    }

    public List<Offre> listerParBoutique(Long boutiqueId) throws SQLException {
        return lister(SELECT_PAR_BOUTIQUE, boutiqueId);
    }

    /** Offres d'une boutique dont le stock disponible est sous le seuil d'alerte. */
    public List<Offre> listerSousSeuilAlerte(Long boutiqueId) throws SQLException {
        List<Offre> resultat = new ArrayList<>();
        for (Offre o : listerParBoutique(boutiqueId)) {
            if (o.estSousSeuilAlerte()) {
                resultat.add(o);
            }
        }
        return resultat;
    }

    /**
     * Enregistre l'état actuel de l'offre (stocks, prix, état, activation).
     * Réussit seulement si la version en base est celle lue ; sinon lève ConflitConcurrenceException.
     */
    public void mettreAJourStock(Offre o) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(UPDATE_AVEC_VERSION)) {
            ps.setBigDecimal(1, o.getPrix());
            ps.setInt(2, o.getStockPhysique());
            ps.setInt(3, o.getStockReserve());
            ps.setInt(4, o.getSeuilAlerte());
            ps.setString(5, o.getEtat().name());
            ps.setBoolean(6, o.isActive());
            ps.setLong(7, o.getId());
            ps.setInt(8, o.getVersion());
            if (ps.executeUpdate() == 0) {
                throw new ConflitConcurrenceException(
                        "L'offre " + o.getId() + " a été modifiée par quelqu'un d'autre (version "
                        + o.getVersion() + " périmée).");
            }
            o.setVersion(o.getVersion() + 1);
        }
    }

    public void supprimer(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private List<Offre> lister(String sql, Long param) throws SQLException {
        List<Offre> resultat = new ArrayList<>();
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(mapper(rs));
                }
            }
        }
        return resultat;
    }

    private Offre mapper(ResultSet rs) throws SQLException {
        Offre o = new Offre(
                rs.getLong("produit_id"),
                rs.getLong("boutique_id"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock_physique"),
                rs.getInt("seuil_alerte"),
                EtatOffre.valueOf(rs.getString("etat")));
        o.setId(rs.getLong("id"));
        o.setStockReserve(rs.getInt("stock_reserve"));
        o.setVersion(rs.getInt("version"));
        if (!rs.getBoolean("active")) {
            o.desactiver();
        }
        return o;
    }
}
