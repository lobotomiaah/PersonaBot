package me.lobotomiaah.PersonaBot.Services;

import me.lobotomiaah.PersonaBot.database.Database;

import java.sql.*;

public class PersonaService {

    public boolean jaEscolheu(long discordId)
            throws SQLException {

        String sql = """
            SELECT 1
            FROM player_personas
            WHERE discord_id = ?
            LIMIT 1
        """;

        try (Connection c = Database.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, discordId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean escolherInicial(
            long discordId,
            int personaId
    ) throws SQLException {

        try (Connection c = Database.conectar()) {

            c.setAutoCommit(false);

            try {

                try (PreparedStatement ps = c.prepareStatement("""
                    INSERT OR IGNORE INTO players (discord_id)
                    VALUES (?)
                """)) {

                    ps.setLong(1, discordId);
                    ps.executeUpdate();
                }

                if (jaEscolheu(discordId)) {
                    c.rollback();
                    return false;
                }

                try (PreparedStatement ps = c.prepareStatement("""
                    INSERT INTO player_personas
                    (discord_id, persona_id)
                    VALUES (?, ?)
                """)) {

                    ps.setLong(1, discordId);
                    ps.setInt(2, personaId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement("""
                    UPDATE players
                    SET active_persona_id = ?
                    WHERE discord_id = ?
                """)) {

                    ps.setInt(1, personaId);
                    ps.setLong(2, discordId);
                    ps.executeUpdate();
                }

                c.commit();

                return true;

            } catch (SQLException e) {

                c.rollback();
                throw e;
            }
        }
    }

    public boolean adicionarPersona(long discordId, int personaId)
            throws SQLException {

        String sql = """
        INSERT OR IGNORE INTO player_personas
            (discord_id, persona_id)
        SELECT discord_id, ?
        FROM players
        WHERE discord_id = ?
    """;

        try (Connection c = Database.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, personaId);
            ps.setLong(2, discordId);

            return ps.executeUpdate() > 0;
        }
    }
}