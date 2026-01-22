/**
 * Entry point of the Library CLI application.
 * Starts the command loop.
 */


package bg.tu_varna.library;

import bg.tu_varna.library.cli.CommandLoop;

public class Main {
    public static void main(String[] args) {
        new CommandLoop().start();
    }
}
