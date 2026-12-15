package com.balawant.portfoliobackend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "theme_config")
@Data
public class ThemeConfig {
    @Id
    private Long id = 1L;

    private String appTitle = "My Dynamic Portfolio";
    private String logoUrl;
    private String logoPosition = "LEFT"; // LEFT, CENTER, RIGHT
    private String primaryColor = "#6200EE";
    private String secondaryColor = "#03DAC6";
    private String backgroundColor = "#FFFFFF";
    private String textColor = "#121212";
    private String fontFamily = "Poppins";
    private boolean darkModeEnabled = false;
}