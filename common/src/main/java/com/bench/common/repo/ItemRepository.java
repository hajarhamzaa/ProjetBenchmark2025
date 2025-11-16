package com.bench.common.repo;

import com.bench.common.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ItemRepository extends JpaRepository<Item, Long> {

    // Called when categoryId is provided but joinFetch is false
    Page<Item> findByCategoryId(Long categoryId, Pageable pageable);

    // Called when categoryId is provided and joinFetch is true
    // This custom query ensures the Category object is fetched along with Item
    @Query("SELECT i FROM Item i JOIN FETCH i.category c WHERE c.id = :categoryId")
    Page<Item> findByCategoryIdJoinFetch(Long categoryId, Pageable pageable);
}