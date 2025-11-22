package com.javarush.island.kuzmin.entity.organism.animals;

import com.javarush.island.kuzmin.annotation.OrganismAnnotation;
import com.javarush.island.kuzmin.config.DietTable;
import com.javarush.island.kuzmin.entity.map.GameMap;
import com.javarush.island.kuzmin.entity.organism.Organism;
import com.javarush.island.kuzmin.entity.map.Cell;
import com.javarush.island.kuzmin.entity.organism.plants.Grass;
import lombok.Getter;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public abstract class Animal extends Organism {
    protected boolean isPredator;
    protected double hungryBar;
    protected double weight;
    protected OrganismAnnotation info;
    protected int reproduceCooldown = 0;

    public Animal(String name, String icon, double weight, boolean isPredator) {
        super(name, icon, weight);
        this.isPredator = isPredator;
        this.info = this.getClass().getAnnotation(OrganismAnnotation.class);
        this.hungryBar = info.maxFood();
    }

    public boolean isStarving(){
        return this.hungryBar <= 0;
    }

    public void gettingHungrier(){
        this.hungryBar -= info.maxFood() * 0.1;
        if(this.hungryBar < 0){
            this.hungryBar = 0;
        }
    }

    public boolean isHungry(){
        return this.hungryBar < (info.maxFood()/2);
    }

    public boolean eat(Cell cell, GameMap gameMap) {
        if (!isAlive()) return false;

        if (this.isPredator) {
            for (Organism o : cell.getAllOrganisms()) {
                if (o == this) continue;
                if (!(o instanceof Animal prey)) continue;
                if (!prey.isAlive()) continue;
                if (prey.isPredator) continue;

                Class<? extends Animal> predatorClass = this.getClass();
                Class<? extends Animal> preyClass = prey.getClass();

                int chance = DietTable.getChance(predatorClass, preyClass);
                if (chance <= 0) continue;

                int roll = ThreadLocalRandom.current().nextInt(100) + 1;
                if (roll <= chance) {
                    prey.die(cell); // mark dead + remove from cell
                    gameMap.logAction(this + " ate " + prey + " in cell (" +
                            cell.getPosition_x() + ", " + cell.getPosition_y() + ")");
                    this.increaseFood(prey.weight / 20);
                    return true;
                }
            }
            return false;
        } else {
            for (Organism o : cell.getAllOrganisms()) {
                if (o == this) continue;
                if (!(o instanceof Grass prey)) continue;
                if (!prey.isAlive()) continue;

                Class<? extends Animal> predatorClass = this.getClass();
                Class<? extends Organism> preyClass = prey.getClass();

                int chance = DietTable.getChance(predatorClass, preyClass);
                if (chance <= 0) continue;

                int roll = ThreadLocalRandom.current().nextInt(100) + 1;
                if (roll <= chance) {
                    prey.die(cell);
                    gameMap.logAction(this + " ate " + prey + " in cell (" +
                            cell.getPosition_x() + ", " + cell.getPosition_y() + ")");
                    this.increaseFood(prey.getWeight() / 50);
                    return true;
                }
            }
            return false;
        }
    }


    public boolean move(Cell cell, GameMap gameMap) {
        if (!isAlive()) return false;

        int steps = ThreadLocalRandom.current().nextInt(info.maxSpeed());
        if (steps == 0) {
            return false;
        }

        Cell currentCell = cell;

        for (int i = 0; i < steps; i++) {
            if (!isAlive()) return false;

            Cell nextCell = currentCell.getNextCell(gameMap);
            if (nextCell == null) return false;

            // ORDERED LOCKING
            Cell firstLock  = currentCell.compareTo(nextCell) <= 0 ? currentCell : nextCell;
            Cell secondLock = currentCell.compareTo(nextCell) <= 0 ? nextCell : currentCell;

            firstLock.lock();
            secondLock.lock();
            try {
                // was eaten/removed while we were waiting?
                if (!currentCell.contains(this) || !isAlive()) {
                    return false;
                }

                currentCell.removeOrganismFromCell(this);
                nextCell.appendOrganismToCell(this);
                currentCell = nextCell;

                this.gettingHungrier();

            } finally {
                secondLock.unlock();
                firstLock.unlock();
            }
        }

        gameMap.logAction(
                this + " moved to (" + currentCell.getPosition_x() + ", " + currentCell.getPosition_y() + ")"
        );
        return true;
    }

    public boolean reproduce(Cell cell, GameMap gameMap) {
        if (!isAlive()) return false;
        if (reproduceCooldown > 0) return false;

        OrganismAnnotation info = this.getClass().getAnnotation(OrganismAnnotation.class);
        List<Organism> organisms = cell.getAllOrganisms();
        long sameSpeciesCount = organisms.stream()
                .filter(o -> o.getClass() == this.getClass())
                .count();
        if (sameSpeciesCount >= info.maxCountInCell()) {
            return false;
        }
        boolean hasPartner = organisms.stream()
                .filter(o -> o != this)
                .anyMatch(o -> o.getClass() == this.getClass() && ((Animal) o).isAlive());

        if (!hasPartner) return false;
        int chance = ThreadLocalRandom.current().nextInt(100);
        if (chance > info.reproductionChance()) {
            return false;
        }
        Animal child = createChild();
        cell.appendOrganismToCell(child);
        gameMap.logAction(
                this + " reproduced in cell (" + cell.getPosition_x() + ", " + cell.getPosition_y() + ")"
        );
        reproduceCooldown = 5 + ThreadLocalRandom.current().nextInt(10);
        return true;
    }

    public void increaseFood(double foodAmount){
        this.hungryBar += foodAmount;
        if(this.hungryBar > info.maxFood()){
            this.hungryBar = info.maxFood();
        }
    }

    private Animal createChild() {
        try {
            OrganismAnnotation info = this.getClass().getAnnotation(OrganismAnnotation.class);

            return this.getClass()
                    .getDeclaredConstructor(String.class, String.class, double.class, boolean.class)
                    .newInstance(info.name(), info.icon(), info.maxWeight() * 0.1, this.isPredator);

        } catch (Exception e) {
            throw new RuntimeException("Failed to create child for " + this.getClass().getSimpleName(), e);
        }
    }
}
