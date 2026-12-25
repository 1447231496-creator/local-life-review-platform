package com.locallife.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableField;
import java.util.List;
import java.time.LocalDateTime;

@Data
@TableName("reviews")
public class Review {
    @TableField(exist = false)
    private List<String> images;

    @TableField(exist = false)
    private String nickname;

    @TableField(exist = false)
    private String avatar;

    @TableField(exist = false)
    private String merchantName;

    @TableField(exist = false)
    private String merchantCoverImage;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long merchantId;
    private Long userId;
    private Integer rating;
    private String content;
    private Integer status;
    private Integer likeCount;
    private String replyContent;
    private LocalDateTime replyAt;
    private String auditRemark;
    private LocalDateTime auditedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}