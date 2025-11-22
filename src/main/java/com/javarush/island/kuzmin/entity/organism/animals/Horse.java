package com.javarush.island.kuzmin.entity.organism.animals;

import com.javarush.island.kuzmin.annotation.OrganismAnnotation;

@OrganismAnnotation(name = "Лошадка", icon = "\uD83D\uDC0E", maxWeight = 400, maxCountInCell = 20,
        flockSize = 10, maxSpeed = 4, maxFood = 60, isPredator = false, reproductionChance = 25)
public class Horse extends Animal {

    public Horse(String name, String icon, double weight, boolean isPredator) {
        super(name, icon, weight, isPredator);
    }

    @Override
    public boolean spawn() {
        return false;
    }
}
