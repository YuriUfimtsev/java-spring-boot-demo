package com.example.books.book;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    public Book findById(long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public Book create(NewBookRequest request) {
        Book book = new Book(request.title(), request.author(), request.publishedYear());
        Book saved = bookRepository.save(book);
        log.info("Book created, id={}", saved.getId());
        return saved;
    }

    @Transactional
    public void delete(long id) {
        Book book = findById(id);
        bookRepository.delete(book);
        log.info("Book deleted, id={}", id);
    }
}
