package com.bookstore.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Category {
    private int id;
    private String name;

    public static final List<Category> STATIC_CATEGORIES = new ArrayList<>();

    static {
        STATIC_CATEGORIES.add(new Category(1, "Fiction"));
        STATIC_CATEGORIES.add(new Category(2, "Non-Fiction"));
        STATIC_CATEGORIES.add(new Category(3, "Science"));
        STATIC_CATEGORIES.add(new Category(4, "Biography"));
        STATIC_CATEGORIES.add(new Category(5, "Children"));
        STATIC_CATEGORIES.add(new Category(6, "Programming"));
    }

    public Category() {}

    public Category(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public static Optional<Category> findByName(String name) {
        if (name == null || name.isBlank()) {
            return Optional.empty();
        }
        return STATIC_CATEGORIES.stream()
                .filter(category -> category.getName().equalsIgnoreCase(name.trim()))
                .findFirst();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
