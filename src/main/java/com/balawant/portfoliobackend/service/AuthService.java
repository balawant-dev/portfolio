package com.balawant.portfoliobackend.service;

import com.balawant.portfoliobackend.entity.OtpVerification;
import com.balawant.portfoliobackend.entity.User;
import com.balawant.portfoliobackend.repository.OtpRepository;
import com.balawant.portfoliobackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final OtpRepository otpRepository;
    private final UserRepository userRepository;

    public String sendOtp(String mobileNumber) {
        String otp = String.format("%06d", new Random().nextInt(999999));

        OtpVerification entity = new OtpVerification();
        entity.setMobileNumber(mobileNumber);
        entity.setOtp(otp);
        entity.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        otpRepository.save(entity);

        System.out.println("=========================================");
        System.out.println("OTP for " + mobileNumber + " is: " + otp);
        System.out.println("=========================================");

        return "OTP sent successfully"+otp;
    }

    public String verifyOtpAndLogin(String mobileNumber, String otp) {
        OtpVerification record = otpRepository.findTopByMobileNumberOrderByIdDesc(mobileNumber)
                .orElseThrow(() -> new RuntimeException("OTP not found for this number"));

        if (record.isVerified()) {
            throw new RuntimeException("OTP already used");
        }
        if (record.getExpiryTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }
        if (!record.getOtp().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        record.setVerified(true);
        otpRepository.save(record);

        User user = userRepository.findByMobileNumber(mobileNumber).orElseGet(() -> {
            User newUser = new User();
            newUser.setMobileNumber(mobileNumber);
            return newUser;
        });

        String token = UUID.randomUUID().toString();
        user.setAuthToken(token);
        user.setTokenExpiry(LocalDateTime.now().plusDays(30));
        userRepository.save(user);

        return token;
    }

    public boolean isValidToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return false;
        }
        String token = authHeader.substring(7);
        return userRepository.findByAuthToken(token)
                .map(user -> user.getTokenExpiry().isAfter(LocalDateTime.now()))
                .orElse(false);
    }
}