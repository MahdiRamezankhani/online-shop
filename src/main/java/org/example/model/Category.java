package org.example.model;

public class Category {
    private final String id;
    private String name;
    private String description;
    private boolean active;

    public Category(String id, String name, String description) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Category ID cannot be empty.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.description = (description == null) ? "" : description.trim();
        this.active = true;
    }

    public void updateDetails(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }
        this.name = name.trim();
        this.description = (description == null) ? "" : description.trim();
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }
}
