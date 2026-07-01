package com.ruiyi.controller;

import com.ruiyi.annotation.RequireRole;
import com.ruiyi.common.Result;
import com.ruiyi.dto.PositionDto;
import com.ruiyi.service.PositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@RestController
@RequestMapping("/position")
public class PositionController {

    @Autowired
    private PositionService positionService;

    @RequestMapping("/getPositionsByPage.do")
    public Result getPositionsByPage(Integer pageNum, Integer pageSize) {
        return positionService.findPositionsByPage(pageNum, pageSize);
    }

    @RequestMapping("/getAllPositions.do")
    public Result getAllPositions() {
        return positionService.findAllPositions();
    }

    @RequestMapping("/addPosition.do")
    @RequireRole("1")
    public Result addPosition(@Valid PositionDto positionDto, BindingResult bindingResult,
                               HttpSession session) {
        if (bindingResult.hasErrors()) {
            return Result.DATA_FORMAT_ERROR;
        }
        return positionService.savePosition(positionDto, session);
    }

    @RequestMapping("/editPosition.do")
    @RequireRole("1")
    public Result editPosition(@Valid PositionDto positionDto, BindingResult bindingResult,
                                HttpSession session) {
        if (bindingResult.hasErrors()) {
            return Result.DATA_FORMAT_ERROR;
        }
        return positionService.modifyPosition(positionDto, session);
    }

    @RequestMapping("/cutPosition.do")
    @RequireRole("1")
    public Result cutPosition(Long id, HttpSession session) {
        return positionService.removePosition(id, session);
    }
}
