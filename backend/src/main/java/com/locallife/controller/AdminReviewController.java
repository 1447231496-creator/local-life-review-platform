package com.locallife.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.locallife.common.Result;
import com.locallife.entity.Review;
import com.locallife.service.ReviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.locallife.dto.ReviewAuditRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/admin/reviews")
public class AdminReviewController {

    private final ReviewService reviewService;

    public AdminReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public Result<IPage<Review>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return Result.ok(reviewService.getAdminPage(page, size, status));
    }

    @PutMapping("/{id}/audit")
    public Result<Review> audit(@PathVariable("id") Long id,
                                @Valid @RequestBody ReviewAuditRequest request) {
        return Result.ok(reviewService.audit(id, request));
    }
}