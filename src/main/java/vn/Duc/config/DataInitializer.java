package vn.Duc.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import vn.Duc.model.Category;
import vn.Duc.model.Product;
import vn.Duc.model.User;
import vn.Duc.repository.CategoryRepository;
import vn.Duc.repository.ProductRepository;
import vn.Duc.repository.UserRepository;

import java.util.Arrays;

/**
 * Loads some initial data into the in‑memory database when the application starts.
 * This simplifies testing the GraphQL queries and ensures the UI has something to display.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataInitializer(UserRepository userRepository,
                           CategoryRepository categoryRepository,
                           ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        // Only insert data if database is empty
        if (userRepository.count() > 0 || categoryRepository.count() > 0 || productRepository.count() > 0) {
            return;
        }
        // Create categories
        Category electronics = new Category("Electronics", "/img/electronics.png");
        Category fashion = new Category("Fashion", "/img/fashion.png");
        Category books = new Category("Books", "/img/books.png");
        categoryRepository.saveAll(Arrays.asList(electronics, fashion, books));

        // Create users
        User alice = new User("Alice Nguyen", "alice@example.com", "password", "0123456789");
        User bob = new User("Bob Tran", "bob@example.com", "password", "0987654321");
        // Assign categories to users (many‑to‑many)
        alice.getCategories().add(electronics);
        alice.getCategories().add(books);
        bob.getCategories().add(fashion);
        bob.getCategories().add(books);
        userRepository.saveAll(Arrays.asList(alice, bob));

        // Create products
        Product laptop = new Product("Laptop", 5, "A powerful laptop", 1500.0, alice, electronics);
        Product phone = new Product("Smartphone", 10, "Latest smartphone", 800.0, alice, electronics);
        Product tshirt = new Product("T‑Shirt", 50, "Cotton t‑shirt", 20.0, bob, fashion);
        Product novel = new Product("Novel", 100, "Best‑selling novel", 15.0, bob, books);
        productRepository.saveAll(Arrays.asList(laptop, phone, tshirt, novel));
    }
}