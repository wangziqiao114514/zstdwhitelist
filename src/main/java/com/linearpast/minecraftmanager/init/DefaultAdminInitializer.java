package com.linearpast.minecraftmanager.init;

import com.linearpast.minecraftmanager.entity.Operators;
import com.linearpast.minecraftmanager.repository.OperatorsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时自动初始化默认管理员账号。
 * <p>
 * 仅当 operators 表中不存在任何账号时才会创建，避免覆盖已有数据。
 * 默认账号信息可通过 application.yml / 环境变量覆盖：
 * <ul>
 *     <li>default-admin.username        (默认 admin)</li>
 *     <li>default-admin.password        (默认 admin123)</li>
 *     <li>default-admin.nickname        (默认 默认管理员)</li>
 *     <li>default-admin.role-name       (默认 超级管理员)</li>
 *     <li>default-admin.permission-level(默认 1)</li>
 * </ul>
 */
@Component
public class DefaultAdminInitializer implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(DefaultAdminInitializer.class);

	@Autowired
	private OperatorsRepository operatorsRepository;

	@Value("${default-admin.username:admin}")
	private String defaultUsername;

	@Value("${default-admin.password:admin123}")
	private String defaultPassword;

	@Value("${default-admin.nickname:默认管理员}")
	private String defaultNickname;

	@Value("${default-admin.role-name:超级管理员}")
	private String defaultRoleName;

	@Value("${default-admin.permission-level:1}")
	private Byte defaultPermissionLevel;

	@Override
	public void run(String... args) {
		if (operatorsRepository.count() > 0) {
			return;
		}
		Operators admin = new Operators();
		admin.setUsername(defaultUsername);
		admin.setPassword(defaultPassword);
		admin.setNickname(defaultNickname);
		admin.setRoleName(defaultRoleName);
		admin.setPermissionLevel(defaultPermissionLevel);
		operatorsRepository.save(admin);
		log.warn("已自动初始化默认管理员账号 [{}]，请尽快登录并修改密码！", defaultUsername);
	}
}
