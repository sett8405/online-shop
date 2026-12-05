package org.example.cli.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.example.cli.ConsoleIO;
import org.example.cli.ConsoleViews;
import org.example.cli.Menu;
import org.example.model.Money;
import org.example.model.Product;
import org.example.model.Rating;
import org.example.service.CatalogService;
import org.example.service.CategoryService;
import org.example.service.ReviewService;
import org.example.service.catalog.BrandFilter;
import org.example.service.catalog.CategoryFilter;
import org.example.service.catalog.InStockFilter;
import org.example.service.catalog.MinimumRatingFilter;
import org.example.service.catalog.PriceRangeFilter;
import org.example.service.catalog.ProductFilter;
import org.example.service.catalog.ProductSortStrategy;

/**
 * Console screens for browsing products (US08-US14).
 */
public class CatalogMenu {

    private final ConsoleIO io;
    private final ConsoleViews views;
    private final CatalogService catalog;
    private final CategoryService categories;
    private final ReviewService reviews;
    private final List<ProductSortStrategy> sortStrategies;

    public CatalogMenu(ConsoleIO io, ConsoleViews views, CatalogService catalog,
                       CategoryService categories, ReviewService reviews,
                       List<ProductSortStrategy> sortStrategies) {
        this.io = io;
        this.views = views;
        this.catalog = catalog;
        this.categories = categories;
        this.reviews = reviews;
        this.sortStrategies = List.copyOf(sortStrategies);
    }

    public void open() {
        Menu.sub("Products", io)
                .option("All products", () -> views.printProducts(catalog.getActiveProducts()))
                .option("Product details", this::showProductDetails)
                .option("Search", this::searchProducts)
                .option("Filter", this::filterProducts)
                .option("Sort", this::sortProducts)
                .option("Categories", this::showCategories)
                .option("Products of a category", this::showCategoryProducts)
                .loop();
    }

    private void showProductDetails() {
        Product product = catalog.getProductDetails(io.readLine("Product id"));
        io.println("Id:          " + product.id());
        io.println("Name:        " + product.name());
        io.println("Description: " + product.description());
        io.println("Price:       " + product.price());
        io.println("Brand:       " + product.brand());
        io.println("Category:    " + categories.getCategory(product.categoryId()).name());
        io.println("Images:      " + (product.images().isEmpty()
                ? "-" : String.join(", ", product.images())));
        io.println("Stock:       " + (product.stock() > 0 ? product.stock() : "Out of stock"));
        io.println("Rating:      " + views.formatRating(product));
        views.printReviews(reviews.getReviews(product.id()));
    }

    private void searchProducts() {
        views.printProducts(catalog.searchProducts(io.readLine("Search text")));
    }

    /**
     * Reads the filter values and turns each non-empty one into a {@link ProductFilter}.
     */
    private void filterProducts() {
        io.println("Leave a filter empty to ignore it.");
        Optional<String> categoryId = io.readOptional("Category id");
        Optional<Money> minPrice = io.readOptionalMoney("Minimum price");
        Optional<Money> maxPrice = io.readOptionalMoney("Maximum price");
        Optional<String> brand = io.readOptional("Brand");
        Optional<Rating> minRating = io.readOptional("Minimum rating (1-5)")
                .map(text -> new Rating(Integer.parseInt(text)));
        boolean onlyInStock = io.readYesNo("Only products in stock?");

        List<ProductFilter> filters = new ArrayList<>();
        categoryId.ifPresent(id -> filters.add(new CategoryFilter(categories.getCategory(id))));
        if (minPrice.isPresent() || maxPrice.isPresent()) {
            filters.add(new PriceRangeFilter(minPrice, maxPrice));
        }
        brand.ifPresent(name -> filters.add(new BrandFilter(name)));
        minRating.ifPresent(rating -> filters.add(new MinimumRatingFilter(rating)));
        if (onlyInStock) {
            filters.add(new InStockFilter());
        }
        views.printProducts(catalog.filterProducts(filters));
    }

    private void sortProducts() {
        List<String> names = new ArrayList<>();
        for (ProductSortStrategy strategy : sortStrategies) {
            names.add(strategy.name());
        }
        int choice = io.chooseOption("Sort by", "Back", names);
        if (choice < 1 || choice > sortStrategies.size()) {
            throw new IllegalArgumentException("Unknown sort option.");
        }
        views.printProducts(catalog.sortProducts(sortStrategies.get(choice - 1)));
    }

    private void showCategories() {
        views.printCategories(categories.getActiveCategories());
    }

    private void showCategoryProducts() {
        showCategories();
        views.printProducts(catalog.getProductsByCategory(io.readLine("Category id")));
    }
}
