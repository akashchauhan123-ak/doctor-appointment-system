package com.healthconnect.appointment.controller;

import com.healthconnect.appointment.entity.Doctor;
import com.healthconnect.appointment.service.DoctorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    // CREATE SINGLE
    @PostMapping
    public ResponseEntity<Doctor> createDoctor(
            @RequestBody Doctor doctor) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(doctorService.createDoctor(doctor));
    }
    

    // CREATE ALL
    @PostMapping("/AddAll")
    public ResponseEntity<List<Doctor>> createDoctors(
            @RequestBody List<Doctor> doctors) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(doctorService.createDoctors(doctors));
    }

    // GET ALL
    @GetMapping
    public List<Doctor> getAllDoctors() {
        return doctorService.getAllDoctors();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public Doctor getDoctorById(@PathVariable Long id) {
        return doctorService.getDoctorById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    public Doctor updateDoctor(
            @PathVariable Long id,
            @RequestBody Doctor doctor) {

        return doctorService.updateDoctor(id, doctor);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDoctor(
            @PathVariable Long id) {

        doctorService.deleteDoctor(id);

        return ResponseEntity.ok("Doctor deleted successfully");
    }

    // ADD SLOT
    @PostMapping("/{id}/slots")
    public Doctor addSlot(
            @PathVariable Long id,
            @RequestParam String slot) {

        return doctorService.addSlot(id, slot);
    }

    // REMOVE SLOT
    @DeleteMapping("/{id}/slots")
    public Doctor removeSlot(
            @PathVariable Long id,
            @RequestParam String slot) {

        return doctorService.removeSlot(id, slot);
    }
}