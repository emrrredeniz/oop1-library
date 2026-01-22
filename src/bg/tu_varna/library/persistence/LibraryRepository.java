/**
 * Handles persistence of library data.
 * Responsible for loading books from a file and saving them back.
 */


package bg.tu_varna.library.persistence;

import bg.tu_varna.library.domain.Book;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LibraryRepository {

    public List<Book> load(String file) throws IOException {
        List<Book> books = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", -1);
                books.add(new Book(
                        p[0],
                        p[1],
                        p[2],
                        p[3],
                        Integer.parseInt(p[4]),
                        Arrays.asList(p[5].split(",")),
                        Double.parseDouble(p[6]),
                        p[7]
                ));
            }
        }
        return books;
    }

    public void save(String file, List<Book> books) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (Book b : books) {
                bw.write(String.join("|",
                        b.getTitle(),
                        b.getAuthor(),
                        b.getGenre(),
                        b.getDescription(),
                        String.valueOf(b.getYear()),
                        String.join(",", b.getKeywords()),
                        String.valueOf(b.getRating()),
                        b.getUniqueNumber()
                ));
                bw.newLine();
            }
        }
    }
}
