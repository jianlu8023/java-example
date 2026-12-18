package com.github.jianlu8023.mybatisplusbatchexample.web.controller;

import com.baomidou.mybatisplus.core.conditions.query.*;
import com.github.jianlu8023.mybatisplusbatchexample.web.entity.*;
import com.github.jianlu8023.mybatisplusbatchexample.web.mapper.*;
import com.github.jianlu8023.mybatisplusbatchexample.web.service.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class BasicController {

    private UserInfoService userInfoService;

    private UserInfoMapper userInfoMapper;

    @Autowired
    public void setUserInfoService(UserInfoService userInfoService) {
        this.userInfoService = userInfoService;
    }

    @Autowired
    public void setUserInfoMapper(UserInfoMapper userInfoMapper) {
        this.userInfoMapper = userInfoMapper;
    }

    /**
     * 按自定义规则（user_sfz 存在则更新，不存在则插入）批量保存
     */
    @RequestMapping("/insertBatch")
    public Object insertBatch() {
        List<UserInfo> insert = UserInfo.createTestData(10);
        userInfoService.saveOrUpdateBatch(insert,
                (entity) -> new LambdaQueryWrapper<UserInfo>()
                        .eq(UserInfo::getUser_sfz, entity.getUser_sfz()));
        return Collections.singletonMap("inserted", insert.size());
    }

    /**
     * 通过 InsertBatchSomeColumn 注入方法批量插入
     */
    @RequestMapping("/insertBatchByMapper")
    public Object insertBatchByMapper() {
        List<UserInfo> insert = UserInfo.createTestData(10);
        userInfoMapper.insertBatchSomeColumn(insert);
        return Collections.singletonMap("inserted", insert.size());
    }
}