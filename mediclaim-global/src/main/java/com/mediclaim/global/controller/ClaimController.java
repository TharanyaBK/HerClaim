package com.mediclaim.global.controller;

import com.mediclaim.global.model.Treatment;
import com.mediclaim.global.model.AppUser;
import com.mediclaim.global.repository.TreatmentRepository;
import com.mediclaim.global.repository.AppUserRepository;
import com.mediclaim.global.service.BlockchainService;
import com.mediclaim.global.service.PDFService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/claim")
public class ClaimController {

    @Autowired
    private TreatmentRepository treatmentRepository;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private BlockchainService blockchainService;

    @Autowired
    private PDFService pdfService;

    @GetMapping("/new")
    public String newClaimForm(Model model) {
        model.addAttribute("treatment", new Treatment());
        return "claim-form";
    }

    @PostMapping("/save")
    public String saveClaim(@ModelAttribute Treatment treatment,
                            @AuthenticationPrincipal UserDetails userDetails,
                            RedirectAttributes redirectAttributes) {
        try {
            AppUser doctor = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
            treatment.setDoctor(doctor);

            String claimData = String.join("|",
                    treatment.getPatientName(),
                    treatment.getHospital(),
                    treatment.getTreatmentDate().toString(),
                    String.valueOf(treatment.getAmount()),
                    treatment.getDiagnosis(),
                    treatment.getDoctorName()
            );

            Treatment saved = treatmentRepository.save(treatment);
            String txHash = blockchainService.storeHash(claimData + "|" + saved.getId());
            saved.setBlockchainTx(txHash);
            treatmentRepository.save(saved);

            redirectAttributes.addFlashAttribute("success", "Claim submitted & verified on blockchain!");
            return "redirect:/dashboard";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Blockchain error: " + e.getMessage());
            return "redirect:/claim/new";
        }
    }

    @GetMapping("/list")
    public String listClaims(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        AppUser doctor = userRepository.findByUsername(userDetails.getUsername()).orElseThrow();
        model.addAttribute("claims", treatmentRepository.findByDoctorId(doctor.getId()));
        return "claim-list";
    }

    @GetMapping("/download/pdf/{id}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) throws Exception {
        Treatment t = treatmentRepository.findById(id).orElseThrow();
        byte[] pdf = pdfService.generate(t);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=claim_" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
