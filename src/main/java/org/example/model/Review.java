package org.example.model;

import java.time.LocalDateTime;

public class Review {
    private static final int MAX_COMMENT_LENGTH = 500;

    private final String id;
    private final String productId;
    private final String userId;
    private final String authorDisplayName;
    private final String comment;
    private final int rating;
    private final LocalDateTime createdAt;
    private boolean valid;

    public Review(String id, String productId, String userId, String authorDisplayName, String comment, int rating) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Review ID cannot be empty.");
        }
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Reviewed product ID cannot be empty.");
        }
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("Review author ID cannot be empty.");
        }
        if (authorDisplayName == null || authorDisplayName.isBlank()) {
            throw new IllegalArgumentException("Review author name cannot be empty.");
        }
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("Review comment cannot be empty.");
        }
        if (comment.trim().length() > MAX_COMMENT_LENGTH) {
            throw new IllegalArgumentException("Review comment exceeds maximum length of " + MAX_COMMENT_LENGTH + " characters.");
        }
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        this.id = id;
        this.productId = productId;
        this.userId = userId;
        this.authorDisplayName = authorDisplayName;
        this.comment = comment.trim();
        this.rating = rating;
        this.createdAt = LocalDateTime.now();
        this.valid = true;
    }

    public String toPublicDisplay() {
        return String.format("Reviewer: %s | Rating: %d/5 | Comment: %s", authorDisplayName, rating, comment);
    }

    public String getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public String getUserId() {
        return userId;
    }

    public String getAuthorDisplayName() {
        return authorDisplayName;
    }

    public String getComment() {
        return comment;
    }

    public int getRating() {
        return rating;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isValid() {
        return valid;
    }
}
