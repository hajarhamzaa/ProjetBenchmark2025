package com.bench.variantc.bootstrap;

import com.bench.common.entity.Category;
import com.bench.common.entity.Item;
import com.bench.common.repo.CategoryRepository;
import com.bench.common.repo.ItemRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DataLoader implements CommandLineRunner {
    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;

    @Value("${app.seed:false}")
    private boolean seed;

    public DataLoader(CategoryRepository categoryRepository, ItemRepository itemRepository) {
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!seed) return;
        if (categoryRepository.count() > 0 || itemRepository.count() > 0) return;

        int categories = 2000;
        int items = 100_000;

        List<Category> created = new ArrayList<>(categories);
        for (int i = 1; i <= categories; i++) {
            Category c = new Category();
            c.setCode(String.format("CAT%04d", i));
            c.setName("Category " + i);
            created.add(categoryRepository.save(c));
        }

        Random rnd = new Random(42);
        List<Item> buffer = new ArrayList<>(1000);
        for (int i = 1; i <= items; i++) {
            Item it = new Item();
            it.setSku(String.format("SKU%06d", i));
            it.setName("Item " + i);
            it.setPrice(BigDecimal.valueOf(rnd.nextInt(10_000) / 100.0));
            it.setStock(rnd.nextInt(500));
            it.setCategory(created.get(rnd.nextInt(created.size())));
            // description 5 KB approx when needed by tests
            buffer.add(it);
            if (buffer.size() >= 1000) {
                itemRepository.saveAll(buffer);
                buffer.clear();
            }
        }
        if (!buffer.isEmpty()) itemRepository.saveAll(buffer);
    }
}


