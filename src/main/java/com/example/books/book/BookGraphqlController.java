package com.example.books.book;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class BookGraphqlController {
    private final BookService books;

    public BookGraphqlController(BookService books) {
        this.books = books;
    }

    @QueryMapping
    public BookResponse book(@Argument Long id) {
        try {
            return BookResponse.from(books.findById(id));
        } catch (ResponseStatusException e) {
            if (e.getStatusCode().equals(HttpStatus.NOT_FOUND)) {
                return null;
            }
            throw e;
        }
    }

    @MutationMapping
    public BookResponse createBook(@Argument NewBookRequest input) {
        return BookResponse.from(books.create(input));
    }
}
