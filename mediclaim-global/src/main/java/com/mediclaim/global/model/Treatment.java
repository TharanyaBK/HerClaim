package com.mediclaim.global.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "treatment")
public class Treatment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String patientName;
    private String hospital;
    private LocalDate treatmentDate;
    private Double amount; // use wrapper to allow toString() and null checks
    private String diagnosis;
    private String doctorName;
    @ManyToOne
    @JoinColumn(name = "doctor_id")
    private com.mediclaim.global.model.AppUser doctor;
    private String blockchainTx;

    // Constructors
    public Treatment() {}

    public Treatment(Long id, String patientName, String hospital, LocalDate treatmentDate, Double amount,
                     String diagnosis, String doctorName, com.mediclaim.global.model.AppUser doctor, String blockchainTx) {
        this.id = id;
        this.patientName = patientName;
        this.hospital = hospital;
        this.treatmentDate = treatmentDate;
        this.amount = amount;
        this.diagnosis = diagnosis;
        this.doctorName = doctorName;
        this.doctor = doctor;
        this.blockchainTx = blockchainTx;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public LocalDate getTreatmentDate() {
        return treatmentDate;
    }

    public void setTreatmentDate(LocalDate treatmentDate) {
        this.treatmentDate = treatmentDate;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public com.mediclaim.global.model.AppUser getDoctor() {
        return doctor;
    }

    public void setDoctor(com.mediclaim.global.model.AppUser doctor) {
        this.doctor = doctor;
    }

    public String getBlockchainTx() {
        return blockchainTx;
    }

    public void setBlockchainTx(String blockchainTx) {
        this.blockchainTx = blockchainTx;
    }
}
