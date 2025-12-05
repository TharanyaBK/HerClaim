package com.mediclaim.global.controller;

import com.mediclaim.global.repository.TreatmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private TreatmentRepository treatmentRepository;

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        // Pass all claims to HTML
        model.addAttribute("claims", treatmentRepository.findAll());

        // Calculate stats (shows 0 if no claims)
        model.addAttribute("totalClaims", treatmentRepository.count());
        model.addAttribute("pendingClaims", treatmentRepository.findAll().stream().filter(c -> c.getBlockchainTx() == null).count());
        model.addAttribute("approvedClaims", treatmentRepository.findAll().stream().filter(c -> c.getBlockchainTx() != null).count());
        model.addAttribute("rejectedClaims", 0);  // expand later

        return "admin-dashboard";  // ← Matches your HTML file name
    }
}
