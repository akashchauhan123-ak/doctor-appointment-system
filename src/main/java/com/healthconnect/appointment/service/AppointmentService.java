package com.healthconnect.appointment.service;

import com.healthconnect.appointment.dto.AppointmentRequest;
import com.healthconnect.appointment.entity.Appointment;
import com.healthconnect.appointment.entity.AppointmentStatus;
import com.healthconnect.appointment.entity.Doctor;
import com.healthconnect.appointment.entity.Patient;
import com.healthconnect.appointment.repository.AppointmentRepository;
import com.healthconnect.appointment.repository.DoctorRepository;
import com.healthconnect.appointment.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository,
            PatientRepository patientRepository) {

        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    // =========================================================
    // BOOK SINGLE APPOINTMENT
    // =========================================================

    public Appointment bookAppointment(AppointmentRequest request) {

        // 1. Find doctor
        Doctor doctor = doctorRepository
                .findById(request.getDoctorId())
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found"));

        // 2. Check doctor's available slot
        if (!doctor.getAvailableSlots()
                .contains(request.getTimeSlot())) {

            throw new RuntimeException(
                    "Doctor does not have this time slot: "
                            + request.getTimeSlot());
        }

        // 3. Check whether slot is already booked
        boolean alreadyBooked =
                appointmentRepository
                        .existsByDoctorIdAndAppointmentDateAndTimeSlotAndStatus(
                                doctor.getId(),
                                request.getAppointmentDate(),
                                request.getTimeSlot(),
                                AppointmentStatus.BOOKED
                        );

        if (alreadyBooked) {

            throw new RuntimeException(
                    "This time slot is already booked");
        }

        // =====================================================
        // 4. Find existing patient OR create new patient
        // =====================================================

        Patient patient = patientRepository
                .findByEmail(request.getPatientEmail())
                .orElseGet(Patient::new);

        // Patient information
        patient.setName(request.getPatientName());
        patient.setEmail(request.getPatientEmail());

        // IMPORTANT:
        // Save phone number
        patient.setPhone(request.getPatientPhone());

        // IMPORTANT:
        // Save age
        patient.setAge(request.getPatientAge());

        // Save patient
        patient = patientRepository.save(patient);

        // =====================================================
        // 5. Create appointment
        // =====================================================

        Appointment appointment = new Appointment();

        appointment.setDoctor(doctor);
        appointment.setPatient(patient);

        appointment.setAppointmentDate(
                request.getAppointmentDate()
        );

        appointment.setTimeSlot(
                request.getTimeSlot()
        );

        appointment.setStatus(
                AppointmentStatus.BOOKED
        );

        // Save appointment
        return appointmentRepository.save(appointment);
    }

    // =========================================================
    // BOOK MULTIPLE APPOINTMENTS
    // =========================================================

    public List<Appointment> bookMultiple(
            List<AppointmentRequest> requests) {

        return requests.stream()
                .map(this::bookAppointment)
                .toList();
    }

    // =========================================================
    // GET ALL APPOINTMENTS
    // =========================================================

    public List<Appointment> getAllAppointments() {

        return appointmentRepository.findAll();
    }

    // =========================================================
    // GET APPOINTMENT BY ID
    // =========================================================

    public Appointment getAppointmentById(Long id) {

        return appointmentRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Appointment not found"));
    }

    // =========================================================
    // GET PATIENT APPOINTMENTS
    // =========================================================

    public List<Appointment> getPatientAppointments(
            Long patientId) {

        return appointmentRepository
                .findByPatientId(patientId);
    }

    // =========================================================
    // GET DOCTOR APPOINTMENTS
    // =========================================================

    public List<Appointment> getDoctorAppointments(
            Long doctorId) {

        return appointmentRepository
                .findByDoctorId(doctorId);
    }

    // =========================================================
    // SEARCH APPOINTMENTS BY EMAIL
    // =========================================================

    public List<Appointment> getAppointmentsByEmail(
            String email) {

        return appointmentRepository
                .findByPatientEmail(email);
    }

    // =========================================================
    // CANCEL APPOINTMENT
    // =========================================================

    public Appointment cancelAppointment(Long id) {

        Appointment appointment =
                getAppointmentById(id);

        appointment.setStatus(
                AppointmentStatus.CANCELLED
        );

        return appointmentRepository.save(appointment);
    }

    // =========================================================
    // DELETE APPOINTMENT
    // =========================================================

    public void deleteAppointment(Long id) {

        Appointment appointment =
                getAppointmentById(id);

        appointmentRepository.delete(appointment);
    }
}