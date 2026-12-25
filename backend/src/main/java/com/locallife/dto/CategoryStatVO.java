package com.locallife.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryStatVO {
    private Long categoryId;
    private String categoryName;
    private long merchantCount;
}
