package software.ulpgc.kata5.service;

import java.util.List;
import java.util.stream.Collectors;

public class BookCatalog {
    private final List<Book> books = List.of(
            new Book(1, "Clean Code", "Robert C. Martin"),
            new Book(2, "Refactoring", "Martin Fowler"),
            new Book(3, "Domain-Driven Design", "Eric Evans")
    );

    public String toJson(String version) {
        String items = books.stream().map(Book::toJson).collect(Collectors.joining(","));
        return "{\"version\":\"%s\",\"books\":[%s]}".formatted(version, items);
    }
}