package com.javarush.island.kuzmin.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.javarush.island.kuzmin.entity.organism.Organism;
import com.javarush.island.kuzmin.entity.organism.animals.Deer;
import com.javarush.island.kuzmin.entity.organism.animals.Horse;
import com.javarush.island.kuzmin.entity.organism.animals.Mouse;
import com.javarush.island.kuzmin.entity.organism.animals.Rabbit;
import com.javarush.island.kuzmin.entity.organism.animals.Bear;
import com.javarush.island.kuzmin.entity.organism.animals.Wolf;
import com.javarush.island.kuzmin.entity.organism.plants.Grass;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;

import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Getter
@Setter(AccessLevel.PROTECTED)
public class Setting {

    public static final String SETTING_YAML = "kuzmin/setting.yaml";
    public static final Class<?>[] TYPES = {
            Wolf.class, Bear.class,
            Horse.class, Mouse.class, Deer.class, Rabbit.class,
            Grass.class,
    };

    private static Setting SETTING;

    private int period;
    private int cellSize;
    private int rows;
    private int cols;
    private int cellRows;
    private boolean withLogs;

    private Setting() {
    }

    public static Setting getInstance(){
        if(SETTING == null){
            SETTING = new Setting();
            updateFromYaml();
        }
        return SETTING;
    }

    @SneakyThrows
    private static void updateFromYaml() {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        ObjectReader readerForUpdating = mapper.readerForUpdating(SETTING);
        URL resource = Setting.class.getClassLoader().getResource(SETTING_YAML);
        if (Objects.nonNull(resource)) {
            readerForUpdating.readValue(resource.openStream());
        }
    }

}
