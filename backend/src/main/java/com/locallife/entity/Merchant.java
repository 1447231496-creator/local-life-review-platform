package com.locallife.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableField;
import java.util.List;
@Data
@TableName("merchants")
public class Merchant {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long ownerUserId;
    private Long categoryId;
    private String name;
    private String description;
    private String contactPhone;
    private String address;
    private String city;
    private String district;
    private String businessHours;
    private BigDecimal avgPrice;
    private String coverImage;
    private Integer auditStatus;
    private String auditRemark;
    private LocalDateTime auditedAt;
    private Integer onlineStatus;
    private BigDecimal rating;
    private Integer reviewCount;
    private Integer viewCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private List<String> images;
}
