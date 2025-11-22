package com.javarush.island.kuzmin.entity.organism.animals;

import com.javarush.island.kuzmin.annotation.OrganismAnnotation;

@OrganismAnnotation(name = "Кролик", icon = "\uD83D\uDC07", maxWeight = 2, maxCountInCell = 150,
        flockSize = 50, maxSpeed = 2, maxFood = 0.45, isPredator = false, reproductionChance = 25)
public class Rabbit extends Animal {
    public Rabbit(String name, String icon, double weight, boolean isPredator) {
        super(name, icon, weight, isPredator);
    }

    @Override
    public boolean spawn() {
        return false;
    }


}
