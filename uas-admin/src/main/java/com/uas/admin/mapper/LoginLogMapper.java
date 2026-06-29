package com.uas.admin.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uas.admin.domain.vo.LoginLogVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 登录日志 Mapper 接口（管理端）
 */
@Mapper
public interface LoginLogMapper {

    /**
     * 分页查询登录日志
     *
     * @param page      分页参数
     * @param loginType 登录方式
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @return 登录日志分页列表
     */
    IPage<LoginLogVO> selectLoginLogPage(Page<?> page,
                                         @Param("loginType") String loginType,
                                         @Param("beginTime") String beginTime,
                                         @Param("endTime") String endTime);

    /**
     * 查询登录日志总数
     *
     * @param loginType 登录方式
     * @param beginTime 开始时间
     * @param endTime   结束时间
     * @return 日志总数
     */
    Long selectLoginLogCount(@Param("loginType") String loginType,
                            @Param("beginTime") String beginTime,
                            @Param("endTime") String endTime);
}
