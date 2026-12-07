package sn.isep.marche.dao;

import sn.isep.marche.modele.Boutique;
import sn.isep.marche.modele.StatutBoutique;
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

public class BoutiqueDAO {

    private static final String INSERT =
            "INSERT INTO boutique (utilisateur_id, nom, description, coordonnees_reversement, statut, taux_commission) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_PAR_ID = "SELECT * FROM boutique WHERE id = ?";
    private static final String SELECT_PAR_NOM = "SELECT * FROM boutique WHERE nom = ?";
    private static final String SELECT_PAR_STATUT = "SELECT * FROM boutique WHERE statut = ? ORDER BY nom";
    private static final String UPDATE_STATUT = "UPDATE boutique SET statut = ? WHERE id = ?";
    private static final String DELETE = "DELETE FROM boutique WHERE id = ?";

    /** Insère la boutique et renseigne son id généré. */
    public void ajouter(Boutique b) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, b.getUtilisateurId());
            ps.setString(2, b.getNom());
            ps.setString(3, b.getDescription());
            ps.setString(4, b.getCoordonneesReversement());
            ps.setString(5, b.getStatut().name());
            if (b.getTauxCommission() == null) {
                ps.setNull(6, Types.DECIMAL);
            } else {
                ps.setBigDecimal(6, b.getTauxCommission());
            }
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    b.setId(cles.getLong(1));
                }
            }
        }
    }

    public Optional<Boutique> trouverParId(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_PAR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Boutique> trouverParNom(String nom) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_PAR_NOM)) {
            ps.setString(1, nom);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    public List<Boutique> listerParStatut(StatutBoutique statut) throws SQLException {
        List<Boutique> resultat = new ArrayList<>();
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_PAR_STATUT)) {
            ps.setString(1, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultat.add(mapper(rs));
                }
            }
        }
        return resultat;
    }

    /** Enregistre le statut actuel de l'objet (après valider(), suspendre() ou reactiver()). */
    public void mettreAJourStatut(Boutique b) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(UPDATE_STATUT)) {
            ps.setString(1, b.getStatut().name());
            ps.setLong(2, b.getId());
            ps.executeUpdate();
        }
    }

    public void supprimer(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Boutique mapper(ResultSet rs) throws SQLException {
        Boutique b = new Boutique();
        b.setId(rs.getLong("id"));
        b.setUtilisateurId(rs.getLong("utilisateur_id"));
        b.setNom(rs.getString("nom"));
        b.setDescription(rs.getString("description"));
        b.setCoordonneesReversement(rs.getString("coordonnees_reversement"));
        b.setStatut(StatutBoutique.valueOf(rs.getString("statut")));
        b.setTauxCommission(rs.getBigDecimal("taux_commission"));
        return b;
    }
}
