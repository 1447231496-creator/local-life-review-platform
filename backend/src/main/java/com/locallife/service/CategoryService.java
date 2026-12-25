package com.locallife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.locallife.common.BusinessException;
import com.locallife.dto.CategoryRequest;
import com.locallife.entity.Category;
import com.locallife.entity.Merchant;
import com.locallife.mapper.CategoryMapper;
import com.locallife.mapper.MerchantMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final MerchantMapper merchantMapper;

    public CategoryService(CategoryMapper categoryMapper, MerchantMapper merchantMapper) {
        this.categoryMapper = categoryMapper;
        this.merchantMapper = merchantMapper;
    }

    public List<Category> listEnabled() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1);
        wrapper.orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getId);
        return categoryMapper.selectList(wrapper);
    }

    public List<Category> listAll() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSortOrder)
                .orderByAsc(Category::getId);
        return categoryMapper.selectList(wrapper);
    }

    public Category create(CategoryRequest request) {
        String name = request.getName().trim();
        Long count = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>().eq(Category::getName, name));
        if (count > 0) {
            throw new BusinessException(400, "分类名称已存在");
        }

        Category category = new Category();
        category.setName(name);
        category.setIcon(request.getIcon());
        category.setSortOrder(request.getSortOrder());
        category.setStatus(request.getStatus());
        categoryMapper.insert(category);
        return category;
    }

    public Category update(Long id, CategoryRequest request) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }

        String name = request.getName().trim();
        Long count = categoryMapper.selectCount(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getName, name)
                        .ne(Category::getId, id));
        if (count > 0) {
            throw new BusinessException(400, "分类名称已存在");
        }

        category.setName(name);
        category.setIcon(request.getIcon());
        category.setSortOrder(request.getSortOrder());
        category.setStatus(request.getStatus());
        categoryMapper.updateById(category);
        return category;
    }

    public void delete(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }

        Long merchantCount = merchantMapper.selectCount(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getCategoryId, id));
        if (merchantCount > 0) {
            throw new BusinessException(400, "该分类下已有商家，不能删除");
        }

        categoryMapper.deleteById(id);
    }
}
