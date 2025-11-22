package com.javarush.island.kuzmin.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface OrganismAnnotation {
    String name();
    String icon();
    double maxWeight();
    double maxCountInCell();
    double flockSize();
    int maxSpeed();
    double maxFood();
    boolean isPredator();
    int reproductionChance();
}

