package me.lobotomiaah.PersonaBot.bot;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.requests.GatewayIntent;

public class PersonaBot {

    private static final String token =
            System.getenv("discord_token");

    public static JDA jda;

    public static void LigarBot() throws InterruptedException {

        if (token == null || token.isBlank()) {
            throw new IllegalStateException(
                    "Token do Discord não configurado."
            );
        }

        jda = JDABuilder.createDefault(
                        token,
                        GatewayIntent.GUILD_MESSAGES,
                        GatewayIntent.MESSAGE_CONTENT,
                        GatewayIntent.GUILD_MEMBERS
                )
                .addEventListeners(new CommandListener())
                .build();

        jda.awaitReady();
        IniciarJornada();

        System.out.println("PersonaBot iniciado!");
    }

    private static void IniciarJornada() {

        jda.updateCommands().addCommands(
                Commands.slash(
                        "iniciar",
                        "Inicia sua jornada na Velvet Room"
                ),
                Commands.slash(
                        "batalhar",
                        "Encontre uma Shadow e inicie uma partida"
                )
        ).queue();
    }
}