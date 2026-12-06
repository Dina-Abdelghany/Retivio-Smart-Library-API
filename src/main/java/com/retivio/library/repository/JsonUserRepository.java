package com.retivio.library.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.retivio.library.model.User;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class JsonUserRepository implements UserRepository {
    private final ObjectMapper objectMapper;
    private List<User> users = new ArrayList<>();

    public JsonUserRepository(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        try (InputStream input = new ClassPathResource("data/users.json").getInputStream()) {
            users = objectMapper.readValue(input, new TypeReference<List<User>>() {});
        } catch (Exception exception) {
            throw new IllegalStateException("Could not load data/users.json", exception);
        }
    }

    @Override
    public synchronized List<User> findAll() {
        return new ArrayList<>(users);
    }

    @Override
    public synchronized Optional<User> findById(String id) {
        return users.stream()
                .filter(user -> Objects.equals(user.getId(), id))
                .findFirst();
    }

    @Override
    public synchronized User save(User user) {
        users.add(user);
        return user;
    }
}
