package com.uas.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uas.admin.domain.dto.LoginLogQueryDTO;
import com.uas.admin.domain.vo.LoginLogVO;

/**
 * 登录日志管理 Service 接口
 */
public interface LoginLogAdminService {

    /**
     * 分页查询登录日志
     *
     * @param queryDTO 查询条件
     * @return 登录日志分页列表
     */
    Page<LoginLogVO> listPage(LoginLogQueryDTO queryDTO);
}
