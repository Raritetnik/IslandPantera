package com.javarush.island.kuzmin.entity.organism;

import com.javarush.island.kuzmin.entity.map.Cell;
import lombok.Getter;
import lombok.Setter;

import java.util.concurrent.atomic.AtomicLong;

public abstract class Organism implements Cloneable {

    private long id = idCounter.incrementAndGet();
    private final String type = this
            .getClass()
            .getSimpleName();
    private final String name;
    private final String icon;
    @Getter
    private final double weight;
    @Getter
    private volatile boolean alive = true;
    private final static AtomicLong idCounter = new AtomicLong(System.currentTimeMillis());

    public Organism(String name, String icon, double weight) {
        this.name = name;
        this.icon = icon;
        this.weight = weight;
    }

    public abstract boolean spawn();
    public boolean die(Cell cell){
        if (!alive) return false;
        alive = false;
        cell.removeOrganismFromCell(this);
        return true;
    }

    @Override
    public String toString() {
        return icon;
    }

    @Override
    protected Organism clone() throws CloneNotSupportedException {
        Organism clone = (Organism) super.clone();
        clone.id = idCounter.incrementAndGet();
        return clone;
    }

}
