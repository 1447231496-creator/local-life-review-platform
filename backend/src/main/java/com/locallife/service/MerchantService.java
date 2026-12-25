package com.locallife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.locallife.common.BusinessException;
import com.locallife.dto.MerchantAuditRequest;
import com.locallife.dto.MerchantOnlineRequest;
import com.locallife.dto.MerchantQuery;
import com.locallife.entity.Merchant;
import com.locallife.entity.MerchantImage;
import com.locallife.mapper.MerchantImageMapper;
import com.locallife.mapper.MerchantMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MerchantService {

    private final MerchantMapper merchantMapper;
    private final MerchantImageMapper merchantImageMapper;

    public MerchantService(MerchantMapper merchantMapper,
                           MerchantImageMapper merchantImageMapper) {
        this.merchantMapper = merchantMapper;
        this.merchantImageMapper = merchantImageMapper;
    }

    public IPage<Merchant> getPage(MerchantQuery query) {
        int page = (query.getPage() == null || query.getPage() < 1) ? 1 : query.getPage();
        int size = (query.getSize() == null || query.getSize() < 1) ? 10 : Math.min(query.getSize(), 100);
        Page<Merchant> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getAuditStatus, 1)
                .eq(Merchant::getOnlineStatus, 1);

        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.like(Merchant::getName, query.getKeyword().trim());
        }
        if (query.getCategoryId() != null) {
            wrapper.eq(Merchant::getCategoryId, query.getCategoryId());
        }
        if (StringUtils.hasText(query.getCity())) {
            wrapper.eq(Merchant::getCity, query.getCity().trim());
        }
        if (StringUtils.hasText(query.getDistrict())) {
            wrapper.eq(Merchant::getDistrict, query.getDistrict().trim());
        }
        if (query.getMinPrice() != null) {
            wrapper.ge(Merchant::getAvgPrice, query.getMinPrice());
        }
        if (query.getMaxPrice() != null) {
            wrapper.le(Merchant::getAvgPrice, query.getMaxPrice());
        }
        if (query.getMinRating() != null) {
            wrapper.ge(Merchant::getRating, query.getMinRating());
        }

        String sort = query.getSort();
        if ("priceAsc".equals(sort)) {
            wrapper.orderByAsc(Merchant::getAvgPrice);
        } else if ("priceDesc".equals(sort)) {
            wrapper.orderByDesc(Merchant::getAvgPrice);
        } else if ("popular".equals(sort)) {
            wrapper.orderByDesc(Merchant::getViewCount);
        } else {
            wrapper.orderByDesc(Merchant::getRating);
        }

        return merchantMapper.selectPage(pageParam, wrapper);
    }

    public Merchant getDetail(Long id) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getId, id)
                .eq(Merchant::getAuditStatus, 1)
                .eq(Merchant::getOnlineStatus, 1);

        Merchant merchant = merchantMapper.selectOne(wrapper);
        if (merchant == null) {
            throw new BusinessException(404, "商家不存在或已下架");
        }

        fillImages(merchant);
        return merchant;
    }

    public IPage<Merchant> getAdminPage(int page, int size,
                                        Integer auditStatus,
                                        Integer onlineStatus,
                                        String keyword) {
        if (page < 1) {
            page = 1;
        }
        if (size < 1) {
            size = 10;
        }
        if (size > 100) {
            size = 100;
        }

        Page<Merchant> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        if (auditStatus != null) {
            wrapper.eq(Merchant::getAuditStatus, auditStatus);
        }
        if (onlineStatus != null) {
            if (onlineStatus == 1) {
                wrapper.eq(Merchant::getAuditStatus, 1)
                        .eq(Merchant::getOnlineStatus, 1);
            } else {
                wrapper.and(w -> w.ne(Merchant::getAuditStatus, 1)
                        .or()
                        .eq(Merchant::getOnlineStatus, 0));
            }
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Merchant::getName, keyword.trim());
        }
        wrapper.orderByAsc(Merchant::getAuditStatus)
                .orderByDesc(Merchant::getCreatedAt);

        return merchantMapper.selectPage(pageParam, wrapper);
    }

    public Merchant getAdminDetail(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException(404, "商家不存在");
        }

        fillImages(merchant);
        return merchant;
    }

    public Merchant auditMerchant(Long id, MerchantAuditRequest request) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException(404, "商家不存在");
        }

        merchant.setAuditStatus(request.getStatus());
        merchant.setAuditRemark(request.getAuditRemark());
        merchant.setAuditedAt(LocalDateTime.now());
        merchant.setOnlineStatus(request.getStatus() == 1 ? 1 : 0);
        merchantMapper.updateById(merchant);

        return merchant;
    }

    public Merchant updateOnlineStatus(Long id, MerchantOnlineRequest request) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException(404, "商家不存在");
        }

        if (request.getOnlineStatus() == 1
                && !Integer.valueOf(1).equals(merchant.getAuditStatus())) {
            throw new BusinessException(400, "未通过审核的商家不能上架");
        }

        merchant.setOnlineStatus(request.getOnlineStatus());
        merchantMapper.updateById(merchant);
        return merchant;
    }

    private void fillImages(Merchant merchant) {
        List<MerchantImage> images = merchantImageMapper.selectList(
                new LambdaQueryWrapper<MerchantImage>()
                        .eq(MerchantImage::getMerchantId, merchant.getId())
                        .orderByAsc(MerchantImage::getSortOrder)
                        .orderByAsc(MerchantImage::getId));

        List<String> urls = new ArrayList<>();
        for (MerchantImage image : images) {
            urls.add(image.getUrl());
        }
        merchant.setImages(urls);
    }
}
