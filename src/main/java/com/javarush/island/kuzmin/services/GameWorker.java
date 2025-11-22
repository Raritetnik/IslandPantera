package com.javarush.island.kuzmin.services;

import com.javarush.island.kuzmin.annotation.OrganismAnnotation;
import com.javarush.island.kuzmin.config.Setting;
import com.javarush.island.kuzmin.entity.map.Cell;
import com.javarush.island.kuzmin.entity.map.GameMap;
import com.javarush.island.kuzmin.entity.organism.plants.Grass;
import com.javarush.island.kuzmin.repository.OrganismGeneration;
import com.javarush.island.kuzmin.view.MapConsoleView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * GameWorker:
 * - Runs game ticks at a fixed rate
 * - Inside every tick executes all CELLS in parallel
 * - Inside each cell executes OrganismWorker tasks in parallel
 * - view.print() is executed ONLY after all cells are finished
 */
public class GameWorker extends Thread {

    // THREAD POOLS
    private final ScheduledExecutorService tickExecutor =
            Executors.newSingleThreadScheduledExecutor();

    private final ExecutorService cellExecutor =
            Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());

    private final ExecutorService organismExecutor =
            Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors() * 2);

    // GAME DATA
    private final MapConsoleView view;
    private final GameMap gameMap;
    private final List<OrganismWorker> organismWorkers;

    // INITIALIZATION
    public GameWorker() {
        Setting cfg = Setting.getInstance();
        this.gameMap = new GameMap(cfg.getRows(), cfg.getCols(),
                cfg.getCellRows(), cfg.isWithLogs());
        new OrganismGeneration(gameMap);
        this.view = new MapConsoleView(gameMap);
        this.organismWorkers = new ArrayList<>();
    }

    public void START_THE_GAME(){
        this.start();
    }

    // START GAME
    @Override
    public void run() {
        // Start ticking loop
        tickExecutor.scheduleAtFixedRate(this::executeGameTick, 0, 2000, TimeUnit.MILLISECONDS);
    }

    /**
     * One game tick:
     * - Run each cell in parallel
     * - Wait until ALL cells are finished
     * - Print the map
     */
    private void executeGameTick() {
        List<Cell> cells = gameMap.getAll();
        CountDownLatch latch = new CountDownLatch(cells.size());

        for (Cell cell : cells) {
            cellExecutor.execute(() -> {
                try {
                    executeCell(cell);
                } finally {
                    latch.countDown();
                }
            });
        }
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        view.print();
        gameMap.clearLog();
    }

    /**
     * Execute all organisms inside one cell
     */
    private void executeCell(Cell cell) {
        var organisms = cell.getAllOrganisms();
        if (organisms == null || organisms.isEmpty()) return;

        for (var organism : organisms) {
            new OrganismWorker(organism, cell, gameMap).run();
        }
        cell.generateSomeGrassIfNeeded();
    }

    /*   // Alternative executeCell using CountDownLatch for organisms
        int count = organisms.size();
        CountDownLatch latch = new CountDownLatch(count);

        for (var organism : organisms) {
            organismExecutor.execute(() -> {
                try {
                    new OrganismWorker(organism, cell, gameMap).run();
                } finally {
                    latch.countDown(); // mark worker finished
                }
            });
        }
        organismExecutor.execute(() -> {
            try {
                latch.await(); // blocks until all organism tasks finished
                cell.generateSomeGrassIfNeeded();
            } catch (InterruptedException ignored) {}
        });
        // */
}
