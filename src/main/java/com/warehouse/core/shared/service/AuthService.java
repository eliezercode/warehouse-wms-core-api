package com.warehouse.core.shared.service;

import com.warehouse.core.shared.internal.User;
import com.warehouse.core.shared.internal.UserRepository;
import com.warehouse.core.shared.security.JwtService;
import com.warehouse.core.shared.web.AuthController.AuthResponse;
import com.warehouse.core.shared.web.AuthController.LoginRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final JwtService jwtService;
	private final PasswordEncoder passwordEncoder;

	public AuthResponse login(LoginRequest request) {
		User user = userRepository.findByUsername(request.username())
				.orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas"));
		if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
			throw new BadCredentialsException("Credenciales inválidas");
		}
		String token = jwtService.generateToken(Map.of("role", user.getRole().name()), user);
		return new AuthResponse(token, user.getUsername(), user.getRole().name(), jwtService.getExpiration());
	}
}