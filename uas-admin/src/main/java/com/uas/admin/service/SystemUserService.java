package com.uas.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.uas.admin.domain.dto.SystemUserDTO;
import com.uas.admin.domain.dto.SystemUserQueryDTO;
import com.uas.admin.domain.vo.SystemUserVO;
import com.uas.auth.domain.entity.SysUser;

/**
 * 用户 Service 接口
 */
public interface SystemUserService extends IService<SysUser> {

    /**
     * 分页查询用户列表
     *
     * @param queryDTO 查询条件
     * @return 用户分页列表
     */
    Page<SystemUserVO> listPage(SystemUserQueryDTO queryDTO);

    /**
     * 新增用户
     *
     * @param dto 用户信息
     * @return 操作结果
     */
    boolean add(SystemUserDTO dto);

    /**
     * 修改用户
     *
     * @param dto 用户信息
     * @return 操作结果
     */
    boolean update(SystemUserDTO dto);

    /**
     * 删除用户（逻辑删除）
     *
     * @param id 用户ID
     * @return 操作结果
     */
    boolean delete(Long id);
}