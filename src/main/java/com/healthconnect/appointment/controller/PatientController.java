package com.healthconnect.appointment.controller;

import com.healthconnect.appointment.entity.Patient;
import com.healthconnect.appointment.service.PatientService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    // CREATE SINGLE
    @PostMapping
    public ResponseEntity<Patient> createPatient(
            @RequestBody Patient patient) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(patientService.createPatient(patient));
    }

    // CREATE MULTIPLE
    @PostMapping("/AddAll")
    public ResponseEntity<List<Patient>> createPatients(
            @RequestBody List<Patient> patients) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(patientService.createPatients(patients));
    }

    // GET ALL
    @GetMapping
    public List<Patient> getAllPatients() {
        return patientService.getAllPatients();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public Patient getPatientById(@PathVariable Long id) {
        return patientService.getPatientById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    public Patient updatePatient(
            @PathVariable Long id,
            @RequestBody Patient patient) {

        return patientService.updatePatient(id, patient);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePatient(
            @PathVariable Long id) {

        patientService.deletePatient(id);

        return ResponseEntity.ok("Patient deleted successfully");
    }
}