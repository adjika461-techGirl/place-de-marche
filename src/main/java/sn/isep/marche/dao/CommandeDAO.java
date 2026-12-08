package sn.isep.marche.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import sn.isep.marche.modele.Commande;
import sn.isep.marche.modele.LigneCommande;
import sn.isep.marche.modele.SousCommande;
import sn.isep.marche.modele.StatutCommande;
import sn.isep.marche.modele.StatutSousCommande;
import sn.isep.marche.util.ConnexionBD;

/** Persistance des commandes, sous-commandes et lignes (EF-17, EF-18). */
public class CommandeDAO {

    private static final String INSERT_COMMANDE =
            "INSERT INTO commande (numero, utilisateur_id, adresse_id, statut, total, date_creation) "
            + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String INSERT_SOUS_COMMANDE =
            "INSERT INTO sous_commande (commande_id, boutique_id, sous_total, statut) VALUES (?, ?, ?, ?)";
    private static final String INSERT_LIGNE =
            "INSERT INTO ligne_commande (sous_commande_id, offre_id, quantite, prix_unitaire, taux_commission) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_COMMANDE = "SELECT * FROM commande WHERE id = ?";
    private static final String SELECT_SOUS_COMMANDES = "SELECT * FROM sous_commande WHERE commande_id = ? ORDER BY id";
    private static final String SELECT_LIGNES = "SELECT * FROM ligne_commande WHERE sous_commande_id = ? ORDER BY id";
    private static final String SELECT_PAR_UTILISATEUR =
            "SELECT id FROM commande WHERE utilisateur_id = ? ORDER BY date_creation DESC";
    private static final String SELECT_EXPIREES =
            "SELECT id FROM commande WHERE statut = 'EN_ATTENTE' AND date_creation <= ?";

    private static final String UPDATE_STATUT = "UPDATE commande SET statut = ? WHERE id = ?";
    private static final String UPDATE_STATUT_SOUS_COMMANDE = "UPDATE sous_commande SET statut = ? WHERE id = ?";

    /** Enregistre la commande, ses sous-commandes et leurs lignes dans la transaction de la connexion reçue. */
    public void creer(Connection c, Commande commande) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(INSERT_COMMANDE, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, commande.getNumero());
            ps.setLong(2, commande.getUtilisateurId());
            ps.setLong(3, commande.getAdresseId());
            ps.setString(4, commande.getStatut().name());
            ps.setBigDecimal(5, commande.total());
            ps.setTimestamp(6, Timestamp.valueOf(commande.getDateCreation()));
            ps.executeUpdate();
            commande.setId(cleGeneree(ps));
        }
        for (SousCommande sc : commande.getSousCommandes()) {
            sc.setCommandeId(commande.getId());
            try (PreparedStatement ps = c.prepareStatement(INSERT_SOUS_COMMANDE, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, commande.getId());
                ps.setLong(2, sc.getBoutiqueId());
                ps.setBigDecimal(3, sc.sousTotal());
                ps.setString(4, sc.getStatut().name());
                ps.executeUpdate();
                sc.setId(cleGeneree(ps));
            }
            try (PreparedStatement ps = c.prepareStatement(INSERT_LIGNE)) {
                for (LigneCommande l : sc.getLignes()) {
                    l.setSousCommandeId(sc.getId());
                    ps.setLong(1, sc.getId());
                    ps.setLong(2, l.getOffreId());
                    ps.setInt(3, l.getQuantite());
                    ps.setBigDecimal(4, l.getPrixUnitaire());
                    ps.setBigDecimal(5, l.getTauxCommission());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
        }
    }

    public Optional<Commande> trouverParId(Long id) throws SQLException {
        try (Connection c = ConnexionBD.obtenir()) {
            return charger(c, id);
        }
    }

    /** EF-18 : historique des commandes d'un client, de la plus récente à la plus ancienne. */
    public List<Commande> listerParUtilisateur(Long utilisateurId) throws SQLException {
        List<Commande> resultat = new ArrayList<>();
        try (Connection c = ConnexionBD.obtenir()) {
            List<Long> ids = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(SELECT_PAR_UTILISATEUR)) {
                ps.setLong(1, utilisateurId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ids.add(rs.getLong("id"));
                    }
                }
            }
            for (Long id : ids) {
                charger(c, id).ifPresent(resultat::add);
            }
        }
        return resultat;
    }

    /** RG-06 : identifiants des commandes non payées créées avant la limite donnée. */
    public List<Long> listerIdsExpirees(LocalDateTime limite) throws SQLException {
        List<Long> ids = new ArrayList<>();
        try (Connection c = ConnexionBD.obtenir();
             PreparedStatement ps = c.prepareStatement(SELECT_EXPIREES)) {
            ps.setTimestamp(1, Timestamp.valueOf(limite));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getLong("id"));
                }
            }
        }
        return ids;
    }

    public void mettreAJourStatut(Connection c, Long commandeId, StatutCommande statut) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(UPDATE_STATUT)) {
            ps.setString(1, statut.name());
            ps.setLong(2, commandeId);
            ps.executeUpdate();
        }
    }

    public void mettreAJourStatutSousCommande(Connection c, Long sousCommandeId, StatutSousCommande statut)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(UPDATE_STATUT_SOUS_COMMANDE)) {
            ps.setString(1, statut.name());
            ps.setLong(2, sousCommandeId);
            ps.executeUpdate();
        }
    }

    private Optional<Commande> charger(Connection c, Long id) throws SQLException {
        Commande commande = new Commande();
        try (PreparedStatement ps = c.prepareStatement(SELECT_COMMANDE)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                commande.setId(rs.getLong("id"));
                commande.setNumero(rs.getString("numero"));
                commande.setUtilisateurId(rs.getLong("utilisateur_id"));
                commande.setAdresseId(rs.getLong("adresse_id"));
                commande.setStatut(StatutCommande.valueOf(rs.getString("statut")));
                commande.setDateCreation(rs.getTimestamp("date_creation").toLocalDateTime());
            }
        }
        try (PreparedStatement ps = c.prepareStatement(SELECT_SOUS_COMMANDES)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SousCommande sc = new SousCommande(rs.getLong("boutique_id"));
                    sc.setId(rs.getLong("id"));
                    sc.setCommandeId(id);
                    sc.setStatut(StatutSousCommande.valueOf(rs.getString("statut")));
                    commande.getSousCommandes().add(sc);
                }
            }
        }
        for (SousCommande sc : commande.getSousCommandes()) {
            try (PreparedStatement ps = c.prepareStatement(SELECT_LIGNES)) {
                ps.setLong(1, sc.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        LigneCommande l = new LigneCommande(rs.getLong("offre_id"), rs.getInt("quantite"),
                                rs.getBigDecimal("prix_unitaire"), rs.getBigDecimal("taux_commission"));
                        l.setId(rs.getLong("id"));
                        l.setSousCommandeId(sc.getId());
                        sc.ajouterLigne(l);
                    }
                }
            }
        }
        return Optional.of(commande);
    }

    private long cleGeneree(PreparedStatement ps) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getLong(1);
            }
            throw new SQLException("Aucune clé générée par la base.");
        }
    }
}
