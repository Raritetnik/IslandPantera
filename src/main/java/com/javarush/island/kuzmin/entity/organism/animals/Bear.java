package com.javarush.island.kuzmin.entity.organism.animals;

import com.javarush.island.kuzmin.annotation.OrganismAnnotation;

@OrganismAnnotation(name = "Медведь", icon = "\uD83D\uDC3B", maxWeight = 500, maxCountInCell = 5,
        maxSpeed = 2, maxFood = 80, flockSize = 500, isPredator = true, reproductionChance = 10)
public class Bear extends Animal {

    public Bear(String name, String icon, double weight, boolean isPredator) {
        super(name, icon, weight, isPredator);
    }

    @Override
    public boolean spawn() {
        return false;
    }
}
