package com.javarush.island.kuzmin.entity.organism.plants;

import com.javarush.island.kuzmin.annotation.OrganismAnnotation;
import com.javarush.island.kuzmin.entity.map.Cell;
import com.javarush.island.kuzmin.entity.organism.Organism;

@OrganismAnnotation(name = "Трава", icon = "\uD83E\uDEB4", maxWeight = 10, maxCountInCell = 200, flockSize = 20, maxSpeed = 0, maxFood = 0, isPredator = false, reproductionChance = 0)
public class Grass extends Organism {
    public Grass(String name, String icon, double weight) {
        super(name, icon, weight);
    }

    @Override
    public boolean spawn() {
        return false;
    }

}
