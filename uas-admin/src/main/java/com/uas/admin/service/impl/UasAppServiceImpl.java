package com.uas.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.uas.admin.domain.dto.UasAppDTO;
import com.uas.admin.domain.dto.UasAppQueryDTO;
import com.uas.admin.domain.entity.UasApp;
import com.uas.admin.domain.vo.UasAppCreateVO;
import com.uas.admin.domain.vo.UasAppVO;
import com.uas.admin.mapper.UasAppMapper;
import com.uas.admin.service.UasAppService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.UUID;

/**
 * 应用 Service 实现类
 */
@Service
public class UasAppServiceImpl extends ServiceImpl<UasAppMapper, UasApp> implements UasAppService {

    @Override
    public Page<UasAppVO> listPage(UasAppQueryDTO queryDTO) {
        Page<UasAppVO> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        IPage<UasAppVO> result = baseMapper.selectAppPage(page, queryDTO.getAppName(), queryDTO.getStatus());
        // 脱敏处理 app_secret
        result.getRecords().forEach(vo -> {
            if (StringUtils.hasText(vo.getAppSecret())) {
                vo.setAppSecret(maskSecret(vo.getAppSecret()));
            }
        });
        return (Page<UasAppVO>) result;
    }

    @Override
    public UasAppCreateVO add(UasAppDTO dto) {
        // 检查应用名是否已存在
        if (existsByAppName(dto.getAppName())) {
            throw new RuntimeException("应用名已存在");
        }

        UasApp app = new UasApp();
        BeanUtils.copyProperties(dto, app);
        // 自动生成 app_key 和 app_secret
        app.setAppKey(UUID.randomUUID().toString().replace("-", ""));
        String rawSecret = "sk_" + UUID.randomUUID().toString().replace("-", "");
        app.setAppSecret(rawSecret);
        app.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        save(app);

        // 返回包含完整 secret 的创建结果
        UasAppCreateVO createVO = new UasAppCreateVO();
        BeanUtils.copyProperties(app, createVO);
        return createVO;
    }

    @Override
    public boolean update(UasAppDTO dto) {
        if (dto.getId() == null) {
            throw new RuntimeException("应用ID不能为空");
        }

        UasApp app = getById(dto.getId());
        if (app == null) {
            throw new RuntimeException("应用不存在");
        }

        // 如果修改了应用名，检查是否与其他应用重复
        if (StringUtils.hasText(dto.getAppName()) && !dto.getAppName().equals(app.getAppName())) {
            if (existsByAppName(dto.getAppName())) {
                throw new RuntimeException("应用名已存在");
            }
            app.setAppName(dto.getAppName());
        }

        if (StringUtils.hasText(dto.getCallbackUrl())) {
            app.setCallbackUrl(dto.getCallbackUrl());
        }
        if (dto.getStatus() != null) {
            app.setStatus(dto.getStatus());
        }
        if (StringUtils.hasText(dto.getRemark())) {
            app.setRemark(dto.getRemark());
        }

        return updateById(app);
    }

    @Override
    public boolean delete(Long id) {
        return removeById(id);
    }

    /**
     * 检查应用名是否存在
     */
    private boolean existsByAppName(String appName) {
        LambdaQueryWrapper<UasApp> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UasApp::getAppName, appName);
        return count(wrapper) > 0;
    }

    /**
     * 脱敏 app_secret，格式如 sk_****abcd
     */
    private String maskSecret(String secret) {
        if (!StringUtils.hasText(secret)) {
            return secret;
        }
        int len = secret.length();
        if (len <= 6) {
            return secret.substring(0, 1) + "****";
        }
        return secret.substring(0, 3) + "****" + secret.substring(len - 4);
    }
}
