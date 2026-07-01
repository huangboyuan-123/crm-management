package com.ruiyi.controller;

import com.ruiyi.common.Result;
import com.ruiyi.dto.FollowUpDto;
import com.ruiyi.service.FollowUpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@RestController
@RequestMapping("/followup")
public class FollowUpController {

    @Autowired
    private FollowUpService followUpService;

    @RequestMapping("/getFollowUpsByPage.do")
    public Result getFollowUpsByPage(Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize) {
        return followUpService.findAll(pageNum, pageSize);
    }

    @RequestMapping("/getFollowUpsByUserId.do")
    public Result getFollowUpsByUserId(Long userId, Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize) {
        return followUpService.findByUserId(userId, pageNum, pageSize);
    }

    @PostMapping("/addFollowUp.do")
    public Result addFollowUp(@Valid FollowUpDto dto, BindingResult br, HttpSession session) {
        if (br.hasErrors()) return Result.DATA_FORMAT_ERROR;
        return followUpService.saveFollowUp(dto, session);
    }

    @PostMapping("/cutFollowUp.do")
    public Result cutFollowUp(Long id, HttpSession session) {
        return followUpService.removeFollowUp(id, session);
    }
}
