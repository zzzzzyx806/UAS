package com.uas.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uas.admin.domain.entity.UasApp;
import com.uas.admin.domain.vo.UasAppVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 应用 Mapper 接口
 */
@Mapper
public interface UasAppMapper extends BaseMapper<UasApp> {

    /**
     * 分页查询应用列表
     */
    IPage<UasAppVO> selectAppPage(Page<?> page,
                                  @Param("appName") String appName,
                                  @Param("status") Integer status);
}
