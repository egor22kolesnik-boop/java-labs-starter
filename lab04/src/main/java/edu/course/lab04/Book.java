package edu.course.lab04;

public final class Book {
    private final String isbn;
    private final String title;

    public Book(String isbn, String title) {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("isbn не должен быть пустым!");

        if (title == null || title.isBlank()) throw new IllegalArgumentException("title не должен быть пустым!");

        this.isbn = isbn;
        this.title = title;
    }

    @Override
    public boolean equals(Object other) {
        if (other instanceof Book book) {
            return isbn.equals(book.isbn);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }
}
