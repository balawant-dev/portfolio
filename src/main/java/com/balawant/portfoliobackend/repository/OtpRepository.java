package com.balawant.portfoliobackend.repository;

import com.balawant.portfoliobackend.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OtpRepository extends JpaRepository<OtpVerification, Long> {
    Optional<OtpVerification> findTopByMobileNumberOrderByIdDesc(String mobileNumber);
}