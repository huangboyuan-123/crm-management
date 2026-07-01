package com.ruiyi.service.impl;

import com.ruiyi.domain.TranVO;
import com.ruiyi.mapper.TranMapper;
import com.ruiyi.service.TranService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TranServiceImpl implements TranService {

    @Autowired
    private TranMapper tranMapper;

    @Override
    public List<TranVO> queryByStage() {
        return tranMapper.selectByStage();
    }

}
