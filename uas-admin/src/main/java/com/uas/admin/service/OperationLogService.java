package com.uas.admin.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.uas.admin.domain.entity.OperationLog;

/**
 * 操作日志 Service 接口
 */
public interface OperationLogService extends IService<OperationLog> {

    /**
     * 分页查询操作日志
     *
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @param username 用户名（可选）
     * @param module   模块（可选）
     * @param startTime 开始时间（可选）
     * @param endTime   结束时间（可选）
     * @return 操作日志分页列表
     */
    Page<OperationLog> listPage(Integer pageNum, Integer pageSize, String username, String module, String startTime, String endTime);

    /**
     * 记录操作日志
     *
     * @param operationLog 操作日志实体
     */
    void record(OperationLog operationLog);
}
