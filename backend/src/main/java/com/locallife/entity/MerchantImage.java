package com.locallife.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("merchant_images")
public class MerchantImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long merchantId;
    private String url;
    private Integer sortOrder;
    private LocalDateTime createdAt;
}