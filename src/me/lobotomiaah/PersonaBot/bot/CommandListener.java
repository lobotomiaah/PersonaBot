package me.lobotomiaah.PersonaBot.bot;

import me.lobotomiaah.PersonaBot.Services.BattleService;
import me.lobotomiaah.PersonaBot.database.Database;

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import org.jetbrains.annotations.NotNull;

public class CommandListener extends ListenerAdapter {

    private final BattleService battleService =
            new BattleService();

    @Override
    public void onSlashCommandInteraction(
            @NotNull SlashCommandInteractionEvent event) {

        switch (event.getName()) {

            case "iniciar" -> {

                long playerId = event.getUser().getIdLong();

                boolean novoRegistro =
                        Database.registrarJogador(playerId);

                if (novoRegistro) {

                    event.reply(
                            "Bem-vindo ao Velvet Room, meu caro convidado.\n"
                                    + "Recompensa concedida: 500¥"
                    ).setEphemeral(true).queue();

                } else {

                    event.reply(
                            "Você já possui uma ficha cadastrada!"
                    ).setEphemeral(true).queue();
                }
            }

            case "batalhar" -> battleService.iniciar(event);

            default -> event.reply(
                    "Comando desconhecido."
            ).setEphemeral(true).queue();
        }
    }

    @Override
    public void onButtonInteraction(
            @NotNull ButtonInteractionEvent event) {

        if (event.getComponentId().startsWith("battle:")) {
            battleService.processarBotao(event);
        }
    }
}