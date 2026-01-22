/**
 * Represents a book in the library system.
 * Contains metadata such as title, author, genre, year, keywords,
 * rating, and a unique identifier.
 */

package bg.tu_varna.library.domain;

import java.util.List;

public class Book {

    private String title;
    private String author;
    private String genre;
    private String description;
    private int year;
    private List<String> keywords;
    private double rating;
    private String uniqueNumber;

    public Book(String title,
                String author,
                String genre,
                String description,
                int year,
                List<String> keywords,
                double rating,
                String uniqueNumber) {

        this.title = title;
        this.author = author;
        this.genre = genre;
        this.description = description;
        this.year = year;
        this.keywords = keywords;
        this.rating = rating;
        this.uniqueNumber = uniqueNumber;
    }


    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public String getDescription() {
        return description;
    }

    public int getYear() {
        return year;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public double getRating() {
        return rating;
    }

    public String getUniqueNumber() {
        return uniqueNumber;
    }


    @Override
    public String toString() {
        return "Title: " + title +
                ", Author: " + author +
                ", Genre: " + genre +
                ", ID: " + uniqueNumber;
    }
}
