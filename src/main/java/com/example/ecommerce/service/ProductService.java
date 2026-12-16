package com.example.ecommerce.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.domain.Product;
import com.example.ecommerce.dto.product.ProductRequest;
import com.example.ecommerce.dto.product.ProductResponse;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.repository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

	private final ProductRepository productRepository;

	@Transactional
	public ProductResponse createProduct(ProductRequest request) {
		Product product = Product.builder()
			.name(request.name())
			.description(request.description())
			.price(request.price())
			.stock(request.stock())
			.build();
		productRepository.save(product);
		return ProductResponse.from(product);
	}

	public List<ProductResponse> getProducts() {
		return productRepository.findAll().stream()
			.map(ProductResponse::from)
			.toList();
	}

	public ProductResponse getProduct(Long productId) {
		return ProductResponse.from(findProduct(productId));
	}

	@Transactional
	public ProductResponse updateProduct(Long productId, ProductRequest request) {
		Product product = findProduct(productId);
		product.update(request.name(), request.description(), request.price(), request.stock());
		return ProductResponse.from(product);
	}

	@Transactional
	public void deleteProduct(Long productId) {
		Product product = findProduct(productId);
		productRepository.delete(product);
	}

	public Product findProduct(Long productId) {
		return productRepository.findById(productId)
			.orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND));
	}
}
