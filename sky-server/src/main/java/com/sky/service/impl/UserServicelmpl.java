package com.sky.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service

public class UserServicelmpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WeChatProperties weChatProperties;
//    微信服务端口地址
    public static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    public User wxlogin(UserLoginDTO userLoginDTO) {
        String openid = getOpenid(userLoginDTO.getCode());
        //判断openid是否为空
        if(openid == null){
            throw new RuntimeException("微信登录失败");
        }
        User user = userMapper.selectByOpenid(openid);
        if(user == null){
            User newuser = new User();
            newuser.setOpenid(openid);
            newuser.setCreateTime(LocalDateTime.now());
            userMapper.insert(newuser);
            return newuser;
        }
        return user;
    }

    private String getOpenid(String code) {
        Map<String,String> ParamMap = new HashMap<>();
        ParamMap.put("appid" , weChatProperties.getAppid());
        ParamMap.put("secret" , weChatProperties.getSecret());
        ParamMap.put("js_code" , code);
        ParamMap.put("grant_type" , "authorization_code");
        String json = HttpClientUtil.doGet(WX_LOGIN_URL, ParamMap);
        //解析json字符串
        String openid = JSONObject.parseObject(json).getString("openid");
        return openid;
    }

}
