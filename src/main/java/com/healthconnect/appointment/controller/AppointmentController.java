package com.healthconnect.appointment.controller;

import com.healthconnect.appointment.dto.AppointmentRequest;
import com.healthconnect.appointment.entity.Appointment;
import com.healthconnect.appointment.repository.AppointmentRepository;
import com.healthconnect.appointment.service.AppointmentService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    
    // ADD BOOK 
    @PostMapping
    public ResponseEntity<Appointment> book(
            @Valid @RequestBody AppointmentRequest request) {

        Appointment appointment =
                appointmentService.bookAppointment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(appointment);
    }

    
    // ADD ALL
    
    
    @PostMapping("/AddAll")
    public ResponseEntity<List<Appointment>> bookMultiple(
            @RequestBody List<@Valid AppointmentRequest> requests) {

        List<Appointment> appointments =
                appointmentService.bookMultiple(requests);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(appointments);
    }

    
    // GET ALL
   

    @GetMapping
    public List<Appointment> getAll() {

        return appointmentService.getAllAppointments();
    }

    
    // GET BY ID
   

    @GetMapping("/{id}")
    public Appointment getById(
            @PathVariable Long id) {

        return appointmentService.getAppointmentById(id);
    }

 
    // GET BY PATIENT
    

    @GetMapping("/patient/{patientId}")
    public List<Appointment> getPatientAppointments(
            @PathVariable Long patientId) {

        return appointmentService
                .getPatientAppointments(patientId);
    }

    
    // GET BY DOCTOR
   

    @GetMapping("/doctor/{doctorId}")
    public List<Appointment> getDoctorAppointments(
            @PathVariable Long doctorId) {

        return appointmentService
                .getDoctorAppointments(doctorId);
    }
    
    @Autowired
    private AppointmentRepository appointmentRepository;

    @GetMapping("/doctor1/{doctorId}")
    public ResponseEntity<List<Appointment>> getAppointmentsByDoctor(@PathVariable Long doctorId) {
        List<Appointment> list = appointmentRepository.findByDoctorId(doctorId);
        return ResponseEntity.ok(list);
    }

        // SEARCH BY EMAIL
  

    @GetMapping("/email")
    public List<Appointment> lookupByEmail(
            @RequestParam String email) {

        return appointmentService
                .getAppointmentsByEmail(email);
    }

    
    // CANCEL
    

    @PutMapping("/{id}/cancel")
    public Appointment cancel(
            @PathVariable Long id) {

        return appointmentService
                .cancelAppointment(id);
    }

    
    // DELETE
    

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(
            @PathVariable Long id) {

        appointmentService.deleteAppointment(id);

        return ResponseEntity.ok(
                "Appointment deleted successfully"
        );
    }
}