package com.healthconnect.appointment.repository;

import com.healthconnect.appointment.entity.Appointment;
import com.healthconnect.appointment.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository
        extends JpaRepository<Appointment, Long> {

    List<Appointment> findByPatientId(Long patientId);

    List<Appointment> findByDoctorId(Long doctorId);

    List<Appointment> findByPatientEmail(String email);

    List<Appointment> findByDoctorIdAndAppointmentDate(
            Long doctorId,
            LocalDate appointmentDate
    );
    

    boolean existsByDoctorIdAndAppointmentDateAndTimeSlotAndStatus(
            Long doctorId,
            LocalDate appointmentDate,
            String timeSlot,
            AppointmentStatus status
    );
}