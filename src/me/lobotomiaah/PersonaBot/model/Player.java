package me.lobotomiaah.PersonaBot.model;
public class Player {
    private final long discordID;
    private final int yen;
    private final int level;
    private final int exp;
    private final String PersonaAtivaNome;

    public Player(long discordID, int yen, int level, int exp , String PersonaAtivaNome){
        this.discordID = discordID;
        this.yen = yen;
        this.level = level;
        this.exp = exp;
        this.PersonaAtivaNome = PersonaAtivaNome;
    }

    public long getDiscordID() {return discordID;}
    public int getYen() {return yen;}
    public int getLevel() {return level;}
    public int getExp() {return exp;}
    public String getPersonaAtivaNome() {return PersonaAtivaNome == null ? "Nenhuma: ": PersonaAtivaNome;}
}
