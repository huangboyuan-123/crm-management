package com.ruiyi.service;

import com.ruiyi.common.Result;
import com.ruiyi.dto.ProductDto;

import javax.servlet.http.HttpSession;

public interface ProductService {
    Result findAll(Integer pageNum, Integer pageSize);
    Result saveProduct(ProductDto dto, HttpSession session);
    Result modifyProduct(ProductDto dto, HttpSession session);
    Result removeProduct(Long id, HttpSession session);
}
