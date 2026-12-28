package com.yion.reservation.api.auth.signup;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yion.reservation.api.auth.signup.dto.SignupInput;
import com.yion.reservation.api.auth.signup.dto.SignupDto;
import com.yion.reservation.domain.user.User;
import com.yion.reservation.domain.user.UserExceptions;
import com.yion.reservation.domain.user.UserRepo;

import lombok.RequiredArgsConstructor;

/**
 * 회원가입 서비스
 */
@Service
@RequiredArgsConstructor
public class SignupService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public SignupDto signup(SignupInput request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepo.existsByEmail(normalizedEmail)) {
            throw new UserExceptions.EmailAlreadyExistsException();
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());
        User user = User.createUser(normalizedEmail, encodedPassword, request.getName().trim());
        User saved = userRepo.save(user);

        return SignupDto.from(saved);
    }
}