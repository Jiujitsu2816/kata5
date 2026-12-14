package software.ulpgc.kata5.service;

import java.util.List;

public class BookCatalog {
    private final List<Book> books = List.of(
            new Book(1, "Clean Code", "Robert C. Martin"),
            new Book(2, "Refactoring", "Martin Fowler"),
            new Book(3, "Domain-Driven Design", "Eric Evans")
    );

    public List<Book> books() {
        return books;
    }
}