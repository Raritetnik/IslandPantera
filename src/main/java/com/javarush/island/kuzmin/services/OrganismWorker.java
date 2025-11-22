package com.javarush.island.kuzmin.services;

import com.javarush.island.kuzmin.entity.map.Cell;
import com.javarush.island.kuzmin.entity.map.GameMap;
import com.javarush.island.kuzmin.entity.organism.Organism;
import com.javarush.island.kuzmin.entity.organism.animals.Animal;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Here, game proceed with Organism inside the cell & execute
 * actions like: move if necessary or decided
 * actions like: eat if this organism is starving
 * actions like: die if starving bar is 0 OR if been eaten by predator
 * actions like: spawn if starving bar is full AND same specie of Animal is in the same case
 */
public class OrganismWorker implements Runnable {

    private final Organism prototype;
    private final Cell cell;
    private final GameMap gameMap;

    public OrganismWorker(Organism prototype, Cell cell, GameMap gameMap) {
        this.prototype = prototype;
        this.cell = cell;
        this.gameMap = gameMap;
    }


    @Override
    public void run() {
        if (prototype == null) return;
        if (!prototype.isAlive()) return;
        if (!cell.contains(prototype)) return;  // eaten or moved away

        if (prototype instanceof Animal animal) {
            if (animal.isHungry()) {
                boolean ate = animal.eat(cell, gameMap);
                // may be eaten
                if (!animal.isAlive() || !cell.contains(animal)) {
                    return;
                }
            }
            // Reproduction attempt
            if (animal.isAlive()) {
                animal.reproduce(cell, gameMap);
            }

            // Case he is hungry and couldn't eat anything
            if (animal.isStarving()) {
                animal.die(cell);
                gameMap.logAction("Animal " + animal + " died of starvation at cell (" + cell.getPosition_x() + ", " + cell.getPosition_y() + ")");
                return;
            }
            animal.move(cell, gameMap);
        }
    }
}
