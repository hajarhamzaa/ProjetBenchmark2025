package com.bench.varianta.resource;

import com.bench.common.entity.Category;
import com.bench.common.entity.Item;
import com.bench.common.repo.CategoryRepository;
import com.bench.common.repo.ItemRepository;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
@Path("/items")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ItemResource {
    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;

    @Value("${app.joinFetch:false}")
    private boolean joinFetch;

    public ItemResource(ItemRepository itemRepository, CategoryRepository categoryRepository) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
    }

    @GET
    public Page<Item> list(@QueryParam("categoryId") Long categoryId,
                           @QueryParam("page") @DefaultValue("0") int page,
                           @QueryParam("size") @DefaultValue("20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        if (categoryId == null) return itemRepository.findAll(pageable);
        if (joinFetch) return itemRepository.findByCategoryIdJoinFetch(categoryId, pageable);
        return itemRepository.findByCategoryId(categoryId, pageable);
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        return itemRepository.findById(id)
                .map(i -> Response.ok(i).build()) // <--- FIXED: Explicitly build Response
                .orElse(Response.status(404).build()); // <--- Also add .build() here
    }

    @POST
    public Response create(Item i) {
        if (i.getCategory() == null || i.getCategory().getId() == null) return Response.status(400).build();
        Category c = categoryRepository.findById(i.getCategory().getId()).orElse(null);
        if (c == null) return Response.status(400).build();
        i.setCategory(c);
        i.setId(null);
        return Response.ok(itemRepository.save(i)).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, Item i) {
        return itemRepository.findById(id).map(existing -> {
            existing.setName(i.getName());
            existing.setPrice(i.getPrice());
            existing.setStock(i.getStock());
            existing.setDescription(i.getDescription());
            if (i.getCategory() != null && i.getCategory().getId() != null) {
                categoryRepository.findById(i.getCategory().getId()).ifPresent(existing::setCategory);
            }
            return Response.ok(itemRepository.save(existing)).build();
        }).orElse(Response.status(404).build());
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (!itemRepository.existsById(id)) return Response.status(404).build();
        itemRepository.deleteById(id);
        return Response.noContent().build();
    }
}


