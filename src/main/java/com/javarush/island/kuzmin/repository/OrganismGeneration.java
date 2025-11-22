package com.javarush.island.kuzmin.repository;

import com.javarush.island.kuzmin.annotation.OrganismAnnotation;
import com.javarush.island.kuzmin.config.Setting;
import com.javarush.island.kuzmin.entity.map.Cell;
import com.javarush.island.kuzmin.entity.map.GameMap;
import com.javarush.island.kuzmin.entity.organism.animals.Animal;
import com.javarush.island.kuzmin.entity.organism.plants.Grass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class OrganismGeneration {
    private GameMap gameMap;
    private int maxAnimalsPerCell = 10;
    private int maxGrassPerCell = 5;

    public OrganismGeneration(GameMap gameMap){
        this.gameMap = gameMap;
        populateGameMapCells();
    }

    public OrganismGeneration(GameMap gameMap, int maxAnimalsPerCell){
        this.gameMap = gameMap;
        this.maxAnimalsPerCell = maxAnimalsPerCell;
        populateGameMapCells();
    }

    public OrganismGeneration(GameMap gameMap, int maxAnimalsPerCell, int maxCellArea){
        this.gameMap = gameMap;
        this.maxAnimalsPerCell = maxAnimalsPerCell;
        populateGameMapCells();
    }

    private void populateGameMapCells(){
        Cell[][] cells = gameMap.getCells();
        for (int i = 0; i < cells.length; i++) {
            for (int j = 0; j < cells[0].length; j++) {
                cells[i][j] = this.generateCellOrganisms(i, j);
            }
        }
    }

    private Cell generateCellOrganisms(int position_x, int position_y){
        Cell cell = new Cell(position_x, position_y);
        int count = ThreadLocalRandom.current().nextInt(this.maxAnimalsPerCell);
        for (int i = 0; i < count; i++) {
            var animal = this.getRandomAnimal();
            cell.appendOrganismToCell(animal);
        }
        List<Grass> grasses = getCellGrass();
        grasses.forEach(cell::appendOrganismToCell);
        return cell;
    }

    private Animal getRandomAnimal() {
        List<Class<? extends Animal>> animalTypes = new ArrayList<>();

        for (Class<?> type : Setting.TYPES) {
            if (Animal.class.isAssignableFrom(type)) {
                animalTypes.add((Class<? extends Animal>) type);
            }
        }
        Collections.shuffle(animalTypes);
        Class<? extends Animal> animalType = animalTypes.getFirst();
        try {
            OrganismAnnotation info = animalType.getAnnotation(OrganismAnnotation.class);
            return animalType.getDeclaredConstructor(String.class, String.class, double.class, boolean.class).newInstance(info.name(), info.icon(), info.maxFood(), info.isPredator());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create an instance of " + animalType.getName(), e);
        }
    }

    private List<Grass> getCellGrass() {
        int count = ThreadLocalRandom.current().nextInt(this.maxGrassPerCell);
        List<Grass> grasses = new ArrayList<>();
        OrganismAnnotation info = Grass.class.getAnnotation(OrganismAnnotation.class);
        for (int i = 0; i < count; i++) {
            grasses.add(new Grass(info.name(), info.icon(), info.maxWeight()));
        }
        return grasses;
    }
}
