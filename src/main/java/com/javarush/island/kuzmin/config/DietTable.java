package com.javarush.island.kuzmin.config;

import com.javarush.island.kuzmin.entity.organism.Organism;
import com.javarush.island.kuzmin.entity.organism.animals.*;
import com.javarush.island.kuzmin.entity.organism.plants.Grass;

import java.util.HashMap;
import java.util.Map;

public class DietTable {

    public static final Map<Class<? extends Animal>, Map<Class<? extends Organism>, Integer>> EAT_CHANCE =
            new HashMap<>();

    static {
        // Волк
        put(Wolf.class, Horse.class, 10);
        put(Wolf.class, Deer.class, 15);
        put(Wolf.class, Rabbit.class, 60);
        put(Wolf.class, Mouse.class, 80);

        // Медведь
        put(Bear.class, Horse.class, 40);
        put(Bear.class, Deer.class, 80);
        put(Bear.class, Rabbit.class, 80);
        put(Bear.class, Mouse.class, 90);
        put(Bear.class, Wolf.class, 1);

        // Травоядные животные
        put(Deer.class, Grass.class, 100);
        put(Horse.class, Grass.class, 100);
        put(Mouse.class, Grass.class, 100);
        put(Rabbit.class, Grass.class, 100);
    }

    private static void put(Class<? extends Animal> predator,
                            Class<? extends Organism> prey,
                            int chance) {

        EAT_CHANCE
                .computeIfAbsent(predator, k -> new HashMap<>())
                .put(prey, chance);
    }

    public static int getChance(Class<? extends Animal> predator, Class<? extends Organism> prey) {
        return EAT_CHANCE
                .getOrDefault(predator, Map.of())
                .getOrDefault(prey, 0);
    }
}
