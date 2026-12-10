package software.ulpgc.kata5.service;

public record Book(int id, String title, String author) {
    public String toJson() {
        return "{\"id\":%d,\"title\":\"%s\",\"author\":\"%s\"}".formatted(id, title, author);
    }
}