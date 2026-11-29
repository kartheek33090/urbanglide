
package com.klu.service;

import com.klu.dto.LoginRequest;
import com.klu.dto.RegisterRequest;
import com.klu.dto.AdminSetupRequest;
import com.klu.dto.CreateDriverRequest;
import com.klu.entity.User;
import com.klu.jwt.JwtService;
import com.klu.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${admin.setup-key}")
    private String adminSetupKey;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String register(RegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        // Public registration always creates PASSENGER accounts.
        user.setRole("PASSENGER");

        userRepository.save(user);

        return "Passenger registered successfully";
    }

    public String login(LoginRequest request) {

        User user = userRepository
                .findByUsername(request.getUsername())
                .orElseThrow(
                        () -> new RuntimeException("User not found")
                );

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new RuntimeException("Invalid password");
        }

        return jwtService.generateToken(
                user.getId(),
                user.getUsername(),
                user.getRole()
        );
    }

    public String setupAdmin(AdminSetupRequest request) {

        if (adminSetupKey == null ||
                !adminSetupKey.equals(request.getSetupKey())) {

            throw new RuntimeException("Invalid admin setup key");
        }

        if (userRepository.existsByRole("ADMIN")) {
            throw new RuntimeException("Admin account already exists");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User admin = new User();

        admin.setUsername(request.getUsername());
        admin.setEmail(request.getEmail());
        admin.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        admin.setRole("ADMIN");

        userRepository.save(admin);

        return "Admin account created successfully";
    }

    public String createDriver(CreateDriverRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User driver = new User();

        driver.setUsername(request.getUsername());
        driver.setEmail(request.getEmail());
        driver.setPassword(
                passwordEncoder.encode(request.getPassword())
        );
        driver.setRole("DRIVER");

        User savedDriver = userRepository.save(driver);

        return "Driver account created successfully. Auth User ID: "
                + savedDriver.getId();
    }
}
