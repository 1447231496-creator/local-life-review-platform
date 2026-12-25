package com.locallife.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.locallife.common.Result;
import com.locallife.entity.Review;
import com.locallife.service.ReviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/merchants")
public class MerchantReviewController {

    private final ReviewService reviewService;

    public MerchantReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/{merchantId}/reviews")
    public Result<IPage<Review>> list(
            @PathVariable("merchantId") Long merchantId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.ok(reviewService.getApprovedPage(merchantId, page, size));
    }
}