package com.uas.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.uas.admin.domain.dto.UasAppDTO;
import com.uas.admin.domain.dto.UasAppQueryDTO;
import com.uas.admin.domain.entity.UasApp;
import com.uas.admin.domain.vo.UasAppCreateVO;
import com.uas.admin.domain.vo.UasAppVO;

/**
 * 应用 Service 接口
 */
public interface UasAppService extends IService<UasApp> {

    /**
     * 分页查询应用列表
     */
    Page<UasAppVO> listPage(UasAppQueryDTO queryDTO);

    /**
     * 新增应用
     *
     * @param dto 应用信息
     * @return 创建结果（含完整的 app_secret）
     */
    UasAppCreateVO add(UasAppDTO dto);

    /**
     * 修改应用
     */
    boolean update(UasAppDTO dto);

    /**
     * 删除应用
     */
    boolean delete(Long id);
}
