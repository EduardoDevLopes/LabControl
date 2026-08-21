package br.com.labcontrol.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Implementação concreta de ConnectionFactory para MySQL.
 *
 * Refatoração em relação à antiga classe util.Conexao:
 * a URL/usuário/senha agora podem ser sobrescritos por variáveis de
 * ambiente (DB_URL, DB_USER, DB_PASSWORD), evitando a credencial
 * hard-coded que existia no código original — um problema de segurança
 * além de um code smell (configuração embutida no código-fonte).
 */
public class MySqlConnectionFactory implements ConnectionFactory {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/labcontrol";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private final String url;
    private final String usuario;
    private final String senha;

    public MySqlConnectionFactory() {
        this.url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        this.usuario = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
        this.senha = System.getenv().getOrDefault("DB_PASSWORD", DEFAULT_PASSWORD);
    }

    public MySqlConnectionFactory(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }
}
