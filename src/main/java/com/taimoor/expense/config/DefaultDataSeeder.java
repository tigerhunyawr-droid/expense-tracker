package com.taimoor.expense.config;

import com.taimoor.expense.model.Category;
import com.taimoor.expense.repository.CategoryRepository;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds the default spending categories on first start, when the table is
 * empty. The defaults cover a hostel student's month — food, transport,
 * rent, study, entertainment, health, shopping — with sensible monthly
 * budgets that can be edited or removed from the API afterwards. Seeding
 * never overwrites categories the user already has.
 */
@Component
public class DefaultDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DefaultDataSeeder.class);

    static final List<Category> DEFAULT_CATEGORIES = List.of(
            new Category("Food", "#e76f51", "food", new BigDecimal("10000")),
            new Category("Transport", "#2a9d8f", "bus", new BigDecimal("5000")),
            new Category("Rent", "#264653", "home", new BigDecimal("20000")),
            new Category("Study", "#e9c46a", "book", new BigDecimal("3000")),
            new Category("Entertainment", "#9b5de5", "movie", new BigDecimal("2000")),
            new Category("Health", "#ef476f", "health", new BigDecimal("2000")),
            new Category("Shopping", "#118ab2", "bag", new BigDecimal("3000")),
            new Category("Other", "#6c757d", "other", null));

    private final CategoryRepository categoryRepository;
    private final ExpenseProperties properties;

    public DefaultDataSeeder(CategoryRepository categoryRepository,
                             ExpenseProperties properties) {
        this.categoryRepository = categoryRepository;
        this.properties = properties;
    }

    @Override
    public void run(String... args) {
        if (!properties.seedDefaultCategories()) {
            return;
        }
        if (categoryRepository.count() > 0) {
            return;
        }
        categoryRepository.saveAll(DEFAULT_CATEGORIES);
        log.info("Seeded {} default categories", DEFAULT_CATEGORIES.size());
    }
}
