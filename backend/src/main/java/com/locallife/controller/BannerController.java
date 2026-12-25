package com.locallife.controller;

import com.locallife.common.Result;
import com.locallife.entity.Banner;
import com.locallife.service.BannerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/banners")
public class BannerController {

    private final BannerService bannerService;

    public BannerController(BannerService bannerService) {
        this.bannerService = bannerService;
    }

    @GetMapping
    public Result<List<Banner>> list() {
        return Result.ok(bannerService.listActive());
    }
}
