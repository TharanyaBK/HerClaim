package com.mediclaim.global.controller;

import com.mediclaim.global.model.AppUser;
import com.mediclaim.global.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails loggedInUser) {
        model.addAttribute("username", loggedInUser.getUsername());
        return "dashboard";
    }

    @EventListener(ApplicationReadyEvent.class)
    public void createDemoUser() {
        if (userRepository.findByUsername("doctor1").isEmpty()) {
            AppUser user = new AppUser();
            user.setUsername("doctor1");
            user.setPassword(passwordEncoder.encode("pass"));
            user.setRole("DOCTOR");
            userRepository.save(user);
        }
    }
}

