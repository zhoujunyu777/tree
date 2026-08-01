package com.ancienttree.platform.service.impl;

import com.ancienttree.platform.entity.SysRole;
import com.ancienttree.platform.mapper.SysRoleMapper;
import com.ancienttree.platform.service.SysRoleService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SysRoleServiceImpl implements SysRoleService {

    private static final String ADMIN_ROLE_CODE = "ADMIN";

    private final SysRoleMapper sysRoleMapper;

    public SysRoleServiceImpl(SysRoleMapper sysRoleMapper) {
        this.sysRoleMapper = sysRoleMapper;
    }

    @Override
    public SysRole getByRoleCode(String roleCode) {
        return sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, roleCode)
                .last("LIMIT 1"));
    }

    @Override
    public SysRole createAdminRoleIfAbsent() {
        SysRole existing = getByRoleCode(ADMIN_ROLE_CODE);
        if (existing != null) {
            return existing;
        }

        LocalDateTime now = LocalDateTime.now();
        SysRole role = new SysRole();
        role.setRoleCode(ADMIN_ROLE_CODE);
        role.setRoleName("系统管理员");
        role.setStatus(1);
        role.setCreatedAt(now);
        role.setUpdatedAt(now);
        sysRoleMapper.insert(role);
        return role;
    }
}
