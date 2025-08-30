package com.example.CyTech_ECsite.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.CyTech_ECsite.model.Product;
import com.example.CyTech_ECsite.model.Review;
import com.example.CyTech_ECsite.repository.ProductRepository;
import com.example.CyTech_ECsite.service.ReviewService;

@Controller
public class ReviewController {

	 @Autowired
	    private ReviewService reviewService;

	    @Autowired
	    private ProductRepository productRepository;

	    @GetMapping("/review/post")
	    public String showReviewForm(@RequestParam("productId") Integer productId, Model model) {
	        Product product = productRepository.findById(productId).orElse(null);
	        if (product == null) {
	            return "error"; // 商品が見つからない場合のエラーページ
	        }
	     // 空のReviewオブジェクトを作成し、商品情報を設定
	        Review review = new Review();
	        review.setProduct(product);
	        
	        model.addAttribute("review", review); 
	        return "review_post";
	    }

	    @PostMapping("/review/save")
	    public String saveReview(@ModelAttribute Review review, RedirectAttributes redirectAttributes) {
	    		        
	        // 必須項目のチェック
	        if (review.getDummyUserName() == null || review.getDummyUserName().isEmpty() ||
	            review.getRating() == null || review.getComment() == null || review.getComment().isEmpty()) {
	            redirectAttributes.addFlashAttribute("error", "全ての必須項目を入力してください。");
	            return "redirect:/review/post?productId=" + review.getProduct().getProductId();
	        }
	        
	        Product product = productRepository.findById(review.getProduct().getProductId())
	                .orElseThrow(() -> new IllegalArgumentException("商品が見つかりません"));

	        review.setProduct(product);

	        reviewService.saveReview(review);

	        redirectAttributes.addFlashAttribute("success", "口コミを投稿しました。");
	        return "redirect:/products/" + review.getProduct().getProductId();
	    }
}
