package com.bench.variantc.web;

import com.bench.common.entity.Category;
import com.bench.common.entity.Item;
import com.bench.common.repo.CategoryRepository;
import com.bench.common.repo.ItemRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/items")
public class ItemController {
    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;

    @Value("${app.joinFetch:false}")
    private boolean joinFetch;

    public ItemController(ItemRepository itemRepository, CategoryRepository categoryRepository) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public Page<Item> list(@RequestParam(required = false) Long categoryId,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (categoryId == null) {
            return itemRepository.findAll(pageable);
        }
        if (joinFetch) {
            return itemRepository.findByCategoryIdJoinFetch(categoryId, pageable);
        }
        return itemRepository.findByCategoryId(categoryId, pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Item> get(@PathVariable Long id) {
        return itemRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Item> create(@RequestBody Item i) {
        if (i.getCategory() != null && i.getCategory().getId() != null) {
            Category c = categoryRepository.findById(i.getCategory().getId()).orElse(null);
            if (c == null) return ResponseEntity.badRequest().build();
            i.setCategory(c);
        } else {
            return ResponseEntity.badRequest().build();
        }
        i.setId(null);
        return ResponseEntity.ok(itemRepository.save(i));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Item> update(@PathVariable Long id, @RequestBody Item i) {
        return itemRepository.findById(id).map(existing -> {
            existing.setName(i.getName());
            existing.setPrice(i.getPrice());
            existing.setStock(i.getStock());
            existing.setDescription(i.getDescription());
            if (i.getCategory() != null && i.getCategory().getId() != null) {
                categoryRepository.findById(i.getCategory().getId()).ifPresent(existing::setCategory);
            }
            return ResponseEntity.ok(itemRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!itemRepository.existsById(id)) return ResponseEntity.notFound().build();
        itemRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}


