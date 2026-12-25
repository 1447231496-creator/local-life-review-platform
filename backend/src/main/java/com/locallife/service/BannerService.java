package com.locallife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.locallife.common.BusinessException;
import com.locallife.dto.BannerRequest;
import com.locallife.entity.Banner;
import com.locallife.mapper.BannerMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class BannerService {

    private final BannerMapper bannerMapper;

    public BannerService(BannerMapper bannerMapper) {
        this.bannerMapper = bannerMapper;
    }

    public List<Banner> listActive() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Banner::getStatus, 1)
                .orderByAsc(Banner::getSortOrder)
                .orderByAsc(Banner::getId);
        return bannerMapper.selectList(wrapper);
    }

    public List<Banner> listAll() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Banner::getSortOrder)
                .orderByAsc(Banner::getId);
        return bannerMapper.selectList(wrapper);
    }

    public Banner create(BannerRequest request) {
        Banner banner = new Banner();
        apply(banner, request);
        bannerMapper.insert(banner);
        return banner;
    }

    public Banner update(Long id, BannerRequest request) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(404, "轮播图不存在");
        }
        apply(banner, request);
        bannerMapper.updateById(banner);
        return banner;
    }

    public void delete(Long id) {
        Banner banner = bannerMapper.selectById(id);
        if (banner == null) {
            throw new BusinessException(404, "轮播图不存在");
        }
        bannerMapper.deleteById(id);
    }

    private void apply(Banner banner, BannerRequest request) {
        String imageUrl = request.getImageUrl() == null ? null : request.getImageUrl().trim();
        if (imageUrl == null || !imageUrl.startsWith("/uploads/") || imageUrl.length() > 255) {
            throw new BusinessException(400, "轮播图图片地址不合法");
        }

        banner.setTitle(request.getTitle().trim());
        banner.setImageUrl(imageUrl);
        banner.setLinkUrl(StringUtils.hasText(request.getLinkUrl())
                ? request.getLinkUrl().trim() : null);
        banner.setSortOrder(request.getSortOrder());
        banner.setStatus(request.getStatus());
    }
}
