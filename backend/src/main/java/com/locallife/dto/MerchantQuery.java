package com.locallife.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MerchantQuery {
    private Integer page=1;
    private Integer size=10;

    private String keyword;
    private Long categoryId;
    private String city;
    private String district;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private BigDecimal minRating;
    private String sort;
}
