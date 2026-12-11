package mx.edu.utez.puntocafe.bd;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static final Properties PROPS = new Properties();
    private static boolean bdHabilitada = false;

    static {
        try (InputStream is = ConexionBD.class.getClassLoader().getResourceAsStream("credentials.properties")) {
            if (is != null) {
                PROPS.load(is);
                String enabled = PROPS.getProperty("db.enabled", "false");
                bdHabilitada = "true".equalsIgnoreCase(enabled.trim());
            }
        } catch (Exception e) {
            bdHabilitada = false;
        }
    }

    public static boolean estaHabilitada() {
        return bdHabilitada;
    }

    public static Connection obtenerConexion() throws SQLException {
        if (!bdHabilitada) {
            return null;
        }
        DriverManager.setLoginTimeout(2);
        String motor = PROPS.getProperty("db.engine", "ORACLE").trim().toUpperCase();

        try {
            if ("MYSQL".equals(motor)) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                String url = PROPS.getProperty("mysql.url");
                String user = PROPS.getProperty("mysql.user");
                String pass = PROPS.getProperty("mysql.pass");
                return DriverManager.getConnection(url, user, pass);
            } else {
                Class.forName("oracle.jdbc.OracleDriver");
                URL walletUrl = ConexionBD.class.getClassLoader().getResource("wallet/");
                if (walletUrl == null) {
                    throw new SQLException("No se encontró la carpeta wallet.");
                }
                String walletPath = new File(walletUrl.toURI()).getAbsolutePath().replace("\\", "/");
                String dbName = PROPS.getProperty("db.name");
                String dbUser = PROPS.getProperty("db.user");
                String dbPass = PROPS.getProperty("db.pass");
                String jdbcUrl = "jdbc:oracle:thin:@" + dbName + "?TNS_ADMIN=" + walletPath;
                return DriverManager.getConnection(jdbcUrl, dbUser, dbPass);
            }
        } catch (Exception e) {
            bdHabilitada = false;
            throw new SQLException("No se pudo conectar a la base de datos: " + e.getMessage(), e);
        }
    }
}
