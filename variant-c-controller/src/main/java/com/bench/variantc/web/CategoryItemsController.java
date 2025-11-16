package com.bench.variantc.web;

import com.bench.common.repo.ItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import com.bench.common.entity.Item;

@RestController
@RequestMapping("/categories/{categoryId}/items")
public class CategoryItemsController {
    private final ItemRepository itemRepository;

    public CategoryItemsController(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @GetMapping
    public Page<Item> listByCategory(@PathVariable Long categoryId,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return itemRepository.findByCategoryId(categoryId, pageable);
    }
}


