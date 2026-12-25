package com.locallife.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
public class ReviewCreateRequest {

    @NotNull(message = "商家编号不能为空")
    private Long merchantId;

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分必须是 1 到 5 星")
    @Max(value = 5, message = "评分必须是 1 到 5 星")
    private Integer rating;

    @NotBlank(message = "评价内容不能为空")
    @Size(max = 1000, message = "评价内容不能超过 1000 字")
    private String content;

    @Size(max = 6, message = "最多上传 6 张评价图片")
    private List<String> imageUrls;
}

