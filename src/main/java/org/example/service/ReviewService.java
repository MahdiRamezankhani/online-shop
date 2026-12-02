package org.example.service;

import org.example.model.Product;
import org.example.model.Review;
import org.example.model.User;
import org.example.security.CurrentUserProvider;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Review use cases. A review is accepted only for a product the customer has purchased and paid
 * for.
 */
public class ReviewService {

    private final CurrentUserProvider currentUserProvider;
    private final ProductCatalog productCatalog;
    private final OrderQueryService orderQueryService;

    public ReviewService(CurrentUserProvider currentUserProvider,
                         ProductCatalog productCatalog,
                         OrderQueryService orderQueryService) {
        this.currentUserProvider = currentUserProvider;
        this.productCatalog = productCatalog;
        this.orderQueryService = orderQueryService;
    }

    public Review addReviewAndRating(String productId, String comment, int rating) {
        User user = currentUserProvider.requireLoggedInUser();
        Product product = productCatalog.requireProduct(productId);

        if (!orderQueryService.hasUserPurchasedProduct(user.getId(), productId)) {
            throw new IllegalStateException("Only customers who have purchased and paid for this product can submit a review or rating.");
        }

        String reviewId = "REV-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        Review review = new Review(reviewId, productId, user.getId(), user.getFullName(), comment, rating);
        product.addReview(review);
        return review;
    }

    public List<String> getPublicReviewsForProduct(String productId) {
        Product product = productCatalog.requireProduct(productId);
        return product.getReviews().stream()
                .filter(Review::isValid)
                .map(Review::toPublicDisplay)
                .collect(Collectors.toList());
    }
}
