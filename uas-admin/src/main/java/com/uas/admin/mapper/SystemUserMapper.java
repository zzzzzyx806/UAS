package com.uas.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uas.admin.domain.vo.SystemUserVO;
import com.uas.auth.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户 Mapper 接口
 */
@Mapper
public interface SystemUserMapper extends BaseMapper<SysUser> {

    /**
     * 分页查询用户列表
     *
     * @param page     分页参数
     * @param username 用户名（模糊查询）
     * @param phone    手机号（模糊查询）
     * @param status   状态
     * @return 用户分页列表
     */
    IPage<SystemUserVO> selectUserPage(Page<?> page, @Param("username") String username, @Param("phone") String phone, @Param("status") Integer status);
}