package com.uas.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.uas.admin.domain.dto.SystemUserDTO;
import com.uas.admin.domain.dto.SystemUserQueryDTO;
import com.uas.admin.domain.vo.SystemUserVO;
import com.uas.admin.mapper.SystemUserMapper;
import com.uas.admin.service.SystemUserService;
import com.uas.auth.domain.entity.SysUser;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 用户 Service 实现类
 */
@Service
@RequiredArgsConstructor
public class SystemUserServiceImpl extends ServiceImpl<SystemUserMapper, SysUser> implements SystemUserService {

    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public Page<SystemUserVO> listPage(SystemUserQueryDTO queryDTO) {
        Page<SystemUserVO> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        IPage<SystemUserVO> result = baseMapper.selectUserPage(page, queryDTO.getUsername(), queryDTO.getPhone(), queryDTO.getStatus());
        return (Page<SystemUserVO>) result;
    }

    @Override
    public boolean add(SystemUserDTO dto) {
        // 检查用户名是否已存在
        if (existsUsername(dto.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setUserType(dto.getUserType() != null ? dto.getUserType() : 1);
        user.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);

        return save(user);
    }

    @Override
    public boolean update(SystemUserDTO dto) {
        if (dto.getId() == null) {
            throw new RuntimeException("用户ID不能为空");
        }

        SysUser user = getById(dto.getId());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 如果修改了用户名，检查是否与其他用户重复
        if (StringUtils.hasText(dto.getUsername()) && !dto.getUsername().equals(user.getUsername())) {
            if (existsUsername(dto.getUsername())) {
                throw new RuntimeException("用户名已存在");
            }
            user.setUsername(dto.getUsername());
        }

        // 如果传了新密码，则更新密码
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        if (StringUtils.hasText(dto.getNickname())) {
            user.setNickname(dto.getNickname());
        }
        if (StringUtils.hasText(dto.getPhone())) {
            user.setPhone(dto.getPhone());
        }
        if (StringUtils.hasText(dto.getEmail())) {
            user.setEmail(dto.getEmail());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }

        return updateById(user);
    }

    @Override
    public boolean delete(Long id) {
        return removeById(id);
    }

    /**
     * 检查用户名是否存在
     */
    private boolean existsUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return count(wrapper) > 0;
    }

    /**
     * 初始化修复已有数据的创建时间
     */
    @PostConstruct
    public void initFixCreateTime() {
        LambdaUpdateWrapper<SysUser> wrapper = new LambdaUpdateWrapper<>();
        wrapper.isNull(SysUser::getCreateTime)
                .set(SysUser::getCreateTime, LocalDateTime.now())
                .set(SysUser::getUpdateTime, LocalDateTime.now());
        update(wrapper);
    }
}