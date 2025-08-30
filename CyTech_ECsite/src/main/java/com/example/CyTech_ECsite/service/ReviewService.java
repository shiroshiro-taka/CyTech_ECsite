package com.example.CyTech_ECsite.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.CyTech_ECsite.model.Review;
import com.example.CyTech_ECsite.repository.ReviewRepository;

@Service
public class ReviewService {

	 @Autowired
	    private ReviewRepository reviewRepository;

	    // レビューを保存するメソッド
	    public void saveReview(Review review) {
	        review.setCreateAt(LocalDateTime.now());
	        review.setUpdateAt(LocalDateTime.now());
	        reviewRepository.save(review);
	    }

	    // 商品IDでレビューを取得するメソッド
	    public List<Review> getReviewsByProductId(Integer productId) {
	        return reviewRepository.findByProductProductId(productId);
	    }
}
