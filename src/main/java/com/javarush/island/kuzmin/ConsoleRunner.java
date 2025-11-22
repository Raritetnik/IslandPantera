package com.javarush.island.kuzmin;

import com.javarush.island.kuzmin.services.GameWorker;

public class ConsoleRunner {
    public static void main(String[] args) {
        GameWorker gameWorker = new GameWorker();
        gameWorker.START_THE_GAME();
    }
}
