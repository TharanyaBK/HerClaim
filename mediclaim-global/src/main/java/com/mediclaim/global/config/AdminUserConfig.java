package com.mediclaim.global.config;

import com.mediclaim.global.model.AppUser;
import com.mediclaim.global.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminUserConfig implements CommandLineRunner {

    @Autowired private AppUserRepository appUserRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        AppUser admin = new AppUser();
        admin.setUsername("admin@mediclaim.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole("ADMIN");   // ← MUST BE EXACTLY "ADMIN"

        appUserRepository.save(admin);

        System.out.println("***************************************************");
        System.out.println("  ADMIN USER CREATED FORCED!                       ");
        System.out.println("  USERNAME: admin@mediclaim.com                    ");
        System.out.println("  PASSWORD: admin123                               ");
        System.out.println("  ROLE IN DB: ADMIN → Spring makes it ROLE_ADMIN   ");
        System.out.println("  YOU WILL GO TO /admin/dashboard                 ");
        System.out.println("***************************************************");
    }
}
