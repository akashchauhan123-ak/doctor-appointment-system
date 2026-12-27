package com.healthconnect.appointment.service;

import com.healthconnect.appointment.entity.Patient;
import com.healthconnect.appointment.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // CREATE
    public Patient createPatient(Patient patient) {

        if (patientRepository.existsByEmail(patient.getEmail())) {
            throw new RuntimeException("Patient with this email already exists");
        }

        return patientRepository.save(patient);
    }

    // CREATE MULTIPLE
    public List<Patient> createPatients(List<Patient> patients) {

        for (Patient patient : patients) {

            if (patientRepository.existsByEmail(patient.getEmail())) {
                throw new RuntimeException(
                        "Patient with email already exists: "
                                + patient.getEmail()
                );
            }
        }

        return patientRepository.saveAll(patients);
    }

    // GET ALL
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    // GET BY ID
    public Patient getPatientById(Long id) {

        return patientRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Patient not found with id: " + id));
    }

    // UPDATE
    public Patient updatePatient(Long id, Patient updatedPatient) {

        Patient patient = getPatientById(id);

        patient.setName(updatedPatient.getName());
        patient.setEmail(updatedPatient.getEmail());
        patient.setPhone(updatedPatient.getPhone());
        patient.setAge(updatedPatient.getAge());

        return patientRepository.save(patient);
    }

    // DELETE
    public void deletePatient(Long id) {

        Patient patient = getPatientById(id);

        patientRepository.delete(patient);
    }
}