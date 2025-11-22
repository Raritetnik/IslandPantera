package com.javarush.island.kuzmin.view;


import com.javarush.island.kuzmin.entity.map.Cell;
import com.javarush.island.kuzmin.entity.map.GameMap;
import com.javarush.island.kuzmin.entity.organism.Organism;

import java.util.*;
import java.util.stream.Collectors;


@SuppressWarnings("FieldCanBeLocal")
public class MapConsoleView {
    private final GameMap gameMap;
    private final int rows, cols, cellRows;
    private final int W = 4; // emoji slot width
    private final String topBorder, midBorder, botBorder;
    private final char V = '┃';
    private boolean withLogs;

    public MapConsoleView(GameMap gameMap) {
        this.gameMap = gameMap;
        this.rows = gameMap.getRows();
        this.cols = gameMap.getCols();
        this.cellRows = gameMap.getCellRows();
        this.withLogs = gameMap.isWithLogs();

        int cellBody = W * 3 + 3; // 3 emoji + 2 spaces between them

        String line = "━".repeat(cellBody);
        topBorder = "┏" + (line + "┳").repeat(cols - 1) + line + "┓";
        midBorder = "┣" + (line + "╋").repeat(cols - 1) + line + "┫";
        botBorder = "┗" + (line + "┻").repeat(cols - 1) + line + "┛";
    }

    public void print() {
        System.out.println(topBorder);

        for (int r = 0; r < rows; r++) {

            for (int i = 0; i < cellRows; i++) { // 3 internal rows per cell
                StringBuilder sb = new StringBuilder(cols * 30);
                sb.append(V);

                for (int c = 0; c < cols; c++) {
                    Cell cell = gameMap.getCell(r, c);
                    var animals = cell.getAllOrganisms();

                    if (animals == null || animals.isEmpty()) {
                        sb.append("\t\t\t\t").append(V);
                        continue;
                    }
                    List<String> icons = animals.stream()
                            .map(Organism::toString)
                            .collect(Collectors.toList());
                    if(icons.size() < i * 6){
                        sb.append("\t\t\t\t").append(V);
                        continue;
                    }
                    int startIndex = i * 6;
                    int endIndex = Math.min(startIndex + 6, icons.size());
                    List<String> lineAnimals = icons.subList(startIndex, endIndex);
                    sb.append(String.join("", lineAnimals));
                    switch (lineAnimals.size()) {
                        case 5, 6 -> sb.append("\t");
                        case 4, 3  -> sb.append("\t\t");
                        case 2 -> sb.append("\t\t\t");
                        default -> sb.append("\t\t\t\t");
                    }
                    sb.append(V);
                }

                System.out.println(sb);
            }

            if (r < rows - 1) System.out.println(midBorder);
        }

        System.out.println(botBorder);
        System.out.println("Statistics:");
        Map<Class<? extends Organism>, Integer> stats = new HashMap<>();

        for (Organism organism : gameMap.getAllOrganisms()) {
            Class<? extends Organism> clazz = organism.getClass();
            stats.put(clazz, stats.getOrDefault(clazz, 0) + 1);
        }
        for (var entry : stats.entrySet()) {
            System.out.print(entry.getKey().getSimpleName() + ": " + entry.getValue() + "\t");
        }
        if(withLogs){
            System.out.println("\nActions log:");
            for(String log : gameMap.getActionsLog()){
                System.out.println(log);
            }
        }
        System.out.println("\n");
    }


}
