package com.javarush.island.kuzmin.entity.organism.animals;

import com.javarush.island.kuzmin.annotation.OrganismAnnotation;

@OrganismAnnotation(name = "Волк", icon = "\uD83D\uDC3A", maxWeight = 50, maxCountInCell = 30,
        flockSize = 50, maxSpeed = 3, maxFood = 8, isPredator = true, reproductionChance = 15)
public class Wolf extends Animal {

    public Wolf(String name, String icon, double weight, boolean isPredator) {
        super(name, icon, weight, isPredator);
    }

    @Override
    public boolean spawn() {
        return false;
    }
}
