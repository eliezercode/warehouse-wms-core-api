package com.warehouse.core.shared.service;

import com.warehouse.core.shared.domain.UserRole;
import com.warehouse.core.shared.internal.User;
import com.warehouse.core.shared.internal.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminDataInitializer implements ApplicationRunner {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Value("${app.admin.username:admin}")
	private String adminUsername;

	@Value("${app.admin.password:change-me-admin}")
	private String adminPassword;

	@Override
	public void run(ApplicationArguments args) {
		if (userRepository.existsByUsername(adminUsername)) {
			return;
		}
		userRepository.save(User.builder()
				.username(adminUsername.trim())
				.passwordHash(passwordEncoder.encode(adminPassword))
				.role(UserRole.ADMIN)
				.build());
		log.info("Usuario admin inicial creado: {}", adminUsername);
	}
}