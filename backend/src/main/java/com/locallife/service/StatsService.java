package com.locallife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.locallife.dto.CategoryStatVO;
import com.locallife.dto.RatingStatVO;
import com.locallife.dto.StatsOverviewVO;
import com.locallife.dto.TrendStatVO;
import com.locallife.entity.Banner;
import com.locallife.entity.Category;
import com.locallife.entity.Favorite;
import com.locallife.entity.Merchant;
import com.locallife.entity.Review;
import com.locallife.entity.ReviewLike;
import com.locallife.entity.User;
import com.locallife.mapper.BannerMapper;
import com.locallife.mapper.CategoryMapper;
import com.locallife.mapper.FavoriteMapper;
import com.locallife.mapper.MerchantMapper;
import com.locallife.mapper.ReviewLikeMapper;
import com.locallife.mapper.ReviewMapper;
import com.locallife.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final ReviewMapper reviewMapper;
    private final FavoriteMapper favoriteMapper;
    private final ReviewLikeMapper reviewLikeMapper;
    private final CategoryMapper categoryMapper;
    private final BannerMapper bannerMapper;

    public StatsService(UserMapper userMapper,
                        MerchantMapper merchantMapper,
                        ReviewMapper reviewMapper,
                        FavoriteMapper favoriteMapper,
                        ReviewLikeMapper reviewLikeMapper,
                        CategoryMapper categoryMapper,
                        BannerMapper bannerMapper) {
        this.userMapper = userMapper;
        this.merchantMapper = merchantMapper;
        this.reviewMapper = reviewMapper;
        this.favoriteMapper = favoriteMapper;
        this.reviewLikeMapper = reviewLikeMapper;
        this.categoryMapper = categoryMapper;
        this.bannerMapper = bannerMapper;
    }

    public StatsOverviewVO overview() {
        List<Merchant> merchants = merchantMapper.selectList(
                new LambdaQueryWrapper<Merchant>());
        long onlineMerchantCount = 0;
        long pendingMerchantCount = 0;
        long totalViews = 0;
        for (Merchant merchant : merchants) {
            if (Integer.valueOf(1).equals(merchant.getAuditStatus())
                    && Integer.valueOf(1).equals(merchant.getOnlineStatus())) {
                onlineMerchantCount++;
            }
            if (Integer.valueOf(0).equals(merchant.getAuditStatus())) {
                pendingMerchantCount++;
            }
            if (merchant.getViewCount() != null) {
                totalViews += merchant.getViewCount();
            }
        }

        long userCount = userMapper.selectCount(new LambdaQueryWrapper<User>());
        long reviewCount = reviewMapper.selectCount(new LambdaQueryWrapper<Review>());
        long pendingReviewCount = reviewMapper.selectCount(
                new LambdaQueryWrapper<Review>().eq(Review::getStatus, 0));
        long favoriteCount = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>());
        long likeCount = reviewLikeMapper.selectCount(new LambdaQueryWrapper<ReviewLike>());
        long categoryCount = categoryMapper.selectCount(new LambdaQueryWrapper<Category>());
        long bannerCount = bannerMapper.selectCount(new LambdaQueryWrapper<Banner>());

        return StatsOverviewVO.builder()
                .userCount(userCount)
                .merchantCount(merchants.size())
                .onlineMerchantCount(onlineMerchantCount)
                .pendingMerchantCount(pendingMerchantCount)
                .reviewCount(reviewCount)
                .pendingReviewCount(pendingReviewCount)
                .favoriteCount(favoriteCount)
                .likeCount(likeCount)
                .categoryCount(categoryCount)
                .bannerCount(bannerCount)
                .totalViews(totalViews)
                .build();
    }

    public List<CategoryStatVO> categoryStats() {
        List<Category> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getSortOrder)
                        .orderByAsc(Category::getId));

        List<Merchant> merchants = merchantMapper.selectList(
                new LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getAuditStatus, 1)
                        .eq(Merchant::getOnlineStatus, 1));

        Map<Long, Long> counts = new HashMap<>();
        for (Merchant merchant : merchants) {
            counts.merge(merchant.getCategoryId(), 1L, Long::sum);
        }

        List<CategoryStatVO> result = new ArrayList<>();
        for (Category category : categories) {
            result.add(new CategoryStatVO(
                    category.getId(),
                    category.getName(),
                    counts.getOrDefault(category.getId(), 0L)));
        }
        return result;
    }

    public List<RatingStatVO> ratingStats() {
        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>().eq(Review::getStatus, 1));

        long[] counts = new long[6];
        for (Review review : reviews) {
            Integer rating = review.getRating();
            if (rating != null && rating >= 1 && rating <= 5) {
                counts[rating]++;
            }
        }

        List<RatingStatVO> result = new ArrayList<>();
        for (int rating = 1; rating <= 5; rating++) {
            result.add(new RatingStatVO(rating, counts[rating]));
        }
        return result;
    }

    public List<TrendStatVO> reviewTrend(int days) {
        if (days < 1) {
            days = 7;
        }
        if (days > 90) {
            days = 90;
        }

        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(days - 1L);

        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .ge(Review::getCreatedAt, start.atStartOfDay()));

        Map<LocalDate, Long> counts = new HashMap<>();
        for (Review review : reviews) {
            if (review.getCreatedAt() != null) {
                counts.merge(review.getCreatedAt().toLocalDate(), 1L, Long::sum);
            }
        }

        List<TrendStatVO> result = new ArrayList<>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            result.add(new TrendStatVO(
                    date.toString(),
                    counts.getOrDefault(date, 0L)));
        }
        return result;
    }
}
