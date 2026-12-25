package com.locallife.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.locallife.common.Result;
import com.locallife.dto.MerchantAuditRequest;
import com.locallife.dto.MerchantOnlineRequest;
import com.locallife.entity.Merchant;
import com.locallife.service.MerchantService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/merchants")
public class AdminMerchantController {

    private final MerchantService merchantService;

    public AdminMerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }

    @GetMapping
    public Result<IPage<Merchant>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer auditStatus,
            @RequestParam(required = false) Integer onlineStatus,
            @RequestParam(required = false) String keyword) {
        return Result.ok(merchantService.getAdminPage(
                page, size, auditStatus, onlineStatus, keyword));
    }

    @GetMapping("/{id}")
    public Result<Merchant> detail(@PathVariable("id") Long id) {
        return Result.ok(merchantService.getAdminDetail(id));
    }

    @PutMapping("/{id}/audit")
    public Result<Merchant> audit(@PathVariable("id") Long id,
                                  @Valid @RequestBody MerchantAuditRequest request) {
        return Result.ok(merchantService.auditMerchant(id, request));
    }

    @PutMapping("/{id}/online")
    public Result<Merchant> online(@PathVariable("id") Long id,
                                   @Valid @RequestBody MerchantOnlineRequest request) {
        return Result.ok(merchantService.updateOnlineStatus(id, request));
    }
}
