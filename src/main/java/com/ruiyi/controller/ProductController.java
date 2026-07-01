package com.ruiyi.controller;

import com.ruiyi.annotation.RequireRole;
import com.ruiyi.common.Result;
import com.ruiyi.dto.ProductDto;
import com.ruiyi.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @RequestMapping("/getProductsByPage.do")
    public Result getProductsByPage(Integer pageNum,
                                     @RequestParam(defaultValue = "10") Integer pageSize) {
        return productService.findAll(pageNum, pageSize);
    }

    @PostMapping("/addProduct.do")
    @RequireRole("1")
    public Result addProduct(@Valid ProductDto dto, BindingResult br, HttpSession session) {
        if (br.hasErrors()) return Result.DATA_FORMAT_ERROR;
        return productService.saveProduct(dto, session);
    }

    @PostMapping("/editProduct.do")
    @RequireRole("1")
    public Result editProduct(@Valid ProductDto dto, BindingResult br, HttpSession session) {
        if (br.hasErrors()) return Result.DATA_FORMAT_ERROR;
        return productService.modifyProduct(dto, session);
    }

    @PostMapping("/cutProduct.do")
    @RequireRole("1")
    public Result cutProduct(Long id, HttpSession session) {
        return productService.removeProduct(id, session);
    }
}
