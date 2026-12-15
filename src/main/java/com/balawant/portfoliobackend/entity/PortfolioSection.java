package com.balawant.portfoliobackend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "portfolio_sections")
@Data
public class PortfolioSection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sectionType; // HERO, ABOUT, PROJECT, EXPERIENCE, CUSTOM
    private String title;
    private String subtitle;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String imageUrl;
    private String imagePosition = "LEFT"; // LEFT, RIGHT, TOP, BOTTOM, BACKGROUND, NONE
    private String cardBgColor = "#F5F5F5";
    private String textColor = "#000000";

    private Integer displayOrder = 0;
    private boolean visible = true;

    @Column(columnDefinition = "TEXT")
    private String extraJsonData;
}