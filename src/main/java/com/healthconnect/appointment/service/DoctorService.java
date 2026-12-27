package com.healthconnect.appointment.service;

import com.healthconnect.appointment.entity.Doctor;
import com.healthconnect.appointment.repository.DoctorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    // CREATE
    public Doctor createDoctor(Doctor doctor) {

        if (doctorRepository.existsByEmail(doctor.getEmail())) {
            throw new RuntimeException("Doctor with this email already exists");
        }

        return doctorRepository.save(doctor);
    }

    // CREATE MULTIPLE
    public List<Doctor> createDoctors(List<Doctor> doctors) {

        for (Doctor doctor : doctors) {
            if (doctorRepository.existsByEmail(doctor.getEmail())) {
                throw new RuntimeException(
                        "Doctor with email already exists: " + doctor.getEmail()
                );
            }
        }

        return doctorRepository.saveAll(doctors);
    }

    // GET ALL
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    // GET BY ID
    public Doctor getDoctorById(Long id) {

        return doctorRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found with id: " + id));
    }

    // UPDATE
    public Doctor updateDoctor(Long id, Doctor updatedDoctor) {

        Doctor doctor = getDoctorById(id);

        doctor.setName(updatedDoctor.getName());
        doctor.setSpecialty(updatedDoctor.getSpecialty());
        doctor.setEmail(updatedDoctor.getEmail());
        doctor.setPhone(updatedDoctor.getPhone());
        doctor.setAvailableSlots(updatedDoctor.getAvailableSlots());

        return doctorRepository.save(doctor);
    }

    // DELETE
    public void deleteDoctor(Long id) {

        Doctor doctor = getDoctorById(id);

        doctorRepository.delete(doctor);
    }

    // ADD SLOT
    public Doctor addSlot(Long doctorId, String slot) {

        Doctor doctor = getDoctorById(doctorId);

        if (!doctor.getAvailableSlots().contains(slot)) {
            doctor.getAvailableSlots().add(slot);
        }

        return doctorRepository.save(doctor);
    }

    // REMOVE SLOT
    public Doctor removeSlot(Long doctorId, String slot) {

        Doctor doctor = getDoctorById(doctorId);

        doctor.getAvailableSlots().remove(slot);

        return doctorRepository.save(doctor);
    }
}