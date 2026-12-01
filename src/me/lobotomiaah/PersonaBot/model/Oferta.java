package me.lobotomiaah.PersonaBot.model;

import java.time.Instant;
import java.util.List;

public record Oferta(
        long discordId,
        List<Drop> opcoes,
        Instant expira
) {
}