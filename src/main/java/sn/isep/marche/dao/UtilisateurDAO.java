package sn.isep.marche.dao;

import sn.isep.marche.modele.Role;
import sn.isep.marche.modele.Utilisateur;
import sn.isep.marche.util.ConnexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

public class UtilisateurDAO {

    private static final String INSERT =
            "INSERT INTO utilisateur (nom, email, mot_de_passe_hache, sel, telephone, role) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_PAR_ID = "SELECT * FROM utilisateur WHERE id = ?";
    private static final String SELECT_PAR_EMAIL = "SELECT * FROM utilisateur WHERE email = ?";
    private static final String DELETE = "DELETE FROM utilisateur WHERE id = ?";

    /** Insère l'utilisateur, puis renseigne son id et sa date de création générés par MySQL. */
    public void ajouter(Utilisateur u) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getMotDePasseHache());
            ps.setString(4, u.getSel());
            ps.setString(5, u.getTelephone());
            ps.setString(6, u.getRole().name());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    u.setId(cles.getLong(1));
                }
            }
        }
        trouverParId(u.getId()).ifPresent(r -> u.setDateCreation(r.getDateCreation()));
    }

    public Optional<Utilisateur> trouverParId(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_PAR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Utilisateur> trouverParEmail(String email) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_PAR_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapper(rs)) : Optional.empty();
            }
        }
    }

    public void supprimer(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(DELETE)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Utilisateur mapper(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getLong("id"));
        u.setNom(rs.getString("nom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasseHache(rs.getString("mot_de_passe_hache"));
        u.setSel(rs.getString("sel"));
        u.setTelephone(rs.getString("telephone"));
        u.setRole(Role.valueOf(rs.getString("role")));
        Timestamp t = rs.getTimestamp("date_creation");
        if (t != null) {
            u.setDateCreation(t.toLocalDateTime());
        }
        return u;
    }
}
