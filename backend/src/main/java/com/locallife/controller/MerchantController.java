package com.locallife.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.locallife.common.Result;
import com.locallife.dto.MerchantQuery;
import com.locallife.entity.Merchant;
import com.locallife.service.MerchantService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/merchants")


public class MerchantController {
    private final MerchantService merchantService;

    public MerchantController(MerchantService merchantService){

        this.merchantService=merchantService;
    }

    @GetMapping
    public Result<IPage<Merchant>> list(MerchantQuery query){
        return Result.ok(merchantService.getPage(query));

    }

    @GetMapping("/{id}")
    public Result<Merchant> detail(@PathVariable("id") Long id) {
        return Result.ok(merchantService.getDetail(id));
    }
}
