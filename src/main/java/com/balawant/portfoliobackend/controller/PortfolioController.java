package com.balawant.portfoliobackend.controller;

import com.balawant.portfoliobackend.entity.PortfolioSection;
import com.balawant.portfoliobackend.entity.ThemeConfig;
import com.balawant.portfoliobackend.repository.PortfolioSectionRepository;
import com.balawant.portfoliobackend.repository.ThemeConfigRepository;
import com.balawant.portfoliobackend.service.AuthService;
import com.balawant.portfoliobackend.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PortfolioController {

    private final ThemeConfigRepository themeRepo;
    private final PortfolioSectionRepository sectionRepo;
    private final AuthService authService;
    private final FileStorageService fileService;

    // 1. PUBLIC API: Flutter App isko call karke poora UI aur data render karega
    @GetMapping("/public/portfolio")
    public ResponseEntity<?> getFullDynamicPortfolio() {
        ThemeConfig theme = themeRepo.findById(1L).orElse(new ThemeConfig());
        List<PortfolioSection> sections = sectionRepo.findByVisibleTrueOrderByDisplayOrderAsc();

        return ResponseEntity.ok(Map.of(
                "status", true,
                "theme", theme,
                "sections", sections
        ));
    }

    // 2. ADMIN API: Theme, Colors, Title, Logo Position update karne ke liye
    @PutMapping("/admin/theme")
    public ResponseEntity<?> updateTheme(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody ThemeConfig newTheme) {
        if (!authService.isValidToken(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        newTheme.setId(1L);
        return ResponseEntity.ok(Map.of("status", true, "data", themeRepo.save(newTheme)));
    }

    // 3. ADMIN API: Naya Section add karne ke liye
    @PostMapping("/admin/sections")
    public ResponseEntity<?> addSection(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody PortfolioSection section) {
        if (!authService.isValidToken(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        return ResponseEntity.ok(Map.of("status", true, "data", sectionRepo.save(section)));
    }

    // 4. ADMIN API: Existing Section edit karne ke liye
    @PutMapping("/admin/sections/{id}")
    public ResponseEntity<?> updateSection(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long id,
            @RequestBody PortfolioSection updated) {
        if (!authService.isValidToken(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        updated.setId(id);
        return ResponseEntity.ok(Map.of("status", true, "data", sectionRepo.save(updated)));
    }

    // 5. ADMIN API: Section Delete karne ke liye
    @DeleteMapping("/admin/sections/{id}")
    public ResponseEntity<?> deleteSection(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @PathVariable Long id) {
        if (!authService.isValidToken(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        sectionRepo.deleteById(id);
        return ResponseEntity.ok(Map.of("status", true, "message", "Deleted"));
    }

    // 6. ADMIN API: Logo ya Section Image upload karne ke liye
    @PostMapping("/admin/upload")
    public ResponseEntity<?> uploadImage(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestParam("file") MultipartFile file) {
        if (!authService.isValidToken(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        try {
            String url = fileService.saveFile(file);
            return ResponseEntity.ok(Map.of("status", true, "imageUrl", url));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("status", false, "error", e.getMessage()));
        }
    }
}