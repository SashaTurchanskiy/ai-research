package com.research.user;

import com.research.security.JwtService;
import com.research.user.dto.AuthResponse;
import com.research.user.dto.LoginRequest;
import com.research.user.dto.RegisterRequest;
import com.research.user.dto.UserResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) throws Exception {
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByEmail(email)){
            throw new Exception("account with provided email is already exist");
        }

        if (CommonPasswords.LIST.contains(
                request.password().toLowerCase())){
            throw new Exception("password do not match");
        }

        User user = User.register(email, passwordEncoder.encode(request.password()), request.fullName());

        user = userRepository.save(user);

        return toAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request){
        String email = request.email().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())){
            throw new BadCredentialsException("Invalid email or password");
        }

        if (user.getStatus() == UserStatus.SUSPEND){
            throw new BadCredentialsException("User account is suspended");
        }

        return toAuthResponse(user);
    }

    private AuthResponse toAuthResponse(User user){

        String jwt = jwtService.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getRole().name()
        );

        return new AuthResponse(
                jwt,
                UserResponse.from(user)
        );
    }
}
