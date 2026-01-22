/**
 * Provides in-memory management of books.
 * Supports searching, sorting, adding, and removing books.
 */

package bg.tu_varna.library.service;

import bg.tu_varna.library.domain.Book;
import bg.tu_varna.library.persistence.LibraryRepository;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class LibraryService {

    private final List<Book> books = new ArrayList<>();
    private final LibraryRepository repo = new LibraryRepository();

    public void loadFromFile(String file) throws IOException {
        books.clear();
        books.addAll(repo.load(file));
    }

    public void saveToFile(String file) throws IOException {
        repo.save(file, books);
    }

    public void addBook(Book book) {
        books.add(book);
    }

    public boolean removeBookById(String uniqueNumber) {
        return books.removeIf(b -> b.getUniqueNumber().equals(uniqueNumber));
    }

    public List<Book> getAllBooks() {
        return new ArrayList<>(books);
    }

    public Book getBookById(String uniqueNumber) {
        return books.stream().filter(b -> b.getUniqueNumber().equals(uniqueNumber)).findFirst().orElse(null);
    }

    public List<Book> findByTitle(String title) {
        String t = title.toLowerCase(Locale.ROOT);
        return books.stream().filter(b -> b.getTitle().toLowerCase(Locale.ROOT).contains(t)).collect(Collectors.toList());
    }

    public List<Book> findByAuthor(String author) {
        String a = author.toLowerCase(Locale.ROOT);
        return books.stream().filter(b -> b.getAuthor().toLowerCase(Locale.ROOT).contains(a)).collect(Collectors.toList());
    }

    public List<Book> findByTag(String tag) {
        String t = tag.toLowerCase(Locale.ROOT);
        return books.stream().filter(b -> b.getKeywords().stream().anyMatch(k -> k.toLowerCase(Locale.ROOT).contains(t))).collect(Collectors.toList());
    }

    public List<Book> sortByTitle(boolean asc) {
        return sort(Comparator.comparing(Book::getTitle), asc);
    }

    public List<Book> sortByAuthor(boolean asc) {
        return sort(Comparator.comparing(Book::getAuthor), asc);
    }

    public List<Book> sortByYear(boolean asc) {
        return sort(Comparator.comparingInt(Book::getYear), asc);
    }

    public List<Book> sortByRating(boolean asc) {
        return sort(Comparator.comparingDouble(Book::getRating), asc);
    }

    private List<Book> sort(Comparator<Book> c, boolean asc) {
        return books.stream().sorted(asc ? c : c.reversed()).collect(Collectors.toList());
    }
}
