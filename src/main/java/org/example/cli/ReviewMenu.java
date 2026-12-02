package org.example.cli;

import org.example.service.ReviewService;

import java.util.List;

/**
 * Product review menu.
 */
public class ReviewMenu {

    private final ReviewService reviewService;
    private final ConsoleIO io;

    public ReviewMenu(ReviewService reviewService, ConsoleIO io) {
        this.reviewService = reviewService;
        this.io = io;
    }

    public void show() {
        io.println("1. Submit Review & Rating  2. View Product Reviews");
        String sub = io.readTrimmed();
        if ("1".equals(sub)) {
            submitReview();
        } else if ("2".equals(sub)) {
            viewReviews();
        }
    }

    private void submitReview() {
        String productId = io.readTrimmed("Product ID: ");
        int rating = io.readInt("Rating (1 to 5): ");
        String comment = io.readLine("Review Comment: ");
        reviewService.addReviewAndRating(productId, comment, rating);
        io.println("Your review and rating have been recorded.");
    }

    private void viewReviews() {
        String productId = io.readTrimmed("Product ID: ");
        List<String> reviews = reviewService.getPublicReviewsForProduct(productId);
        if (reviews.isEmpty()) {
            io.println("No reviews submitted for this product yet.");
        } else {
            reviews.forEach(io::println);
        }
    }
}
