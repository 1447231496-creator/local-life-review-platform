package com.locallife.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StatsOverviewVO {
    private long userCount;
    private long merchantCount;
    private long onlineMerchantCount;
    private long pendingMerchantCount;
    private long reviewCount;
    private long pendingReviewCount;
    private long favoriteCount;
    private long likeCount;
    private long categoryCount;
    private long bannerCount;
    private long totalViews;
}
