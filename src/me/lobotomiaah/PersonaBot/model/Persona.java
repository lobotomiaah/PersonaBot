package me.lobotomiaah.PersonaBot.model;

public class Persona {
    private final int id;
    private final String name;
    private final String arcana;
    private final int baselevel;
    private final int exp;

    public Persona(int id, String name, String arcana, int baselevel, int exp){
        this.id = id;
        this.name = name;
        this.arcana = arcana;
        this.baselevel = baselevel;
        this.exp = exp;
    }

    public int getId(){return id; }
    public String getName(){return name;}
    public String getArcana(){return arcana;}
    public int getBaselevel(){return baselevel;}
    public int exp(){return exp;}
}
