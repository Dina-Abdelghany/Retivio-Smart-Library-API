package com.retivio.library.repository;

import com.retivio.library.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository {
    List<Book> findAll();
    Optional<Book> findByIsbn(String isbn);
    Book save(Book book);
}
