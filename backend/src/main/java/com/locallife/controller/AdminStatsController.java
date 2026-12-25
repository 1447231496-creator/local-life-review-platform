package com.locallife.controller;

import com.locallife.common.Result;
import com.locallife.dto.CategoryStatVO;
import com.locallife.dto.RatingStatVO;
import com.locallife.dto.StatsOverviewVO;
import com.locallife.dto.TrendStatVO;
import com.locallife.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    private final StatsService statsService;

    public AdminStatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/overview")
    public Result<StatsOverviewVO> overview() {
        return Result.ok(statsService.overview());
    }

    @GetMapping("/categories")
    public Result<List<CategoryStatVO>> categories() {
        return Result.ok(statsService.categoryStats());
    }

    @GetMapping("/ratings")
    public Result<List<RatingStatVO>> ratings() {
        return Result.ok(statsService.ratingStats());
    }

    @GetMapping("/reviews/trend")
    public Result<List<TrendStatVO>> reviewTrend(
            @RequestParam(defaultValue = "7") int days) {
        return Result.ok(statsService.reviewTrend(days));
    }
}
