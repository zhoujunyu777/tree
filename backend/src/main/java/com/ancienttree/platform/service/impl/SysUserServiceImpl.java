package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.entity.SysRole;
import com.ancienttree.platform.entity.SysUser;
import com.ancienttree.platform.mapper.SysUserMapper;
import com.ancienttree.platform.service.SysUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper sysUserMapper;

    public SysUserServiceImpl(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public SysUser getByUsername(String username) {
        return sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .last("LIMIT 1"));
    }

    @Override
    public SysUser createDefaultAdminIfAbsent(SysRole adminRole, String encodedPassword) {
        SysUser existing = getByUsername("admin");
        if (existing != null) {
            return existing;
        }

        LocalDateTime now = LocalDateTime.now();
        SysUser user = new SysUser();
        user.setUsername("admin");
        user.setPassword(encodedPassword);
        user.setRealName("系统管理员");
        user.setRoleId(adminRole.getRoleId());
        user.setStatus(1);
        user.setDeleted(0);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        sysUserMapper.insert(user);
        return user;
    }

    @Override
    public void updateLoginInfo(Long userId, String loginIp) {
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getUserId, userId)
                .set(SysUser::getLastLoginIp, loginIp)
                .set(SysUser::getLastLoginTime, LocalDateTime.now())
                .set(SysUser::getUpdatedAt, LocalDateTime.now()));
    }
}
