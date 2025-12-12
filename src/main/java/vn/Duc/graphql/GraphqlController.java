package vn.Duc.graphql;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import vn.Duc.model.Category;
import vn.Duc.model.Product;
import vn.Duc.model.User;
import vn.Duc.repository.CategoryRepository;
import vn.Duc.repository.ProductRepository;
import vn.Duc.repository.UserRepository;

import java.util.List;
import java.util.Optional;

/**
 * GraphQL controller handling queries and mutations for categories, users and products.
 *
 * The methods in this controller are annotated with {@code @QueryMapping} and {@code @MutationMapping}
 * and correspond directly to fields defined in {@code schema.graphqls}.  Spring will automatically
 * map GraphQL queries to these methods by name.
 */
@Controller
public class GraphqlController {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Autowired
    public GraphqlController(UserRepository userRepository,
                             CategoryRepository categoryRepository,
                             ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    // ========================= QUERY MAPPINGS =========================

    /**
     * Returns all products sorted by price ascending.
     */
    @QueryMapping
    public List<Product> allProductsSortedByPrice() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    /**
     * Returns all products belonging to a specific category.
     */
    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    /**
     * Fetch a product by its id. Returns null if not found.
     */
    @QueryMapping
    public Product product(@Argument Long id) {
        return productRepository.findById(id).orElse(null);
    }

    /**
     * Fetch a user by its id. Returns null if not found.
     */
    @QueryMapping
    public User user(@Argument Long id) {
        return userRepository.findById(id).orElse(null);
    }

    /**
     * Fetch a category by its id. Returns null if not found.
     */
    @QueryMapping
    public Category category(@Argument Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    /**
     * Fetch all products.
     */
    @QueryMapping
    public List<Product> products() {
        return productRepository.findAll();
    }

    /**
     * Fetch all users.
     */
    @QueryMapping
    public List<User> users() {
        return userRepository.findAll();
    }

    /**
     * Fetch all categories.
     */
    @QueryMapping
    public List<Category> categories() {
        return categoryRepository.findAll();
    }

    // ======================== MUTATION MAPPINGS =========================

    /**
     * Create a new user.
     */
    @MutationMapping
    public User createUser(@Argument String fullName,
                           @Argument String email,
                           @Argument String password,
                           @Argument String phone) {
        User user = new User(fullName, email, password, phone);
        return userRepository.save(user);
    }

    /**
     * Update an existing user. Any non-null argument will be updated. Returns the updated user or null if not found.
     */
    @Transactional
    @MutationMapping
    public User updateUser(@Argument Long id,
                           @Argument String fullName,
                           @Argument String email,
                           @Argument String password,
                           @Argument String phone) {
        Optional<User> optional = userRepository.findById(id);
        if (optional.isEmpty()) {
            return null;
        }
        User user = optional.get();
        if (fullName != null) user.setFullName(fullName);
        if (email != null) user.setEmail(email);
        if (password != null) user.setPassword(password);
        if (phone != null) user.setPhone(phone);
        return user;
    }

    /**
     * Delete a user by id.
     */
    @MutationMapping
    public Boolean deleteUser(@Argument Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Create a new category.
     */
    @MutationMapping
    public Category createCategory(@Argument String name,
                                   @Argument String images) {
        Category category = new Category(name, images);
        return categoryRepository.save(category);
    }

    /**
     * Update an existing category.
     */
    @Transactional
    @MutationMapping
    public Category updateCategory(@Argument Long id,
                                   @Argument String name,
                                   @Argument String images) {
        Optional<Category> optional = categoryRepository.findById(id);
        if (optional.isEmpty()) {
            return null;
        }
        Category category = optional.get();
        if (name != null) category.setName(name);
        if (images != null) category.setImages(images);
        return category;
    }

    /**
     * Delete a category by id.
     */
    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        if (categoryRepository.existsById(id)) {
            categoryRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * Create a new product. Requires user and category IDs to link the product.
     */
    @MutationMapping
    public Product createProduct(@Argument String title,
                                @Argument Integer quantity,
                                @Argument String description,
                                @Argument Double price,
                                @Argument Long userId,
                                @Argument Long categoryId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("Invalid user ID"));
        Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new IllegalArgumentException("Invalid category ID"));
        Product product = new Product(title, quantity, description, price, user, category);
        return productRepository.save(product);
    }

    /**
     * Update an existing product.
     */
    @Transactional
    @MutationMapping
    public Product updateProduct(@Argument Long id,
                                @Argument String title,
                                @Argument Integer quantity,
                                @Argument String description,
                                @Argument Double price,
                                @Argument Long userId,
                                @Argument Long categoryId) {
        Optional<Product> optional = productRepository.findById(id);
        if (optional.isEmpty()) {
            return null;
        }
        Product product = optional.get();
        if (title != null) product.setTitle(title);
        if (quantity != null) product.setQuantity(quantity);
        if (description != null) product.setDescription(description);
        if (price != null) product.setPrice(price);
        if (userId != null) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid user ID"));
            product.setUser(user);
        }
        if (categoryId != null) {
            Category category = categoryRepository.findById(categoryId)
                    .orElseThrow(() -> new IllegalArgumentException("Invalid category ID"));
            product.setCategory(category);
        }
        return product;
    }

    /**
     * Delete a product by id.
     */
    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // ======================== SCHEMA MAPPINGS =========================

    /**
     * GraphQL schema mapping for resolving the user of a product.  This method
     * is invoked by the GraphQL engine whenever the client requests the
     * {@code user} field on a Product.  Lazy loading within JPA is safe
     * because of the transactional context provided by Spring GraphQL.
     */
    @SchemaMapping(typeName = "Product", field = "user")
    public User getUser(Product product) {
        // Accessing product.getUser() triggers a lazy load if necessary.
        return product.getUser();
    }

    /**
     * GraphQL schema mapping for resolving the category of a product.
     */
    @SchemaMapping(typeName = "Product", field = "category")
    public Category getCategory(Product product) {
        return product.getCategory();
    }

    /**
     * GraphQL schema mapping for resolving the categories of a user.
     */
    @SchemaMapping(typeName = "User", field = "categories")
    public List<Category> getUserCategories(User user) {
        return user.getCategories().stream().toList();
    }

    /**
     * GraphQL schema mapping for resolving the products of a user.
     */
    @SchemaMapping(typeName = "User", field = "products")
    public List<Product> getUserProducts(User user) {
        return user.getProducts();
    }

    /**
     * GraphQL schema mapping for resolving the users of a category.
     */
    @SchemaMapping(typeName = "Category", field = "users")
    public List<User> getCategoryUsers(Category category) {
        return category.getUsers().stream().toList();
    }

    /**
     * GraphQL schema mapping for resolving the products of a category.
     */
    @SchemaMapping(typeName = "Category", field = "products")
    public List<Product> getCategoryProducts(Category category) {
        return category.getProducts();
    }
}