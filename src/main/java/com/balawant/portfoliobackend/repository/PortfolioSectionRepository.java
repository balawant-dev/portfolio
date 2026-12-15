package com.balawant.portfoliobackend.repository;

import com.balawant.portfoliobackend.entity.PortfolioSection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PortfolioSectionRepository extends JpaRepository<PortfolioSection, Long> {
    List<PortfolioSection> findByVisibleTrueOrderByDisplayOrderAsc();
    List<PortfolioSection> findAllByOrderByDisplayOrderAsc();
}