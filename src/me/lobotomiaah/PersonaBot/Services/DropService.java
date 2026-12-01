package me.lobotomiaah.PersonaBot.Services;

import me.lobotomiaah.PersonaBot.database.Database;
import me.lobotomiaah.PersonaBot.model.Drop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DropService {

    public List<Drop> rolarDrops(
            int shadowId,
            int playerLevel,
            int quantidade
    ) throws SQLException {

        double taxa;

        // =====================================================
        // PEGAR TAXA DA SHADOW
        // =====================================================

        String taxaSql = """
            SELECT base_capture_rate
            FROM shadows
            WHERE id = ?
        """;

        try (Connection c = Database.conectar();
             PreparedStatement ps = c.prepareStatement(taxaSql)) {

            ps.setInt(1, shadowId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return List.of();
                }

                taxa = rs.getDouble("base_capture_rate");
            }
        }

        // =====================================================
        // ROLL DA CAPTURA
        // =====================================================

        if (ThreadLocalRandom.current().nextDouble() > taxa) {
            return List.of();
        }

        // =====================================================
        // MONTAR POOL
        // =====================================================

        List<Drop> pool = new ArrayList<>();

        String sql = """
            SELECT
                p.id,
                p.name,
                d.weight

            FROM shadow_drops d

            JOIN personas p
                ON p.id = d.persona_id

            WHERE d.shadow_id = ?
              AND p.base_level <= ?
        """;

        try (Connection c = Database.conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, shadowId);
            ps.setInt(2, playerLevel);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    pool.add(
                            new Drop(
                                    rs.getInt("id"),
                                    rs.getString("name"),
                                    rs.getInt("weight")
                            )
                    );
                }
            }
        }

        // =====================================================
        // SORTEAR
        // =====================================================

        List<Drop> escolhidos = new ArrayList<>();

        for (
                int i = 0;
                i < quantidade && !pool.isEmpty();
                i++
        ) {

            Drop escolhido = sortearPonderado(pool);

            escolhidos.add(escolhido);

            // Evita repetir a mesma Persona na oferta
            pool.remove(escolhido);
        }

        return escolhidos;
    }

    // =========================================================
    // SORTEIO PONDERADO
    // =========================================================

    private Drop sortearPonderado(List<Drop> pool) {

        int total = pool.stream()
                .mapToInt(Drop::weight)
                .sum();

        if (total <= 0) {
            return pool.get(0);
        }

        int r = ThreadLocalRandom
                .current()
                .nextInt(total);

        for (Drop drop : pool) {

            r -= drop.weight();

            if (r < 0) {
                return drop;
            }
        }

        return pool.get(pool.size() - 1);
    }
}