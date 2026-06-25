package com.uas.auth.config;

import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sa-Token 权限/角色接口实现
 * 根据用户类型返回角色标识
 */
@Component
public class AuthStpInterfaceImpl implements StpInterface {

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 当前项目暂不涉及细粒度权限，返回空列表
        return new ArrayList<>();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<String> list = new ArrayList<>();
        // 从 Sa-Token session 中获取 userType
        Object userType = StpUtil.getSessionByLoginId(loginId).get("userType");
        if (userType != null) {
            int type = (int) userType;
            if (type == 0) {
                list.add("admin");
            } else {
                list.add("user");
            }
        }
        return list;
    }
}
