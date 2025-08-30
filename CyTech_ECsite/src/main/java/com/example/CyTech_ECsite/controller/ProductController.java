package com.example.CyTech_ECsite.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.CyTech_ECsite.model.Product;
import com.example.CyTech_ECsite.model.Review;
import com.example.CyTech_ECsite.model.SaleItem;
import com.example.CyTech_ECsite.repository.ProductRepository;
import com.example.CyTech_ECsite.service.ReviewService;
import com.example.CyTech_ECsite.service.SaleItemService;

@Controller
@RequestMapping("/products")
public class ProductController {

	private final ProductRepository productRepository;
	private final ReviewService reviewService;
	private final SaleItemService saleItemService;

	@Autowired
	public ProductController(ProductRepository productRepository, ReviewService reviewService, SaleItemService saleItemService) {
		this.productRepository = productRepository;
		this.reviewService = reviewService;
		this.saleItemService = saleItemService;
	}

	@GetMapping
	@Transactional
	public String searchProducts(@RequestParam(value = "keyword", required = false) String keyword,
								 @RequestParam(value = "category", required = false) String categoryId,
								 Model model) {

		List<Product> products;

		// キーワードもカテゴリも未指定の場合、全商品を取得
		if ((keyword == null || keyword.isBlank()) && (categoryId == null || categoryId.isBlank())) {
			products = productRepository.findAll();
		}
		// キーワードのみ指定の場合、あいまい検索
		else if (keyword != null && !keyword.isBlank()) {
			products = productRepository.findByProductNameContainingOrCompanyCompanyNameContaining(keyword, keyword);
		}
		// カテゴリのみ指定の場合、カテゴリ検索
		else if (categoryId != null && !categoryId.isBlank()) {
			products = productRepository.findByCategory_CategoryId(Integer.valueOf(categoryId));
		}
		// 両方指定の場合、キーワードとカテゴリで絞り込み
		else {
			products = productRepository.findByProductNameContainingAndCategory_CategoryId(keyword, Integer.valueOf(categoryId));
		}

		// 有効なセール商品を一度にすべて取得
		List<SaleItem> saleItems = saleItemService.getCurrentSaleItems();
		
		// 商品IDをキーとするマップに変換
		Map<Integer, SaleItem> saleItemMap = saleItems.stream()
			.collect(Collectors.toMap(
				item -> item.getProduct().getProductId(),
				item -> item
			));

		model.addAttribute("products", products);
		model.addAttribute("saleItems", saleItemMap); // Mapをモデルに追加
		
		return "products";
	}

	@GetMapping("/{productId}")
	public String showProductDetail(@PathVariable("productId") Integer productId, Model model) {
		// IDを使って商品を取得する
		Optional<Product> productOptional = productRepository.findById(productId);

		if (productOptional.isPresent()) {
			Product product = productOptional.get();
			List<Review> reviews = reviewService.getReviewsByProductId(productId);
			
			// 商品がセール品かどうかをチェックし、セール価格を設定
			Optional<SaleItem> saleItemOptional = saleItemService.getSaleItemByProductId(productId);
			if (saleItemOptional.isPresent()) {
				model.addAttribute("saleItem", saleItemOptional.get());
			}

			model.addAttribute("product", product);
			model.addAttribute("reviews", reviews);
			return "product-detail";
		} else {
			return "redirect:/products";
		}
	}
}
