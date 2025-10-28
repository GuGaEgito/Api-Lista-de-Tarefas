package bd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBD {

    // Configurações de conexão com o banco de dados MySQL
    private static final String URL =
        "jdbc:mysql://localhost:3306/tarefasdb"
        + "?useSSL=false"
        + "&allowPublicKeyRetrieval=true"
        + "&useUnicode=true"
        + "&characterEncoding=UTF-8"
        + "&serverTimezone=America/Sao_Paulo";

    private static final String USER = "root";
    private static final String PASSWORD = "1234";

    // Carrega o driver JDBC do MySQL
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver do MySQL não encontrado.", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
