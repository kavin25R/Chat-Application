package com.kavin.chatApplication.service;

import com.kavin.chatApplication.dto.LoginRequestDto;
import com.kavin.chatApplication.dto.LoginResponseDto;
import com.kavin.chatApplication.dto.RegisterRequestDto;
import com.kavin.chatApplication.dto.RegisterResponceDto;
import com.kavin.chatApplication.entity.Users;
import com.kavin.chatApplication.enums.AccountStatus;
import com.kavin.chatApplication.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder, JwtService jwtService){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
        this.jwtService=jwtService;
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

    public LoginResponseDto login(LoginRequestDto request){
        String email=request.email()
                .trim().toLowerCase(Locale.ROOT);
        Users user=userRepository.findByEmailIgnoreCase(email).orElseThrow(
                ()-> new BadCredentialsException("Invalid email or password")
        );

        if(!passwordEncoder.matches(request.password(), user.getPasswordHash())){
            throw new BadCredentialsException(
                    "Invalid email or password"
            );
        }

        if(!user.getAccountStatus().equals(AccountStatus.ACTIVE)){
            throw new DisabledException("Account is unavailable");
        }
        String token=jwtService.generateToken(
                user.getPublicId().toString()
        );
        return new LoginResponseDto(
                token,"Bearer",jwtService.getExpirationSeconds(),user.getPublicId(),user.getUsername()
        );
    }
}
