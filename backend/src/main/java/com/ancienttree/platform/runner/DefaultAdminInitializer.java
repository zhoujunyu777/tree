package com.ancienttree.platform.runner;

import com.ancienttree.platform.entity.SysRole;
import com.ancienttree.platform.entity.SysUser;
import com.ancienttree.platform.service.SysRoleService;
import com.ancienttree.platform.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 初始化后台认证所需表、默认角色和默认管理员。
 */
@Slf4j
@Component
public class DefaultAdminInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;
    private final SysRoleService sysRoleService;
    private final SysUserService sysUserService;
    private final PasswordEncoder passwordEncoder;

    public DefaultAdminInitializer(JdbcTemplate jdbcTemplate,
                                   SysRoleService sysRoleService,
                                   SysUserService sysUserService,
                                   PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.sysRoleService = sysRoleService;
        this.sysUserService = sysUserService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createAuthTablesIfAbsent();
        SysRole adminRole = sysRoleService.createAdminRoleIfAbsent();
        SysUser existingAdmin = sysUserService.getByUsername("admin");
        sysUserService.createDefaultAdminIfAbsent(adminRole, passwordEncoder.encode("admin123"));
        if (existingAdmin == null) {
            log.info("默认管理员已创建：admin/admin123，请上线前修改密码");
        }
    }

    private void createAuthTablesIfAbsent() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS sys_role (
                  role_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  role_code VARCHAR(50) NOT NULL UNIQUE,
                  role_name VARCHAR(50) NOT NULL,
                  status TINYINT NOT NULL DEFAULT 1,
                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """);

        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS sys_user (
                  user_id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  username VARCHAR(50) NOT NULL UNIQUE,
                  password VARCHAR(255) NOT NULL,
                  real_name VARCHAR(50) NULL,
                  role_id BIGINT NOT NULL,
                  status TINYINT NOT NULL DEFAULT 1,
                  deleted TINYINT NOT NULL DEFAULT 0,
                  last_login_ip VARCHAR(45) NULL,
                  last_login_time TIMESTAMP NULL,
                  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  CONSTRAINT fk_sys_user_role FOREIGN KEY (role_id) REFERENCES sys_role(role_id)
                )
                """);
    }
}
