package com.ancienttree.platform.service;

import com.ancienttree.platform.entity.SysRole;

public interface SysRoleService {

    SysRole getByRoleCode(String roleCode);

    SysRole createAdminRoleIfAbsent();
}
