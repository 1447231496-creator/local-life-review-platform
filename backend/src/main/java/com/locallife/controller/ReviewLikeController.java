package com.locallife.controller;

import com.locallife.common.Result;
import com.locallife.service.ReviewLikeService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user/reviews")
public class ReviewLikeController {

    private final ReviewLikeService reviewLikeService;

    public ReviewLikeController(ReviewLikeService reviewLikeService) {
        this.reviewLikeService = reviewLikeService;
    }

    @PostMapping("/{reviewId}/like")
    public Result<Void> like(@PathVariable("reviewId") Long reviewId) {
        reviewLikeService.like(reviewId);
        return Result.ok();
    }

    @DeleteMapping("/{reviewId}/like")
    public Result<Void> unlike(@PathVariable("reviewId") Long reviewId) {
        reviewLikeService.unlike(reviewId);
        return Result.ok();
    }

    @GetMapping("/{reviewId}/like")
    public Result<Boolean> liked(@PathVariable("reviewId") Long reviewId) {
        return Result.ok(reviewLikeService.isLiked(reviewId));
    }
}
