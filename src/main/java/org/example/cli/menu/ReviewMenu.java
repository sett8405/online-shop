package org.example.cli.menu;

import org.example.cli.ConsoleIO;
import org.example.cli.ConsoleViews;
import org.example.cli.Menu;
import org.example.service.ReviewService;

/**
 * Console screens for reviews and ratings (US30-US32).
 */
public class ReviewMenu {

    private final ConsoleIO io;
    private final ConsoleViews views;
    private final ReviewService reviews;

    public ReviewMenu(ConsoleIO io, ConsoleViews views, ReviewService reviews) {
        this.io = io;
        this.views = views;
        this.reviews = reviews;
    }

    public void open() {
        Menu.sub("Reviews and ratings", io)
                .option("Write a review", this::submitReview)
                .option("Rate a product", this::rateProduct)
                .option("Show reviews of a product",
                        () -> views.printReviews(reviews.getReviews(io.readLine("Product id"))))
                .loop();
    }

    private void submitReview() {
        String productId = io.readLine("Product id");
        String text = io.readLine("Your review");
        reviews.submitReview(productId, text);
        io.println("Your review was saved.");
    }

    private void rateProduct() {
        String productId = io.readLine("Product id");
        int score = io.readInt("Rating (1-5)");
        reviews.rateProduct(productId, score);
        io.println("Your rating was saved.");
    }
}
