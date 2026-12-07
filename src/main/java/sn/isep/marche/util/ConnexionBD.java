package sn.isep.marche.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConnexionBD {

    private static final Properties CONFIG = charger();

    private ConnexionBD() {}

    private static Properties charger() {
        Properties p = new Properties();
        try (InputStream in = ConnexionBD.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException("db.properties introuvable dans resources");
            }
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Lecture de db.properties impossible", e);
        }
        return p;
    }

    public static Connection obtenir() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getProperty("db.url"),
                CONFIG.getProperty("db.user"),
                CONFIG.getProperty("db.password"));
    }
}
