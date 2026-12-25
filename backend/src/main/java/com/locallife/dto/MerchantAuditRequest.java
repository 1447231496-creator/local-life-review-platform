package com.locallife.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MerchantAuditRequest {

    @NotNull(message = "审核结果不能为空")
    @Min(value = 1, message = "审核结果只能是 1 或 2")
    @Max(value = 2, message = "审核结果只能是 1 或 2")
    private Integer status;

    @Size(max = 255, message = "审核备注不能超过 255 字")
    private String auditRemark;
}
