package com.locallife.controller;

import com.locallife.common.Result;
import com.locallife.service.FavoriteService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.locallife.entity.Merchant;
import java.util.List;
@RestController
@RequestMapping("/api/user/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/{merchantId}")
    public Result<Void> add(@PathVariable("merchantId") Long merchantId) {
        favoriteService.add(merchantId);
        return Result.ok();
    }

    @DeleteMapping("/{merchantId}")
    public Result<Void> remove(@PathVariable("merchantId") Long merchantId) {
        favoriteService.remove(merchantId);
        return Result.ok();
    }

    @GetMapping("/{merchantId}")
    public Result<Boolean> status(@PathVariable("merchantId") Long merchantId) {
        return Result.ok(favoriteService.isFavorited(merchantId));
    }

    @GetMapping
    public Result<List<Merchant>> list() {
        return Result.ok(favoriteService.listMine());
    }
}