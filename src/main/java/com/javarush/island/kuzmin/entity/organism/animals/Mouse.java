package com.javarush.island.kuzmin.entity.organism.animals;

import com.javarush.island.kuzmin.annotation.OrganismAnnotation;

@OrganismAnnotation(name = "Мышка", icon = "\uD83D\uDC01", maxWeight = 0.05, maxCountInCell = 500,
        flockSize = 50, maxSpeed = 1, maxFood = 0.01, isPredator = false, reproductionChance = 40)
public class Mouse extends Animal {
    public Mouse(String name, String icon, double weight, boolean isPredator) {
        super(name, icon, weight, isPredator);
    }

    @Override
    public boolean spawn() {
        return false;
    }

}
