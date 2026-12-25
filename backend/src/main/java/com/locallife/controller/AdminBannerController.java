package com.locallife.controller;

import com.locallife.common.Result;
import com.locallife.dto.BannerRequest;
import com.locallife.entity.Banner;
import com.locallife.service.BannerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/banners")
public class AdminBannerController {

    private final BannerService bannerService;

    public AdminBannerController(BannerService bannerService) {
        this.bannerService = bannerService;
    }

    @GetMapping
    public Result<List<Banner>> list() {
        return Result.ok(bannerService.listAll());
    }

    @PostMapping
    public Result<Banner> create(@Valid @RequestBody BannerRequest request) {
        return Result.ok(bannerService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Banner> update(@PathVariable("id") Long id,
                                 @Valid @RequestBody BannerRequest request) {
        return Result.ok(bannerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        bannerService.delete(id);
        return Result.ok();
    }
}
