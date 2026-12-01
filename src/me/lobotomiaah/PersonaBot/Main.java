package me.lobotomiaah.PersonaBot;
import me.lobotomiaah.PersonaBot.bot.PersonaBot;
import me.lobotomiaah.PersonaBot.database.Database;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Database.inicializadorBanco();
        PersonaBot bot = new PersonaBot();
        bot.LigarBot();
    }
}