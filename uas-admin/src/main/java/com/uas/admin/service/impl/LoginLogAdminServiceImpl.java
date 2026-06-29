package com.uas.admin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uas.admin.domain.dto.LoginLogQueryDTO;
import com.uas.admin.domain.vo.LoginLogVO;
import com.uas.admin.mapper.LoginLogMapper;
import com.uas.admin.service.LoginLogAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 登录日志管理 Service 实现类
 */
@Service
@RequiredArgsConstructor
public class LoginLogAdminServiceImpl implements LoginLogAdminService {

    private final LoginLogMapper loginLogMapper;

    @Override
    public Page<LoginLogVO> listPage(LoginLogQueryDTO queryDTO) {
        Page<LoginLogVO> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        
        Long total = loginLogMapper.selectLoginLogCount(
                queryDTO.getLoginType(),
                queryDTO.getBeginTime(),
                queryDTO.getEndTime()
        );
        page.setTotal(total != null ? total : 0);
        
        if (page.getTotal() > 0) {
            IPage<LoginLogVO> result = loginLogMapper.selectLoginLogPage(
                    page,
                    queryDTO.getLoginType(),
                    queryDTO.getBeginTime(),
                    queryDTO.getEndTime()
            );
            page.setRecords(result.getRecords());
        }
        
        return page;
    }
}
