package com.example.shopflow.features.authentication.application;


import com.example.shopflow.features.authentication.domain.RefreshToken;
import com.example.shopflow.features.authentication.presentation.dto.AuthenticatedUserResponse;
import com.example.shopflow.features.authentication.presentation.dto.LoginRequest;
import com.example.shopflow.features.authentication.presentation.dto.LoginResponse;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.infrastructure.AppUserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthenticationService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService
    ){
        this.appUserRepository=appUserRepository;
        this.passwordEncoder=passwordEncoder;
        this.jwtService=jwtService;
        this.refreshTokenService=refreshTokenService;
    }

    @Transactional
    public LoginResponse login(LoginRequest request){
        AppUser user=appUserRepository.findByEmail(request.email().trim())
                .orElseThrow(()->new
                        BadCredentialsException("Invalid email or password"));
        if (!Boolean.TRUE.equals(user.getActive())){
            throw new BadCredentialsException("Invalid email or password");
        }
        if (!passwordEncoder.matches(
                request.password(),user.getPasswordHash()
        )){
            throw new BadCredentialsException("Invalid email or password");
        }

        String accessToken = jwtService.generateAccessToken(user);

        String refreshToken= refreshTokenService.createToken(user);

        AuthenticatedUserResponse userResponse= new
                AuthenticatedUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
        return new
                LoginResponse(accessToken,refreshToken,"Bearer",userResponse);
    }
    @Transactional(readOnly = true)
    public LoginResponse refresh(String rawRefreshToken){
        RefreshToken refreshToken = refreshTokenService
                .findValidToken(rawRefreshToken)
                .orElseThrow(InvalidRefreshTokenException::new);

        AppUser user = refreshToken.getUser();

        String accessToken = jwtService.generateAccessToken(user);
        AuthenticatedUserResponse userResponse= new
                AuthenticatedUserResponse(
                        user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );

        return new LoginResponse(
                accessToken,
                rawRefreshToken,
                "Bearer",userResponse
        );
    }
    @Transactional
    public void logout(String rawRefreshToken){
        refreshTokenService.revokeToken(rawRefreshToken);
    }

}