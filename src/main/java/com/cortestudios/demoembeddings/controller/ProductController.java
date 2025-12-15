package com.cortestudios.demoembeddings.controller;

import com.cortestudios.demoembeddings.model.CreateProductModel;
import com.cortestudios.demoembeddings.model.ProductModel;
import com.cortestudios.demoembeddings.model.ProductSearchModel;
import com.cortestudios.demoembeddings.model.generic.Pagination;
import com.cortestudios.demoembeddings.model.generic.StandardOkResponse;
import com.cortestudios.demoembeddings.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Tag(name = "Products", description = "Product management and semantic search")
@RestController
@RequestMapping("/api/products")
@Validated
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;

    @Operation(
            summary = "Populate database with sample products from fakestoreapi.com",
            description = "Populates the database with sample products and generates embeddings asynchronously"
    )
    @ApiResponse(responseCode = "200", description = "Database populated successfully")
    @PostMapping("/populate")
    public ResponseEntity<StandardOkResponse<List<ProductModel>>> populateDatabase() {
        return ResponseEntity.ok(
                StandardOkResponse.<List<ProductModel>>builder()
                        .statusCode(HttpStatus.OK.name())
                        .statusMessage("Database populated successfully")
                        .result(service.populateDatabase())
                        .build()
        );
    }

    @Operation(
            summary = "Create multiple products",
            description = "Creates multiple products and generates embeddings asynchronously"
    )
    @ApiResponse(responseCode = "200", description = "Products created successfully")
    @PostMapping
    public ResponseEntity<StandardOkResponse<List<ProductModel>>> createSeveral(
            @RequestBody List<@NotNull CreateProductModel> createProductModels) {
        return ResponseEntity.ok(
                StandardOkResponse.<List<ProductModel>>builder()
                        .statusCode(HttpStatus.OK.name())
                        .statusMessage("Products created successfully")
                        .result(service.createSeveral(createProductModels))
                        .build()
        );
    }

    @Operation(
            summary = "Search products",
            description = """
            Performs a search using:
            - Traditional filters (category, name, etc.)
            - Optional semantic search using embeddings
            """
    )
    @ApiResponse(responseCode = "200", description = "Search executed successfully")
    @GetMapping("/search")
    public ResponseEntity<StandardOkResponse<Pagination<ProductModel>>> search(
            @ParameterObject @Valid ProductSearchModel search,
            @Min(0) @RequestParam(name = "page", required = false, defaultValue = "0") int page,
            @Positive @Min(1) @Max(100) @RequestParam(name = "size", required = false, defaultValue = "10") int size,
            @RequestParam(name = "sort", required = false)
            Set<@Pattern(regexp = "^(id|name|description|category|createdAt|updatedAt|active):(asc|desc)$")
                                        String> sort
            ) {
        search.setPage(page);
        search.setSize(size);
        search.setSort(sort);

        return ResponseEntity.ok(
                StandardOkResponse.<Pagination<ProductModel>>builder()
                        .statusCode(HttpStatus.OK.name())
                        .statusMessage("Search completed successfully")
                        .result(service.search(search))
                        .build()
        );
    }

    @Operation(summary = "Get product by ID")
    @ApiResponse(responseCode = "200", description = "Product found")
    @ApiResponse(responseCode = "404", description = "Product not found")
    @GetMapping("/{id}")
    public ResponseEntity<StandardOkResponse<ProductModel>> getById(@PathVariable @NotNull @Positive Long id) {

        return ResponseEntity.ok(
                StandardOkResponse.<ProductModel>builder()
                        .statusCode(HttpStatus.OK.name())
                        .statusMessage("Product retrieved successfully")
                        .result(service.getById(id))
                        .build()
        );
    }

    @Operation(summary = "Update product")
    @ApiResponse(responseCode = "200", description = "Product updated successfully")
    @PutMapping("/{id}")
    public ResponseEntity<StandardOkResponse<ProductModel>> update(
            @PathVariable @NotNull @Positive Long id,
            @RequestBody CreateProductModel model) {

        return ResponseEntity.ok(
                StandardOkResponse.<ProductModel>builder()
                        .statusCode(HttpStatus.OK.name())
                        .statusMessage("Product updated successfully")
                        .result(service.update(id, model))
                        .build()
        );
    }

    @Operation(summary = "Delete product (soft delete)")
    @ApiResponse(responseCode = "200", description = "Product deleted successfully")
    @DeleteMapping("/{id}")
    public ResponseEntity<StandardOkResponse<Void>> delete(@PathVariable @NotNull @Positive Long id) {

        service.delete(id);

        return ResponseEntity.ok(
                StandardOkResponse.<Void>builder()
                        .statusCode(HttpStatus.OK.name())
                        .statusMessage("Product deleted successfully")
                        .build()
        );
    }
}

