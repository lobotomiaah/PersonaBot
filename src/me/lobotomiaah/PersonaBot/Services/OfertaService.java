package me.lobotomiaah.PersonaBot.Services;

import me.lobotomiaah.PersonaBot.model.Drop;
import me.lobotomiaah.PersonaBot.model.Oferta;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class OfertaService {

    private static final Map<String, Oferta> PENDENTES =
            new ConcurrentHashMap<>();

    // =========================================================
    // REGISTRAR OFERTA
    // =========================================================

    public static String registrar(
            long discordId,
            List<Drop> opcoes
    ) {

        String token = UUID
                .randomUUID()
                .toString()
                .substring(0, 8);

        Oferta oferta = new Oferta(
                discordId,
                opcoes,
                Instant.now().plus(2, ChronoUnit.MINUTES)
        );

        PENDENTES.put(token, oferta);

        return token;
    }

    // =========================================================
    // CONSUMIR OFERTA
    // =========================================================

    public static Oferta consumir(
            String token,
            long discordId
    ) {

        Oferta oferta = PENDENTES.get(token);

        if (oferta == null) {
            return null;
        }

        if (oferta.discordId() != discordId) {
            return null;
        }

        if (Instant.now().isAfter(oferta.expira())) {
            PENDENTES.remove(token);
            return null;
        }

        // Remove antes de entregar.
        // Impede dois cliques de resgatarem duas vezes.
        PENDENTES.remove(token);

        return oferta;
    }

    // =========================================================
    // DEVOLVER OFERTA
    // =========================================================

    public static void devolver(
            String token,
            Oferta oferta
    ) {

        if (oferta == null) {
            return;
        }

        PENDENTES.put(token, oferta);
    }
}