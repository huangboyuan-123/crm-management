package com.ruiyi.controller;

import com.ruiyi.annotation.RequireRole;
import com.ruiyi.common.Result;
import com.ruiyi.dto.TagDto;
import com.ruiyi.service.TagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@RestController
@RequestMapping("/tag")
public class TagController {

    @Autowired
    private TagService tagService;

    @RequestMapping("/getTagsByPage.do")
    public Result getTagsByPage(Integer pageNum, Integer pageSize) {
        return tagService.findAll(pageNum, pageSize);
    }

    @RequestMapping("/addTag.do")
    @RequireRole("1")
    public Result addTag(@Valid TagDto tagDto, BindingResult bindingResult,
                          HttpSession session) {
        if (bindingResult.hasErrors()) {
            return Result.DATA_FORMAT_ERROR;
        }
        return tagService.saveTag(tagDto, session);
    }

    @RequestMapping("/editTag.do")
    @RequireRole("1")
    public Result editTag(@Valid TagDto tagDto, BindingResult bindingResult,
                           HttpSession session) {
        if (bindingResult.hasErrors()) {
            return Result.DATA_FORMAT_ERROR;
        }
        return tagService.modifyTag(tagDto, session);
    }

    @RequestMapping("/cutTag.do")
    @RequireRole("1")
    public Result cutTag(Long id, HttpSession session) {
        return tagService.removeTag(id, session);
    }
}
