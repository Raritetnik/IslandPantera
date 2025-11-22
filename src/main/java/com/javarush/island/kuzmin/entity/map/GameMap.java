package com.javarush.island.kuzmin.entity.map;

import com.javarush.island.kuzmin.entity.organism.Organism;
import com.javarush.island.kuzmin.entity.organism.animals.Animal;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GameMap {
    @Getter private final Cell[][] cells;
    @Getter private final boolean withLogs;

    @Getter private final int cellRows;
    @Getter private final List<String> actionsLog;

    public GameMap(int rows, int cols, int cellRows, boolean withLogs) {
        this.cells = new Cell[rows][cols];
        this.cellRows = cellRows;
        this.actionsLog = new ArrayList<>();
        this.withLogs = withLogs;
    }

    public int getRows() {
        return cells.length;
    }

    public int getCols() {
        return cells[0].length;
    }

    public Cell getCell(int row, int col) {
        return cells[row][col];
    }

    public List<Cell> getAll() {
        return Arrays.stream(cells)
                .flatMap(Arrays::stream)
                .toList();
    }

    public List<Organism> getAllOrganisms() {
        return Arrays.stream(cells)
                .flatMap(Arrays::stream)
                .flatMap(cell -> cell.getAllOrganisms().stream())
                .toList();
    }

    public void logAction(String action) {
        actionsLog.add(action);
    }

    public void clearLog() {
        actionsLog.clear();
    }

}
