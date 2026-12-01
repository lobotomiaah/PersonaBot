
package me.lobotomiaah.PersonaBot.Services;

import me.lobotomiaah.PersonaBot.database.Database;
import me.lobotomiaah.PersonaBot.model.Drop;
import me.lobotomiaah.PersonaBot.model.Shadow;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.components.buttons.Button;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class BattleService {

    private final DropService dropService = new DropService();
    private final PersonaService personaService = new PersonaService();

    private final Map<Long, Batalha> batalhas = new ConcurrentHashMap<>();

    private static class Batalha {
        final long jogadorId;
        final int nivelJogador;
        final Shadow shadow;

        final int hpMaxJogador;
        final int hpMaxShadow;

        int hpJogador;
        int hpShadow;

        boolean defendendo = false;
        boolean habilidadeUsada = false;
        String messageId;

        Batalha(long jogadorId, int nivelJogador, Shadow shadow) {
            this.jogadorId = jogadorId;
            this.nivelJogador = nivelJogador;
            this.shadow = shadow;

            this.hpMaxJogador = 40 + nivelJogador * 10;
            this.hpJogador = hpMaxJogador;

            this.hpMaxShadow = 20 + shadow.getLevel() * 8;
            this.hpShadow = hpMaxShadow;
        }
    }

    // =====================================================
    // INICIAR ENCONTRO
    // =====================================================

    public void iniciar(SlashCommandInteractionEvent event) {
        long jogadorId = event.getUser().getIdLong();

        if (batalhas.containsKey(jogadorId)) {
            event.reply("Você já está em uma batalha!")
                    .setEphemeral(true).queue();
            return;
        }

        try {
            int nivel = Database.buscarNivel(jogadorId);
            Shadow shadow = Database.buscarShadowAleatoria(nivel);

            if (shadow == null) {
                event.reply(
                        "Nenhuma Shadow adequada foi encontrada. "
                                + "Verifique se existem Shadows cadastradas."
                ).setEphemeral(true).queue();
                return;
            }

            Batalha batalha = new Batalha(jogadorId, nivel, shadow);

            // Evita duas batalhas simultâneas para o mesmo jogador.
            if (batalhas.putIfAbsent(jogadorId, batalha) != null) {
                event.reply("Você já está em uma batalha!")
                        .setEphemeral(true).queue();
                return;
            }

            event.reply(montarEstado(batalha))
                    .addComponents(ActionRow.of(botoes(jogadorId, true, true)))
                    .queue(hook -> hook.retrieveOriginal().queue(
                            message -> batalha.messageId = message.getId(),
                            error -> batalhas.remove(jogadorId, batalha)
                    ));

        } catch (SQLException e) {
            event.reply("Erro ao iniciar a batalha. Verifique o banco.")
                    .setEphemeral(true).queue();
            e.printStackTrace();
        }
    }

    // =====================================================
    // AÇÕES DOS BOTÕES
    // =====================================================

    public void processarBotao(ButtonInteractionEvent event) {
        String[] partes = event.getComponentId().split(":");

        if (partes.length != 3 || !partes[0].equals("battle")) {
            return;
        }

        long jogadorId;
        try {
            jogadorId = Long.parseLong(partes[1]);
        } catch (NumberFormatException e) {
            event.reply("Botão inválido.")
                    .setEphemeral(true).queue();
            return;
        }

        if (event.getUser().getIdLong() != jogadorId) {
            event.reply("Essa batalha não pertence a você.")
                    .setEphemeral(true).queue();
            return;
        }

        Batalha batalha = batalhas.get(jogadorId);

        if (batalha == null
                || batalha.messageId == null
                || !batalha.messageId.equals(event.getMessageId())) {
            event.reply("Essa batalha já terminou ou expirou.")
                    .setEphemeral(true).queue();
            return;
        }

        synchronized (batalha) {
            if (batalhas.get(jogadorId) != batalha) {
                event.reply("Essa batalha já terminou.")
                        .setEphemeral(true).queue();
                return;
            }

            String acao = partes[2];
            String resultado;

            try {
                resultado = executarTurno(batalha, acao);

                boolean ativa = batalhas.get(jogadorId) == batalha;

                event.editMessage(resultado)
                        .setComponents(ativa
                                ? List.of(
                                        ActionRow.of(botoes(
                                                jogadorId,
                                                true,
                                                !batalha.habilidadeUsada
                                        ))
                        )
                                : List.of())
                        .queue();

            } catch (SQLException e) {
                event.reply(
                        "Não foi possível salvar a recompensa. "
                                + "Tente novamente."
                ).setEphemeral(true).queue();
                e.printStackTrace();
            }
        }
    }

    private String executarTurno(Batalha b, String acao)
            throws SQLException {

        StringBuilder log = new StringBuilder();

        int danoJogador = 5 + b.nivelJogador * 2;

        switch (acao) {
            case "attack" -> {
                b.hpShadow -= danoJogador;
                log.append("⚔️ Você causou ")
                        .append(danoJogador)
                        .append(" de dano!");
            }

            case "defend" -> {
                b.defendendo = true;
                log.append("🛡️ Você assumiu uma posição defensiva.");
            }

            case "skill" -> {
                if (b.habilidadeUsada) {
                    return montarEstado(b)
                            + "\nVocê já usou sua habilidade nesta batalha.";
                }

                int dano = 12 + b.nivelJogador * 3;
                b.hpShadow -= dano;
                b.habilidadeUsada = true;

                log.append("✨ Habilidade especial! Dano: ")
                        .append(dano)
                        .append(".");
            }

            default -> {
                return montarEstado(b) + "\nAção desconhecida.";
            }
        }

        if (b.hpShadow <= 0) {
            b.hpShadow = 0;
            batalhas.remove(b.jogadorId, b);

            return log + "\n\n" + montarEstado(b)
                    + "\n\n" + sortearRecompensa(b);
        }

        // Turno da Shadow.
        int danoShadow = 4 + b.shadow.getLevel() * 2;

        if (b.defendendo) {
            danoShadow = (danoShadow + 1) / 2;
            b.defendendo = false;
        }

        b.hpJogador -= danoShadow;

        log.append("\n👤 ")
                .append(b.shadow.getName())
                .append(" causou ")
                .append(danoShadow)
                .append(" de dano!");

        if (b.hpJogador <= 0) {
            b.hpJogador = 0;
            batalhas.remove(b.jogadorId, b);

            return log + "\n\n" + montarEstado(b)
                    + "\n\n💀 Você foi derrotado! Nenhuma recompensa.";
        }

        return log + "\n\n" + montarEstado(b);
    }

    // =====================================================
    // RECOMPENSAS
    // =====================================================

    private String sortearRecompensa(Batalha b) throws SQLException {
        int categoria = ThreadLocalRandom.current().nextInt(3);

        return switch (categoria) {
            case 0 -> {
                List<Drop> drops = dropService.rolarDrops(
                        b.shadow.getId(),
                        b.nivelJogador,
                        1
                );

                if (drops.isEmpty()) {
                    yield "🎭 A Shadow foi derrotada, mas não foi possível recrutar uma Persona.";
                }

                Drop drop = drops.get(0);

                boolean nova = personaService.adicionarPersona(
                        b.jogadorId,
                        drop.personaId()
                );

                yield nova
                        ? "🎭 Nova Persona recrutada: **" + drop.nome() + "**!"
                        : "🎭 A recompensa era **" + drop.nome()
                          + "**, mas você já possui essa Persona.";
            }

            case 1 -> {
                int yen = ThreadLocalRandom.current().nextInt(50, 151);
                Database.concederYen(b.jogadorId, yen);
                yield "💴 Você recebeu **" + yen + "¥**!";
            }

            default -> {
                int xp = ThreadLocalRandom.current().nextInt(20, 41);
                int nivelAnterior = Database.buscarNivel(b.jogadorId);
                int novoNivel = Database.concederExp(b.jogadorId, xp);

                String mensagem = "✨ Você recebeu **" + xp + " XP**!";

                if (novoNivel > nivelAnterior) {
                    mensagem += "\n🎉 Você subiu para o nível **"
                            + novoNivel + "**!";
                }

                yield mensagem;
            }
        };
    }

    // =====================================================
    // INTERFACE
    // =====================================================

    private String montarEstado(Batalha b) {
        return """
                ⚔️ **BATALHA CONTRA UMA SHADOW**

                👹 **%s** — Nível %d
                HP: %d/%d

                👤 **Você** — Nível %d
                HP: %d/%d
                """.formatted(
                b.shadow.getName(),
                b.shadow.getLevel(),
                b.hpShadow,
                b.hpMaxShadow,
                b.nivelJogador,
                b.hpJogador,
                b.hpMaxJogador
        );
    }

    private List<Button> botoes(
            long jogadorId,
            boolean ataque,
            boolean habilidade
    ) {
        return List.of(
                Button.danger(
                        "battle:" + jogadorId + ":attack",
                        "Atacar"
                ),
                Button.primary(
                        "battle:" + jogadorId + ":defend",
                        "Defender"
                ),
                Button.success(
                        "battle:" + jogadorId + ":skill",
                        "Habilidade"
                ).withDisabled(!habilidade)
        );
    }
}