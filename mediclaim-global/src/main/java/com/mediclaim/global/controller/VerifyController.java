package com.mediclaim.global.controller;

import com.mediclaim.global.model.Treatment;
import com.mediclaim.global.repository.TreatmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;

@RestController
public class VerifyController {

    @Autowired
    private TreatmentRepository repo;

    @GetMapping("/verify/{id}")
    public ResponseEntity<Map<String, Boolean>> verify(@PathVariable Long id) {
        Treatment t = repo.findById(id).orElseThrow();
        String data = t.getPatientName() + t.getHospital() + t.getTreatmentDate() + t.getDiagnosis() + t.getAmount();
        String localHash = sha256(data);
        String onChainHash = "6ef1acfd9a74c40dc89d8b58e3173ef9e78a467c61bb5737e10f17e2c303be1"; // from your TX
        boolean verified = localHash.equals(onChainHash);
        return ResponseEntity.ok(Map.of("verified", verified));
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }
}
