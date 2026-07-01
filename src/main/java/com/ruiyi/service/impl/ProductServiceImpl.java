package com.ruiyi.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruiyi.common.Constants;
import com.ruiyi.common.Result;
import com.ruiyi.domain.Product;
import com.ruiyi.dto.ProductDto;
import com.ruiyi.mapper.ProductMapper;
import com.ruiyi.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpSession;
import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public Result findAll(Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.selectAll();
        PageInfo<Product> pageInfo = new PageInfo<>(list);
        Result result = new Result();
        result.setData(pageInfo.getList());
        result.setTotal(pageInfo.getTotal());
        return result;
    }

    @Override
    public Result saveProduct(ProductDto dto, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "只有超级管理员才能添加产品");
        }
        int n = productMapper.selectByName(dto.getName());
        if (n > 0) {
            return new Result(-1, "该产品已存在");
        }
        Product p = new Product();
        p.setName(dto.getName());
        p.setCategory(dto.getCategory());
        p.setPrice(dto.getPrice());
        p.setStock(dto.getStock() == null ? 0 : dto.getStock());
        p.setDescription(dto.getDescription());
        int i = productMapper.insert(p);
        if (i == 0) return new Result(-1, "添加失败");
        return new Result();
    }

    @Override
    public Result modifyProduct(ProductDto dto, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "只有超级管理员才能修改产品");
        }
        Product p = new Product();
        p.setId(dto.getId());
        p.setName(dto.getName());
        p.setCategory(dto.getCategory());
        p.setPrice(dto.getPrice());
        p.setStock(dto.getStock());
        p.setDescription(dto.getDescription());
        int i = productMapper.update(p);
        if (i == 0) return new Result(-1, "修改失败");
        return new Result();
    }

    @Override
    public Result removeProduct(Long id, HttpSession session) {
        String role = session.getAttribute(Constants.ROLE_SESSION_KEY) + "";
        if (!"1".equals(role)) {
            return new Result(-1, "只有超级管理员才能删除产品");
        }
        int i = productMapper.delete(id);
        if (i == 0) return new Result(-1, "删除失败");
        return new Result();
    }
}
