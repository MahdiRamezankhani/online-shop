package org.example.service;

import org.example.model.Product;
import org.example.model.Review;
import org.example.model.User;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ReviewService {
    private final AuthService authService;
    private final ProductService productService;
    private final OrderService orderService;

    public ReviewService(AuthService authService, ProductService productService, OrderService orderService) {
        this.authService = authService;
        this.productService = productService;
        this.orderService = orderService;
    }

    public Review addReviewAndRating(String productId, String comment, int rating) {
        User user = authService.requireLoggedInUser();
        Product product = productService.getProductInternal(productId);

        if (!orderService.hasUserPurchasedProduct(user.getId(), productId)) {
            throw new IllegalStateException("Only customers who have purchased and paid for this product can submit a review or rating.");
        }

        String reviewId = "REV-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        Review review = new Review(reviewId, productId, user.getId(), user.getFullName(), comment, rating);
        product.addReview(review);
        return review;
    }

    public List<String> getPublicReviewsForProduct(String productId) {
        Product product = productService.getProductInternal(productId);
        return product.getReviews().stream()
                .filter(Review::isValid)
                .map(Review::toPublicDisplay)
                .collect(Collectors.toList());
    }
}
