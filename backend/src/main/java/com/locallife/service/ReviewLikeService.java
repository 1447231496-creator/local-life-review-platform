package com.locallife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.locallife.common.BusinessException;
import com.locallife.entity.Review;
import com.locallife.entity.ReviewLike;
import com.locallife.mapper.ReviewLikeMapper;
import com.locallife.mapper.ReviewMapper;
import com.locallife.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewLikeService {

    private final ReviewLikeMapper reviewLikeMapper;
    private final ReviewMapper reviewMapper;

    public ReviewLikeService(ReviewLikeMapper reviewLikeMapper, ReviewMapper reviewMapper) {
        this.reviewLikeMapper = reviewLikeMapper;
        this.reviewMapper = reviewMapper;
    }

    @Transactional
    public void like(Long reviewId) {
        Long userId = UserContext.require().id();

        Long approved = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getId, reviewId)
                .eq(Review::getStatus, 1));
        if (approved == 0) {
            throw new BusinessException(404, "评价不存在或未通过审核");
        }

        Long exists = reviewLikeMapper.selectCount(new LambdaQueryWrapper<ReviewLike>()
                .eq(ReviewLike::getReviewId, reviewId)
                .eq(ReviewLike::getUserId, userId));
        if (exists > 0) {
            throw new BusinessException(400, "已经点过赞");
        }

        ReviewLike like = new ReviewLike();
        like.setReviewId(reviewId);
        like.setUserId(userId);
        reviewLikeMapper.insert(like);

        refreshLikeCount(reviewId);
    }

    @Transactional
    public void unlike(Long reviewId) {
        Long userId = UserContext.require().id();

        reviewLikeMapper.delete(new LambdaQueryWrapper<ReviewLike>()
                .eq(ReviewLike::getReviewId, reviewId)
                .eq(ReviewLike::getUserId, userId));

        refreshLikeCount(reviewId);
    }

    public boolean isLiked(Long reviewId) {
        Long userId = UserContext.require().id();

        return reviewLikeMapper.selectCount(new LambdaQueryWrapper<ReviewLike>()
                .eq(ReviewLike::getReviewId, reviewId)
                .eq(ReviewLike::getUserId, userId)) > 0;
    }

    private void refreshLikeCount(Long reviewId) {
        Long count = reviewLikeMapper.selectCount(new LambdaQueryWrapper<ReviewLike>()
                .eq(ReviewLike::getReviewId, reviewId));

        Review review = new Review();
        review.setId(reviewId);
        review.setLikeCount(count.intValue());
        reviewMapper.updateById(review);
    }
}