package com.retivio.library.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.retivio.library.model.Book;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class JsonBookRepository implements BookRepository {
    private final ObjectMapper objectMapper;
    private List<Book> books = new ArrayList<>();

    public JsonBookRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        try (InputStream input = new ClassPathResource("data/books.json").getInputStream()) {
            books = objectMapper.readValue(input, new TypeReference<List<Book>>() {});
        } catch (Exception exception) {
            throw new IllegalStateException("Could not load data/books.json", exception);
        }
    }

    @Override
    public synchronized List<Book> findAll() {
        return new ArrayList<>(books);
    }

    @Override
    public synchronized Optional<Book> findByIsbn(String isbn) {
        return books.stream()
                .filter(book -> Objects.equals(book.getIsbn(), isbn))
                .findFirst();
    }

    @Override
    public synchronized Book save(Book book) {
        books.add(book);
        return book;
    }
}
