package com.javarush.island.kuzmin.entity.map;

import com.javarush.island.kuzmin.annotation.OrganismAnnotation;
import com.javarush.island.kuzmin.entity.organism.Organism;
import com.javarush.island.kuzmin.entity.organism.animals.Animal;
import com.javarush.island.kuzmin.entity.organism.plants.Grass;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.ReentrantLock;

public class Cell implements Comparable<Cell>{


    @Getter
    private int position_x;
    @Getter
    private int position_y;

    @Getter
    private List<Organism> organisms;

    public Cell(int position_x, int position_y){
        this.position_x = position_x;
        this.position_y = position_y;
        this.organisms = new ArrayList<>();
    }

    /** Snapshot for safe iteration on tick */
    public List<Organism> getAllOrganisms() {
        lock.lock();
        try {
            return new ArrayList<>(organisms);
        } finally {
            lock.unlock();
        }
    }

    /** Add organism safely */
    public void appendOrganismToCell(Organism organism) {
        lock.lock();
        try {
            organisms.add(organism);
        } finally {
            lock.unlock();
        }
    }

    /** Remove organism safely */
    public void removeOrganismFromCell(Organism organism) {
        lock.lock();
        try {
            organisms.remove(organism);
        } finally {
            lock.unlock();
        }
    }

    public Cell getNextCell(GameMap gameMap){
        int rows = gameMap.getRows();
        int cols = gameMap.getCols();
        int newX = this.position_x;
        int newY = this.position_y;

        int direction = (int)(Math.random() * 4);
        switch (direction) {
            case 0 -> newX = (this.position_x + 1) % rows; // down
            case 1 -> newX = (this.position_x - 1 + rows) % rows; // up
            case 2 -> newY = (this.position_y + 1) % cols; // right
            case 3 -> newY = (this.position_y - 1 + cols) % cols; // left
        }
        return gameMap.getCell(newX, newY);
    }

    public void generateSomeGrassIfNeeded() {

        lock.lock();
        try {
            List<Organism> snapshot = new ArrayList<>(organisms);
            OrganismAnnotation grassInfo = Grass.class.getAnnotation(OrganismAnnotation.class);

            long grassCount = snapshot.stream()
                    .filter(o -> o instanceof Grass)
                    .count();
            double grassFlock = grassCount * grassInfo.flockSize();
            if (grassFlock < grassInfo.maxCountInCell()) {
                if (ThreadLocalRandom.current().nextInt(10) >= 6) {
                    organisms.add(new Grass(grassInfo.name(), grassInfo.icon(), grassInfo.maxWeight()));
                }
            }
        } finally {
            lock.unlock();
        }
    }


    private final ReentrantLock lock = new ReentrantLock();
    public void lock()  { lock.lock(); }
    public void unlock(){ lock.unlock(); }

    @Override
    public int compareTo(Cell other) {
        int r = Integer.compare(this.position_x, other.position_x);
        if (r != 0) return r;
        return Integer.compare(this.position_y, other.position_y);
    }

    public boolean contains(Organism o) {
        lock.lock();
        try {
            return organisms.contains(o);
        } finally {
            lock.unlock();
        }
    }
}

