/**
 * Utility class for reading passwords from the console.
 * Uses masked input when supported by the environment.
 */


package bg.tu_varna.library.util;

import java.io.Console;
import java.util.Scanner;

public class ConsolePasswordReader {

    public static String readPassword() {
        Console console = System.console();
        if (console != null) {
            char[] pwd = console.readPassword();
            return new String(pwd);
        }
        Scanner sc = new Scanner(System.in);
        return sc.nextLine();
    }
}
