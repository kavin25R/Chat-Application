package com.kavin.chatApplication.service;

import com.kavin.chatApplication.dto.RegisterRequestDto;
import com.kavin.chatApplication.dto.RegisterResponceDto;
import com.kavin.chatApplication.entity.Users;
import com.kavin.chatApplication.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    }
    @Transactional
    public RegisterResponceDto register(RegisterRequestDto request){
        String email=request.email().trim().toLowerCase();
        String username=request.username().trim();
        String phone=request.phone();
        if(userRepository.existsByEmailIgnoreCase(email)){
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }
        if(userRepository.existsByUsernameIgnoreCase(username)){
            throw new IllegalArgumentException(
                    "Username is already registered"
            );
        }

        Users user=new Users();
        user.setUsername(username);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(
                passwordEncoder.encode(request.password())
        );
        Users saveUser=userRepository.save(user);
        return new RegisterResponceDto(
                saveUser.getPublicId(),
                saveUser.getUsername(),
                saveUser.getEmail(),
                saveUser.getPhone(),
                "Registration successful"
        );
    }
}
