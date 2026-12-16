package com.example.ecommerce.product;

import com.example.ecommerce.category.Category;
import com.example.ecommerce.category.CategoryRepository;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.product.dto.ProductRequest;
import com.example.ecommerce.product.dto.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

  private final ProductRepository productRepository;
  private final CategoryRepository categoryRepository;

  @Transactional
  public ProductResponse createProduct(ProductRequest request) {
    Category category = findCategory(request.categoryId());
    Product product =
        Product.builder()
            .name(request.name())
            .description(request.description())
            .price(request.price())
            .stock(request.stock())
            .category(category)
            .build();
    productRepository.save(product);
    return ProductResponse.from(product);
  }

  public Page<ProductResponse> getProducts(Long categoryId, String keyword, Pageable pageable) {
    return productRepository.search(categoryId, keyword, pageable).map(ProductResponse::from);
  }

  public ProductResponse getProduct(Long productId) {
    return ProductResponse.from(findProduct(productId));
  }

  @Transactional
  public ProductResponse updateProduct(Long productId, ProductRequest request) {
    Product product = findProduct(productId);
    Category category = findCategory(request.categoryId());
    product.update(
        request.name(), request.description(), request.price(), request.stock(), category);
    return ProductResponse.from(product);
  }

  @Transactional
  public void deleteProduct(Long productId) {
    Product product = findProduct(productId);
    productRepository.delete(product);
  }

  public Product findProduct(Long productId) {
    return productRepository
        .findById(productId)
        .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
  }

  private Category findCategory(Long categoryId) {
    return categoryRepository
        .findById(categoryId)
        .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
  }
}
