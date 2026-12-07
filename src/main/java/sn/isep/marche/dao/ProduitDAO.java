package sn.isep.marche.dao;

import sn.isep.marche.modele.Produit;
import sn.isep.marche.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Persistance des produits. La table produit ne contient pas de colonne pour les attributs
 * (liste d'AttributProduit) : ils ne sont donc ni écrits ni relus ici.
 */
public class ProduitDAO {

    private static final String INSERT =
            "INSERT INTO produit (categorie_id, nom, description, marque) VALUES (?, ?, ?, ?)";
    private static final String SELECT_PAR_ID = "SELECT * FROM produit WHERE id = ?";
    private static final String SELECT_PAR_CATEGORIE =
            "SELECT * FROM produit WHERE categorie_id = ? ORDER BY nom";
    private static final String SELECT_PAR_NOM =
            "SELECT * FROM produit WHERE nom LIKE ? ORDER BY nom";
    private static final String DELETE = "DELETE FROM produit WHERE id = ?";

    /** Insère le produit, puis renseigne son id et sa date de création générés par MySQL. */
    public void ajouter(Produit p) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, p.getCategorieId());
            ps.setString(2, p.getNom());
            ps.setString(3, p.getDescription());
            ps.setString(4, p.getMarque());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    p.setId(cles.getLong(1));
                }
            }
        }
        trouverParId(p.getId()).ifPresent(r -> p.setDateCreation(r.getDateCreation()));
    }

    public Optional<Produit> trouverParId(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_PAR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    public List<Produit> listerParCategorie(Long categorieId) throws SQLException {
        return lister(SELECT_PAR_CATEGORIE, String.valueOf(categorieId), true);
    }

    /** Recherche par morceau de nom (insensible à la casse avec la collation par défaut). */
    public List<Produit> rechercherParNom(String morceau) throws SQLException {
        return lister(SELECT_PAR_NOM, "%" + morceau + "%", false);
    }

    public void supprimer(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private List<Produit> lister(String sql, String param, boolean numerique) throws SQLException {
        List<Produit> resultat = new ArrayList<>();
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (numerique) {
                ps.setLong(1, Long.parseLong(param));
            } else {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(mapper(rs));
                }
            }
        }
        return resultat;
    }

    private Produit mapper(ResultSet rs) throws SQLException {
        Produit p = new Produit();
        p.setId(rs.getLong("id"));
        p.setCategorieId(rs.getLong("categorie_id"));
        p.setNom(rs.getString("nom"));
        p.setDescription(rs.getString("description"));
        p.setMarque(rs.getString("marque"));
        Timestamp t = rs.getTimestamp("date_creation");
        if (t != null) {
            p.setDateCreation(t.toLocalDateTime());
        }
        return p;
    }
}
