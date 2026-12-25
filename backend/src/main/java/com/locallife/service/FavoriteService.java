package com.locallife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.locallife.common.BusinessException;
import com.locallife.entity.Favorite;
import com.locallife.entity.Merchant;
import com.locallife.mapper.FavoriteMapper;
import com.locallife.mapper.MerchantMapper;
import com.locallife.security.UserContext;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final MerchantMapper merchantMapper;

    public FavoriteService(FavoriteMapper favoriteMapper, MerchantMapper merchantMapper) {
        this.favoriteMapper = favoriteMapper;
        this.merchantMapper = merchantMapper;
    }

    public void add(Long merchantId) {
        Long userId = UserContext.require().id();

        Long visible = merchantMapper.selectCount(new LambdaQueryWrapper<Merchant>()
                .eq(Merchant::getId, merchantId)
                .eq(Merchant::getAuditStatus, 1)
                .eq(Merchant::getOnlineStatus, 1));
        if (visible == 0) {
            throw new BusinessException(404, "商家不存在或已下架");
        }

        Long exists = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getMerchantId, merchantId));
        if (exists > 0) {
            throw new BusinessException(400, "已经收藏过该商家");
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setMerchantId(merchantId);
        favoriteMapper.insert(favorite);
    }

    public void remove(Long merchantId) {
        Long userId = UserContext.require().id();

        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getMerchantId, merchantId));
    }

    public boolean isFavorited(Long merchantId) {
        Long userId = UserContext.require().id();

        return favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getMerchantId, merchantId)) > 0;
    }
    public List<Merchant> listMine() {
        Long userId = UserContext.require().id();

        List<Favorite> favorites = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreatedAt));

        if (favorites.isEmpty()) {
            return List.of();
        }

        List<Long> merchantIds = new ArrayList<>();
        for (Favorite favorite : favorites) {
            merchantIds.add(favorite.getMerchantId());
        }

        List<Merchant> merchants = merchantMapper.selectList(new LambdaQueryWrapper<Merchant>()
                .in(Merchant::getId, merchantIds)
                .eq(Merchant::getAuditStatus, 1)
                .eq(Merchant::getOnlineStatus, 1));

        Map<Long, Merchant> merchantMap = new HashMap<>();
        for (Merchant merchant : merchants) {
            merchantMap.put(merchant.getId(), merchant);
        }

        List<Merchant> result = new ArrayList<>();
        for (Favorite favorite : favorites) {
            Merchant merchant = merchantMap.get(favorite.getMerchantId());
            if (merchant != null) {
                result.add(merchant);
            }
        }

        return result;
    }
}