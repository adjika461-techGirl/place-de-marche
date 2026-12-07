package sn.isep.marche.dao;

import sn.isep.marche.modele.Categorie;
import sn.isep.marche.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategorieDAO {

    private static final String INSERT =
            "INSERT INTO categorie (nom, parent_id, taux_commission) VALUES (?, ?, ?)";
    private static final String SELECT_PAR_ID = "SELECT * FROM categorie WHERE id = ?";
    private static final String SELECT_PAR_NOM = "SELECT * FROM categorie WHERE nom = ?";
    private static final String SELECT_RACINES =
            "SELECT * FROM categorie WHERE parent_id IS NULL ORDER BY nom";
    private static final String SELECT_ENFANTS =
            "SELECT * FROM categorie WHERE parent_id = ? ORDER BY nom";
    private static final String DELETE = "DELETE FROM categorie WHERE id = ?";

    /** Insère la catégorie et renseigne son id généré. */
    public void ajouter(Categorie cat) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cat.getNom());
            if (cat.getParentId() == null) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, cat.getParentId());
            }
            if (cat.getTauxCommission() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setBigDecimal(3, cat.getTauxCommission());
            }
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    cat.setId(cles.getLong(1));
                }
            }
        }
    }

    public Optional<Categorie> trouverParId(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_PAR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Categorie> trouverParNom(String nom) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_PAR_NOM)) {
            ps.setString(1, nom);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    /** Catégories de premier niveau (sans parent). */
    public List<Categorie> listerRacines() throws SQLException {
        List<Categorie> resultat = new ArrayList<>();
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_RACINES);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultat.add(mapper(rs));
            }
        }
        return resultat;
    }

    public List<Categorie> listerSousCategories(Long parentId) throws SQLException {
        List<Categorie> resultat = new ArrayList<>();
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_ENFANTS)) {
            ps.setLong(1, parentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(mapper(rs));
                }
            }
        }
        return resultat;
    }

    public void supprimer(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Categorie mapper(ResultSet rs) throws SQLException {
        Categorie cat = new Categorie();
        cat.setId(rs.getLong("id"));
        cat.setNom(rs.getString("nom"));
        long parent = rs.getLong("parent_id");
        cat.setParentId(rs.wasNull() ? null : parent);
        cat.setTauxCommission(rs.getBigDecimal("taux_commission"));
        return cat;
    }
}
