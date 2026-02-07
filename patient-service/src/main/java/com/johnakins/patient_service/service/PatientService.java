package com.johnakins.patient_service.service;


import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.johnakins.patient_service.dto.PatientRequestDTO;
import com.johnakins.patient_service.dto.PatientResponseDTO;
import com.johnakins.patient_service.exception.EmailAlreadyExistsException;
import com.johnakins.patient_service.exception.PatientNotFoundException;
import com.johnakins.patient_service.mapper.PatientMapper;
import com.johnakins.patient_service.model.Patient;
import com.johnakins.patient_service.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class PatientService {

  private final PatientRepository patientRepository;
  //private final BillingServiceGrpcClient billingServiceGrpcClient;
  //private final KafkaProducer kafkaProducer;

  public List<PatientResponseDTO> getPatients() {
    List<Patient> patients = patientRepository.findAll();

    return patients.stream().map(PatientMapper::toDTO).toList();
  }

  public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO) {
    if (patientRepository.existsByEmail(patientRequestDTO.getEmail())) {
      throw new EmailAlreadyExistsException(
          "A patient with this email " + "already exists"
              + patientRequestDTO.getEmail());
    }

    Patient newPatient = patientRepository.save(
        PatientMapper.toModel(patientRequestDTO));

//    billingServiceGrpcClient.createBillingAccount(newPatient.getId().toString(),
//        newPatient.getName(), newPatient.getEmail());
//
//    kafkaProducer.sendEvent(newPatient);

    return PatientMapper.toDTO(newPatient);
  }

  public PatientResponseDTO updatePatient(UUID id,
      PatientRequestDTO patientRequestDTO) {

    Patient patient = patientRepository.findById(id).orElseThrow(
        () -> new PatientNotFoundException("Patient not found with ID: " + id));

    if (patientRepository.existsByEmailAndIdNot(patientRequestDTO.getEmail(),
        id)) {
      throw new EmailAlreadyExistsException(
          "A patient with this email " + "already exists"
              + patientRequestDTO.getEmail());
    }

    patient.setName(patientRequestDTO.getName());
    patient.setAddress(patientRequestDTO.getAddress());
    patient.setEmail(patientRequestDTO.getEmail());
    patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));

    Patient updatedPatient = patientRepository.save(patient);
    return PatientMapper.toDTO(updatedPatient);
  }

  public void deletePatient(UUID id) {
    patientRepository.deleteById(id);
  }
}
