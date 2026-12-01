package me.lobotomiaah.PersonaBot.model;

public class Shadow {

    private int id;
    private String name;
    private int level;
    private double baseCaptureRate;

    public Shadow(
            int id,
            String name,
            int level,
            double baseCaptureRate
    ) {
        this.id = id;
        this.name = name;
        this.level = level;
        this.baseCaptureRate = baseCaptureRate;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public double getBaseCaptureRate() {
        return baseCaptureRate;
    }
}