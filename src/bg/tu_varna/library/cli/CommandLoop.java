/**
 * Handles all user interaction through a command-line interface.
 * Parses commands, manages application state, and delegates logic
 * to the corresponding services.
 */


package bg.tu_varna.library.cli;

import bg.tu_varna.library.domain.Book;
import bg.tu_varna.library.service.AuthService;
import bg.tu_varna.library.service.LibraryService;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class CommandLoop {

    private final Scanner scanner = new Scanner(System.in);
    private boolean running = true;

    private boolean fileOpened = false;
    private String openedFileName = null;

    private final LibraryService libraryService = new LibraryService();
    private final AuthService authService = new AuthService();

    public void start() {
        System.out.println("Library CLI started. Type 'help' for commands.");
        while (running) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;
            handleCommand(input);
        }
    }

    private void handleCommand(String input) {
        String[] parts = input.split("\\s+");
        String command = parts[0].toLowerCase();

        if (!fileOpened && !command.equals("help") && !command.equals("exit") && !command.equals("open")) {
            System.out.println("No file opened. Please open a file first.");
            return;
        }

        switch (command) {
            case "help" -> printHelp();
            case "exit" -> exit();
            case "open" -> handleOpen(parts);
            case "close" -> handleClose();
            case "save" -> handleSave();
            case "saveas" -> handleSaveAs(parts);
            case "login" -> handleLogin(parts);
            case "logout" -> handleLogout();
            case "users" -> handleUsers(parts);
            case "books" -> handleBooks(parts);
            default -> System.out.println("Unknown command.");
        }
    }

    private void handleOpen(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: open <file>");
            return;
        }
        try {
            libraryService.loadFromFile(parts[1]);
            openedFileName = parts[1];
            fileOpened = true;
            System.out.println("File opened: " + openedFileName);
        } catch (IOException e) {
            System.out.println("Error opening file.");
            running = false;
        }
    }

    private void handleClose() {
        if (!fileOpened) {
            System.out.println("No file is currently open.");
            return;
        }
        fileOpened = false;
        openedFileName = null;
        System.out.println("File closed.");
    }

    private void handleSave() {
        if (!fileOpened) {
            System.out.println("No file opened. Nothing to save.");
            return;
        }
        try {
            libraryService.saveToFile(openedFileName);
            System.out.println("Saved.");
        } catch (IOException e) {
            System.out.println("Save failed.");
        }
    }

    private void handleSaveAs(String[] parts) {
        if (!fileOpened) {
            System.out.println("No file opened. Nothing to save.");
            return;
        }
        if (parts.length < 2) {
            System.out.println("Usage: saveas <file>");
            return;
        }
        try {
            libraryService.saveToFile(parts[1]);
            openedFileName = parts[1];
            System.out.println("Saved as: " + openedFileName);
        } catch (IOException e) {
            System.out.println("Save failed.");
        }
    }

    private void handleLogin(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: login <username>");
            return;
        }
        System.out.print("Password: ");
        String password = bg.tu_varna.library.util.ConsolePasswordReader.readPassword();
        System.out.println();
        System.out.println(authService.login(parts[1], password) ? "Login successful." : "Login failed.");
    }



    private void handleLogout() {
        authService.logout();
        System.out.println("Logged out.");
    }

    private void handleUsers(String[] parts) {
        if (!authService.isAdmin()) {
            System.out.println("Permission denied.");
            return;
        }
        if (parts.length < 2) {
            System.out.println("Usage: users <add|remove>");
            return;
        }
        switch (parts[1]) {
            case "add" -> {
                if (parts.length < 4) {
                    System.out.println("Usage: users add <username> <password>");
                    return;
                }
                System.out.println(authService.addUser(parts[2], parts[3]) ? "User added." : "User exists.");
            }
            case "remove" -> {
                if (parts.length < 3) {
                    System.out.println("Usage: users remove <username>");
                    return;
                }
                System.out.println(authService.removeUser(parts[2]) ? "User removed." : "Cannot remove user.");
            }
            default -> System.out.println("Unknown users command.");
        }
    }

    private void handleBooks(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Usage: books <all|info|find|sort|add|remove>");
            return;
        }
        switch (parts[1]) {
            case "all" -> libraryService.getAllBooks().forEach(System.out::println);
            case "info" -> booksInfo(parts);
            case "find" -> booksFind(parts);
            case "sort" -> booksSort(parts);
            case "add" -> booksAdd(parts);
            case "remove" -> booksRemove(parts);
            default -> System.out.println("Unknown books command.");
        }
    }

    private void booksInfo(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: books info <id>");
            return;
        }
        Book b = libraryService.getBookById(parts[2]);
        if (b == null) System.out.println("Book not found.");
        else {
            System.out.println("Title: " + b.getTitle());
            System.out.println("Author: " + b.getAuthor());
            System.out.println("Genre: " + b.getGenre());
            System.out.println("Year: " + b.getYear());
            System.out.println("Rating: " + b.getRating());
            System.out.println("Keywords: " + b.getKeywords());
            System.out.println("Description: " + b.getDescription());
            System.out.println("ID: " + b.getUniqueNumber());
        }
    }

    private void booksFind(String[] parts) {
        if (parts.length < 4) {
            System.out.println("Usage: books find <title|author|tag> <value>");
            return;
        }
        List<Book> r = switch (parts[2]) {
            case "title" -> libraryService.findByTitle(parts[3]);
            case "author" -> libraryService.findByAuthor(parts[3]);
            case "tag" -> libraryService.findByTag(parts[3]);
            default -> null;
        };
        if (r == null || r.isEmpty()) System.out.println("No books found.");
        else r.forEach(System.out::println);
    }

    private void booksSort(String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: books sort <title|author|year|rating> [asc|desc]");
            return;
        }
        boolean asc = parts.length < 4 || parts[3].equalsIgnoreCase("asc");
        List<Book> r = switch (parts[2]) {
            case "title" -> libraryService.sortByTitle(asc);
            case "author" -> libraryService.sortByAuthor(asc);
            case "year" -> libraryService.sortByYear(asc);
            case "rating" -> libraryService.sortByRating(asc);
            default -> null;
        };
        if (r == null) System.out.println("Unknown sort option.");
        else r.forEach(System.out::println);
    }

    private void booksAdd(String[] parts) {
        if (!authService.isAdmin()) {
            System.out.println("Permission denied.");
            return;
        }
        if (parts.length < 10) {
            System.out.println("Usage: books add <title> <author> <genre> <desc> <year> <keywords> <rating> <id>");
            return;
        }
        Book b = new Book(
                parts[2],
                parts[3],
                parts[4],
                parts[5],
                Integer.parseInt(parts[6]),
                List.of(parts[7].split(",")),
                Double.parseDouble(parts[8]),
                parts[9]
        );
        libraryService.addBook(b);
        System.out.println("Book added.");
    }

    private void booksRemove(String[] parts) {
        if (!authService.isAdmin()) {
            System.out.println("Permission denied.");
            return;
        }
        if (parts.length < 3) {
            System.out.println("Usage: books remove <id>");
            return;
        }
        System.out.println(libraryService.removeBookById(parts[2]) ? "Book removed." : "Book not found.");
    }

    private void printHelp() {
        System.out.println("open <file>");
        System.out.println("close");
        System.out.println("save");
        System.out.println("saveas <file>");
        System.out.println("login <user>");
        System.out.println("logout");
        System.out.println("users add <user> <pass>");
        System.out.println("users remove <user>");
        System.out.println("books all");
        System.out.println("books info <id>");
        System.out.println("books find <title|author|tag> <value>");
        System.out.println("books sort <title|author|year|rating> [asc|desc]");
        System.out.println("books add <title> <author> <genre> <desc> <year> <keywords> <rating> <id>");
        System.out.println("books remove <id>");
        System.out.println("help");
        System.out.println("exit");
    }

    private void exit() {
        System.out.println("Exiting Library CLI...");
        running = false;
    }
}
