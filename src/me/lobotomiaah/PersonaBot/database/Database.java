package me.lobotomiaah.PersonaBot.database;

import me.lobotomiaah.PersonaBot.model.Shadow;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class Database {

    private static final String URL =
            "jdbc:sqlite:data/PersonaBot.db";

    // =========================================================
    // CONEXÃO
    // =========================================================

    public static Connection conectar() throws SQLException {

        Connection connection = DriverManager.getConnection(URL);

        try (Statement statement = connection.createStatement()) {

            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");

            return connection;

        } catch (SQLException e) {

            connection.close();
            throw e;
        }
    }

    // =========================================================
    // REGISTRO DE JOGADORES
    // =========================================================

    public static boolean registrarJogador(long discordId) {

        String sql = """
            INSERT INTO players(discord_id)
            VALUES(?)
            ON CONFLICT(discord_id) DO NOTHING
            """;

        try (Connection connection = conectar();
             var statement = connection.prepareStatement(sql)) {

            statement.setLong(1, discordId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Erro ao registrar jogador.", e
            );
        }
    }

    // =========================================================
    // INICIALIZAÇÃO
    // =========================================================

    public static void inicializadorBanco() {

        try {
            Files.createDirectories(Path.of("data"));

            try (Connection connection = conectar()) {

                criarTabelas(connection);
                migrarBanco(connection);

                System.out.println(
                        "Banco inicializado com sucesso."
                );
            }

        } catch (SQLException | IOException e) {

            throw new IllegalStateException(
                    "Erro ao inicializar banco de dados.", e
            );
        }
    }

    // =========================================================
    // TABELAS
    // =========================================================

    private static void criarTabelas(Connection connection)
            throws SQLException {

        try (Statement statement = connection.createStatement()) {

            // -------------------------------------------------
            // PLAYERS
            // -------------------------------------------------

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS players(
                    discord_id INTEGER PRIMARY KEY,
                    yen INTEGER NOT NULL DEFAULT 500,
                    level INTEGER NOT NULL DEFAULT 1,
                    exp INTEGER NOT NULL DEFAULT 0,
                    active_persona_id INTEGER
                )
                """);

            // -------------------------------------------------
            // PERSONAS
            // -------------------------------------------------

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS personas(
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                    arcana TEXT NOT NULL,
                    base_level INTEGER NOT NULL,
                    rarity TEXT NOT NULL DEFAULT 'COMMON',
                    exp INTEGER NOT NULL DEFAULT 0
                )
                """);

            // -------------------------------------------------
            // PERSONAS DO JOGADOR
            // -------------------------------------------------

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS player_personas(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    discord_id INTEGER NOT NULL,
                    persona_id INTEGER NOT NULL,
                    level INTEGER NOT NULL DEFAULT 1,
                    exp INTEGER NOT NULL DEFAULT 0,

                    FOREIGN KEY(discord_id)
                        REFERENCES players(discord_id),

                    FOREIGN KEY(persona_id)
                        REFERENCES personas(id),

                    UNIQUE(discord_id, persona_id)
                )
                """);

            // -------------------------------------------------
            // SHADOWS
            // -------------------------------------------------

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS shadows(
                    id INTEGER PRIMARY KEY,
                    name TEXT NOT NULL,
                    level INTEGER NOT NULL,
                    base_capture_rate REAL NOT NULL DEFAULT 0.25
                )
                """);

            // -------------------------------------------------
            // DROPS DAS SHADOWS
            // -------------------------------------------------

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS shadow_drops(
                    shadow_id INTEGER NOT NULL,
                    persona_id INTEGER NOT NULL,
                    weight INTEGER NOT NULL DEFAULT 100,

                    PRIMARY KEY(shadow_id, persona_id),

                    FOREIGN KEY(shadow_id)
                        REFERENCES shadows(id),

                    FOREIGN KEY(persona_id)
                        REFERENCES personas(id)
                )
                """);

            System.out.println("Tabelas verificadas.");
        }
    }

    // =========================================================
    // MIGRAÇÃO DO BANCO
    // =========================================================

    private static void migrarBanco(Connection connection)
            throws SQLException {

        boolean possuiExp = false;

        try (Statement statement = connection.createStatement();
             var rs = statement.executeQuery(
                     "PRAGMA table_info(players)"
             )) {

            while (rs.next()) {

                if ("exp".equalsIgnoreCase(rs.getString("name"))) {
                    possuiExp = true;
                    break;
                }
            }
        }

        if (!possuiExp) {

            try (Statement statement =
                         connection.createStatement()) {

                statement.executeUpdate("""
                    ALTER TABLE players
                    ADD COLUMN exp INTEGER NOT NULL DEFAULT 0
                    """);

                System.out.println(
                        "Banco atualizado: coluna exp criada."
                );
            }
        }
    }

    // =========================================================
    // BUSCAR NÍVEL DO JOGADOR
    // =========================================================

    public static int buscarNivel(long discordId)
            throws SQLException {

        String sql = """
            SELECT level
            FROM players
            WHERE discord_id = ?
            """;

        try (Connection c = conectar();
             var ps = c.prepareStatement(sql)) {

            ps.setLong(1, discordId);

            try (var rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("level");
                }
            }
        }

        throw new SQLException("Jogador não encontrado.");
    }

    // =========================================================
    // BUSCAR SHADOW ALEATÓRIA
    // =========================================================

    public static Shadow buscarShadowAleatoria(int playerLevel)
            throws SQLException {

        String sql = """
            SELECT id, name, level, base_capture_rate
            FROM shadows
            WHERE level <= ?
            ORDER BY RANDOM()
            LIMIT 1
            """;

        try (Connection c = conectar();
             var ps = c.prepareStatement(sql)) {

            ps.setInt(1, playerLevel);

            try (var rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                return new Shadow(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("level"),
                        rs.getDouble("base_capture_rate")
                );
            }
        }
    }

    // =========================================================
    // CONCEDER YEN
    // =========================================================

    public static void concederYen(
            long discordId,
            int quantidade
    ) throws SQLException {

        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade inválida."
            );
        }

        String sql = """
            UPDATE players
            SET yen = yen + ?
            WHERE discord_id = ?
            """;

        try (Connection c = conectar();
             var ps = c.prepareStatement(sql)) {

            ps.setInt(1, quantidade);
            ps.setLong(2, discordId);

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                        "Jogador não encontrado."
                );
            }
        }
    }

    // =========================================================
    // CONCEDER EXPERIÊNCIA
    // =========================================================

    public static int concederExp(
            long discordId,
            int quantidade
    ) throws SQLException {

        if (quantidade <= 0) {

            throw new IllegalArgumentException(
                    "Experiência inválida."
            );
        }

        try (Connection c = conectar()) {

            c.setAutoCommit(false);

            try {

                int nivel;
                int exp;

                try (var ps = c.prepareStatement("""
                    SELECT level, exp
                    FROM players
                    WHERE discord_id = ?
                    """)) {

                    ps.setLong(1, discordId);

                    try (var rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Jogador não encontrado."
                            );
                        }

                        nivel = rs.getInt("level");
                        exp = rs.getInt("exp");
                    }
                }

                // Cada nível exige 100 XP.

                long expTotal = (long) exp + quantidade;

                nivel = Math.toIntExact(
                        nivel + expTotal / 100
                );

                exp = (int) (expTotal % 100);

                try (var ps = c.prepareStatement("""
                    UPDATE players
                    SET level = ?, exp = ?
                    WHERE discord_id = ?
                    """)) {

                    ps.setInt(1, nivel);
                    ps.setInt(2, exp);
                    ps.setLong(3, discordId);

                    if (ps.executeUpdate() == 0) {

                        throw new SQLException(
                                "Jogador não encontrado."
                        );
                    }
                }

                c.commit();

                return nivel;

            } catch (SQLException | RuntimeException e) {

                c.rollback();
                throw e;
            }
        }
    }
}