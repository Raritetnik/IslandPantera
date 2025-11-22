package com.javarush.island.kuzmin.entity.organism.animals;


import com.javarush.island.kuzmin.annotation.OrganismAnnotation;
import com.javarush.island.kuzmin.entity.map.Cell;

@OrganismAnnotation(name = "Олень", icon = "\uD83E\uDD8C", maxWeight = 300, maxCountInCell = 20,
        flockSize = 5, maxSpeed = 4, maxFood = 60, isPredator = false, reproductionChance = 35)
public class Deer extends Animal{
    public Deer(String name, String icon, double weight, boolean isPredator) {
        super(name, icon, weight, isPredator);
    }

    @Override
    public boolean spawn() {
        return false;
    }
}
