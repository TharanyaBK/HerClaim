package com.mediclaim.global.repository;

import com.mediclaim.global.model.Treatment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TreatmentRepository extends JpaRepository<Treatment, Long> {
    List<Treatment> findByDoctorId(Long doctorId);
}
