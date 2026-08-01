package com.ancienttree.platform.service;

import com.ancienttree.platform.entity.SysRole;
import com.ancienttree.platform.entity.SysUser;

public interface SysUserService {

    SysUser getByUsername(String username);

    SysUser createDefaultAdminIfAbsent(SysRole adminRole, String encodedPassword);

    void updateLoginInfo(Long userId, String loginIp);
}
