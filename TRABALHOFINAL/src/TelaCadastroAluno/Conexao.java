package TelaCadastroAluno;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    public static Connection conectar() throws SQLException {
        String url = "jdbc:sqlserver://localhost:1433;databaseName=GYM;encrypt=true;integratedSecurity=true;trustServerCertificate=true;";
        return DriverManager.getConnection(url);
    }
}

