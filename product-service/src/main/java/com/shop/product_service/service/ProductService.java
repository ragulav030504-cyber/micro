package com.shop.product_service.service;

import com.shop.product_service.dto.ProductRequest;
import com.shop.product_service.dto.ProductResponse;
import com.shop.product_service.entity.Product;
import com.shop.product_service.exception.ProductNotFoundException;
import com.shop.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository repository;

    public ProductResponse create(ProductRequest req) {
        LocalDateTime now = LocalDateTime.now();
        Product product = Product.builder()
                .name(req.name().trim())
                .description(req.description())
                .price(req.price())
                .category(req.category().trim())
                .stock(req.stock())
                .attributes(req.attributes())
                .createdAt(now)
                .updatedAt(now)
                .build();
        return toResponse(repository.save(product));
    }

    public ProductResponse getById(String id) {
        return toResponse(find(id));
    }

    public Page<ProductResponse> search(String category, String name, Pageable pageable) {
        boolean hasCategory = category != null && !category.isBlank();
        boolean hasName = name != null && !name.isBlank();

        Page<Product> page;
        if (hasCategory && hasName) {
            page = repository.findByCategoryIgnoreCaseAndNameContainingIgnoreCase(category, name, pageable);
        } else if (hasCategory) {
            page = repository.findByCategoryIgnoreCase(category, pageable);
        } else if (hasName) {
            page = repository.findByNameContainingIgnoreCase(name, pageable);
        } else {
            page = repository.findAll(pageable);
        }
        return page.map(this::toResponse);
    }

    public ProductResponse update(String id, ProductRequest req) {
        Product product = find(id);
        product.setName(req.name().trim());
        product.setDescription(req.description());
        product.setPrice(req.price());
        product.setCategory(req.category().trim());
        product.setStock(req.stock());
        product.setAttributes(req.attributes());
        product.setUpdatedAt(LocalDateTime.now());
        return toResponse(repository.save(product));
    }

    public void delete(String id) {
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private Product find(String id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.getCategory(), p.getStock(), p.getAttributes(), p.getCreatedAt(), p.getUpdatedAt());
    }
}