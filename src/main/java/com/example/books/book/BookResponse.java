package com.example.books.book;

public record BookResponse(Long id, String title, String author, Integer publishedYear) {

    public static BookResponse from(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), book.getPublishedYear());
    }
}
