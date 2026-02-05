package com.demo.vcp.auth;

import com.demo.vcp.common.ApiException;
import com.demo.vcp.auth.dto.AuthResponse;
import com.demo.vcp.auth.dto.LoginRequest;
import com.demo.vcp.auth.dto.RegisterRequest;
import com.demo.vcp.model.User;
import com.demo.vcp.repo.UserRepository;
import com.demo.vcp.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  private static final Logger log = LoggerFactory.getLogger(AuthService.class);

  private final UserRepository userRepo;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;

  public AuthService(UserRepository userRepo, PasswordEncoder passwordEncoder, JwtService jwtService) {
    this.userRepo = userRepo;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
  }

  public void register(RegisterRequest req) {
    if (userRepo.findByEmail(req.email()).isPresent()) {
      throw new ApiException("EMAIL_EXISTS", "Email already registered");
    }
    User u = new User();
    u.setEmail(req.email().toLowerCase());
    u.setPasswordHash(passwordEncoder.encode(req.password()));
    u.setRole("ROLE_USER");
    u.setKycStatus("APPROVED");
    userRepo.save(u);
    log.info("user_registered email={}", u.getEmail());
  }

  public AuthResponse login(LoginRequest req) {
    User u = userRepo.findByEmail(req.email().toLowerCase())
        .orElseThrow(() -> new ApiException("INVALID_LOGIN", "Invalid email/password"));
    if (!passwordEncoder.matches(req.password(), u.getPasswordHash())) {
      throw new ApiException("INVALID_LOGIN", "Invalid email/password");
    }
    String token = jwtService.createAccessToken(u.getId(), u.getEmail(), u.getRole());
    return new AuthResponse(token, u.getRole());
  }
}
