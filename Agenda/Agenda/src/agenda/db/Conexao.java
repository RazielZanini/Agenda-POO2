package agenda.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

public class Conexao {
    private static final Logger LOG = Logger.getLogger(Conexao.class.getName());

    // Ajuste o usuário e a senha conforme o seu MySQL
    private static final String URL = "jdbc:mysql://localhost:3306/agenda?createDatabaseIfNotExist=true";
    private static final String USUARIO = "root";
    private static final String SENHA = "root";

    public static Connection conectar() throws SQLException {
        LOG.finer("Abrindo conexão com o banco: " + URL);
        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
