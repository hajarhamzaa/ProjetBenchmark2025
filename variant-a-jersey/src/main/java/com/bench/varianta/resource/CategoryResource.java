package com.bench.varianta.resource;

import com.bench.common.entity.Category;
import com.bench.common.repo.CategoryRepository;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

@Component
@Path("/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {
    private final CategoryRepository categoryRepository;

    public CategoryResource(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GET
    public Page<Category> list(@QueryParam("page") @DefaultValue("0") int page,
                               @QueryParam("size") @DefaultValue("20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return categoryRepository.findAll(pageable);
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        return categoryRepository.findById(id)
                .map(c -> Response.ok(c).build()) // <--- FIXED: Explicitly build Response
                .orElse(Response.status(404).build()); // <--- Also add .build() here
    }

    @POST
    public Category create(Category c) { c.setId(null); return categoryRepository.save(c); }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, Category c) {
        return categoryRepository.findById(id).map(existing -> {
            existing.setCode(c.getCode());
            existing.setName(c.getName());
            return Response.ok(categoryRepository.save(existing)).build();
        }).orElse(Response.status(404).build());
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (!categoryRepository.existsById(id)) return Response.status(404).build();
        categoryRepository.deleteById(id);
        return Response.noContent().build();
    }
}


