package com.auth_service.controller;

import com.auth_service.dto.ApiResponse;
import com.auth_service.dto.LoginDto;
import com.auth_service.dto.UserDto;
import com.auth_service.entity.User;
import com.auth_service.repository.UserRepository;
import com.auth_service.filter.JwtService;
import com.auth_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private UserService userService;

    private UserRepository userRepository;

    private AuthenticationManager authenticationManager;

    private JwtService jwtService;

    public AuthController(UserService userService, UserRepository userRepository, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @PostMapping("/store_signup")
    public ResponseEntity<ApiResponse<String>> newStore(@Valid @RequestBody UserDto userDto) {
        ApiResponse<String> response = new ApiResponse();
        if (userRepository.existsByEmail(userDto.getEmail())) {
            response.setMessage("Error");
            response.setStatus(500);
            response.setData("Email Already Exists");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        if (userRepository.existsByUsername(userDto.getUsername())) {
            response.setMessage("Error");
            response.setStatus(500);
            response.setData("Username Already Exists");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        userDto.setRole("ROLE_STORE");
        userService.addUser(userDto);
        response.setMessage("Successful");
        response.setStatus(201);
        response.setData("Registration Completed!!");
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/customer_signup")
    public ResponseEntity<ApiResponse<String>> newCustomer(@Valid @RequestBody UserDto userDto) {
        ApiResponse<String> response = new ApiResponse();
        if (userRepository.existsByEmail(userDto.getEmail())) {
            response.setMessage("Error");
            response.setStatus(500);
            response.setData("Email Already Exists");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        if (userRepository.existsByUsername(userDto.getUsername())) {
            response.setMessage("Error");
            response.setStatus(500);
            response.setData("Username Already Exists");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }

        userDto.setRole("ROLE_CUSTOMER");
        userService.addUser(userDto);
        response.setMessage("Successful");
        response.setStatus(201);
        response.setData("Registration Completed!!");
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@Valid @RequestBody LoginDto loginDto){

        ApiResponse<String> response = new ApiResponse<>();

        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword());

        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        if (authentication.isAuthenticated()){
            User user = userRepository.findByUsername(loginDto.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            String token = jwtService.generateToken(
                    user.getUsername(),
                    user.getRole(),
                    user.getId()
            );
            response.setMessage("Login Successful");
            response.setStatus(200);
            response.setData(token);
            return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
        }
        return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);
    }

    @GetMapping("/get-user")
    public User getUser(@RequestParam String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @GetMapping("/me")
    public UserDto getCurrentUser() {
        String username = SecurityContextHolder
                .getContext().getAuthentication().getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setMobileNo(user.getMobileNo());

        return dto;
    }
}
