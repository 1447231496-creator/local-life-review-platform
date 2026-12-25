package com.locallife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.locallife.common.BusinessException;
import com.locallife.dto.ReviewCreateRequest;
import com.locallife.entity.Merchant;
import com.locallife.entity.Review;
import com.locallife.entity.User;
import com.locallife.mapper.MerchantMapper;
import com.locallife.mapper.ReviewMapper;
import com.locallife.mapper.UserMapper;
import com.locallife.security.LoginUser;
import com.locallife.security.UserContext;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.locallife.dto.ReviewAuditRequest;
import java.time.LocalDateTime;

import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import com.locallife.entity.ReviewImage;
import com.locallife.mapper.ReviewImageMapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@Service
public class ReviewService {



    private final ReviewMapper reviewMapper;
    private final MerchantMapper merchantMapper;
    private final ReviewImageMapper reviewImageMapper;
    private final UserMapper userMapper;
    private void refreshMerchantRating(Long merchantId) {
        List<Review> approved = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getMerchantId, merchantId)
                .eq(Review::getStatus, 1));


        int count = approved.size();
        int sum = 0;
        for (Review review : approved) {
            sum += review.getRating();
        }

        BigDecimal average;
        if (count == 0) {
            average = BigDecimal.ZERO;
        } else {
            average = BigDecimal.valueOf(sum)
                    .divide(BigDecimal.valueOf(count), 1, RoundingMode.HALF_UP);
        }


        Merchant merchant = new Merchant();
        merchant.setId(merchantId);
        merchant.setRating(average);
        merchant.setReviewCount(count);
        merchantMapper.updateById(merchant);
    }


    @Transactional
    public Review create(ReviewCreateRequest request) {
        Long visible = merchantMapper.selectCount(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getId, request.getMerchantId())
                .eq(Merchant::getAuditStatus, 1)
                .eq(Merchant::getOnlineStatus, 1));
        if (visible == 0) {
            throw new BusinessException(404, "商家不存在或已下架");
        }

        LoginUser loginUser = UserContext.require();

        Review review = new Review();
        review.setMerchantId(request.getMerchantId());
        review.setUserId(loginUser.id());
        review.setRating(request.getRating());
        review.setContent(request.getContent().trim());
        review.setStatus(0);
        review.setLikeCount(0);
        reviewMapper.insert(review);

        List<String> savedUrls = new ArrayList<>();
        if (request.getImageUrls() != null) {
            for (String imageUrl : request.getImageUrls()) {
                if (imageUrl == null
                        || !imageUrl.startsWith("/uploads/")
                        || imageUrl.length() > 255) {
                    throw new BusinessException(400, "图片地址不合法");
                }

                ReviewImage image = new ReviewImage();
                image.setReviewId(review.getId());
                image.setUrl(imageUrl);
                reviewImageMapper.insert(image);
                savedUrls.add(imageUrl);
            }
        }

        review.setImages(savedUrls);
        return review;
    }

    public IPage<Review> getApprovedPage(Long merchantId, int page, int size) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 10;
        }
        if (size > 100) {
            size = 100;
        }

        Page<Review> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getMerchantId, merchantId)
                .eq(Review::getStatus, 1)
                .orderByDesc(Review::getCreatedAt);

        IPage<Review> result = reviewMapper.selectPage(pageParam, wrapper);
        fillImages(result.getRecords());
        fillReviewerInfo(result.getRecords());
        return result;
    }

    public IPage<Review> getMinePage(int page, int size) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 10;
        }
        if (size > 100) {
            size = 100;
        }

        LoginUser loginUser = UserContext.require();
        Page<Review> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getUserId, loginUser.id())
                .orderByDesc(Review::getCreatedAt);

        IPage<Review> result = reviewMapper.selectPage(pageParam, wrapper);
        fillImages(result.getRecords());
        fillMerchantInfo(result.getRecords());
        return result;
    }

    public IPage<Review> getAdminPage(int page, int size, Integer status) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 10;
        }
        if (size > 100) {
            size = 100;
        }

        Page<Review> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Review::getStatus, status);
        }
        wrapper.orderByAsc(Review::getStatus)
                .orderByDesc(Review::getCreatedAt);

        IPage<Review> result = reviewMapper.selectPage(pageParam, wrapper);
        fillImages(result.getRecords());
        fillReviewerInfo(result.getRecords());
        fillMerchantInfo(result.getRecords());
        return result;
    }

    @Transactional
    public Review audit(Long id, ReviewAuditRequest request) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException(404, "评价不存在");
        }

        review.setStatus(request.getStatus());
        review.setAuditRemark(request.getAuditRemark());
        review.setAuditedAt(LocalDateTime.now());
        reviewMapper.updateById(review);

        refreshMerchantRating(review.getMerchantId());

        return review;
    }

    public ReviewService(ReviewMapper reviewMapper,
                         MerchantMapper merchantMapper,
                         ReviewImageMapper reviewImageMapper,
                         UserMapper userMapper) {
        this.reviewMapper = reviewMapper;
        this.merchantMapper = merchantMapper;
        this.reviewImageMapper = reviewImageMapper;
        this.userMapper = userMapper;
    }

    private void fillImages(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return;
        }

        List<Long> reviewIds = new ArrayList<>();
        for (Review review : reviews) {
            reviewIds.add(review.getId());
        }

        List<ReviewImage> images = reviewImageMapper.selectList(
                new LambdaQueryWrapper<ReviewImage>()
                        .in(ReviewImage::getReviewId, reviewIds)
                        .orderByAsc(ReviewImage::getId));

        Map<Long, List<String>> imageMap = new HashMap<>();
        for (ReviewImage image : images) {
            List<String> urls = imageMap.get(image.getReviewId());
            if (urls == null) {
                urls = new ArrayList<>();
                imageMap.put(image.getReviewId(), urls);
            }
            urls.add(image.getUrl());
        }

        for (Review review : reviews) {
            List<String> urls = imageMap.get(review.getId());
            review.setImages(urls == null ? List.of() : urls);
        }
    }

    private void fillReviewerInfo(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return;
        }

        Set<Long> userIds = new LinkedHashSet<>();
        for (Review review : reviews) {
            if (review.getUserId() != null) {
                userIds.add(review.getUserId());
            }
        }
        if (userIds.isEmpty()) {
            return;
        }

        List<User> users = userMapper.selectBatchIds(userIds);
        Map<Long, User> userMap = new HashMap<>();
        for (User user : users) {
            userMap.put(user.getId(), user);
        }

        for (Review review : reviews) {
            User user = userMap.get(review.getUserId());
            if (user != null) {
                review.setNickname(user.getNickname());
                review.setAvatar(user.getAvatar());
            }
        }
    }

    private void fillMerchantInfo(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return;
        }

        Set<Long> merchantIds = new LinkedHashSet<>();
        for (Review review : reviews) {
            if (review.getMerchantId() != null) {
                merchantIds.add(review.getMerchantId());
            }
        }
        if (merchantIds.isEmpty()) {
            return;
        }

        List<Merchant> merchants = merchantMapper.selectBatchIds(merchantIds);
        Map<Long, Merchant> merchantMap = new HashMap<>();
        for (Merchant merchant : merchants) {
            merchantMap.put(merchant.getId(), merchant);
        }

        for (Review review : reviews) {
            Merchant merchant = merchantMap.get(review.getMerchantId());
            if (merchant != null) {
                review.setMerchantName(merchant.getName());
                review.setMerchantCoverImage(merchant.getCoverImage());
            }
        }
    }
}