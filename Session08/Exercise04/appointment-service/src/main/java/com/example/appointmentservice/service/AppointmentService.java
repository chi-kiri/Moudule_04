package com.example.appointmentservice.service;

import com.example.appointmentservice.client.MedicalResourceClient;
import com.example.appointmentservice.dto.AppointmentRequestDTO;
import com.example.appointmentservice.dto.AppointmentResponseDTO;
import com.example.appointmentservice.entity.Appointment;
import com.example.appointmentservice.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {
    private final AppointmentRepository repository;
    private final MedicalResourceClient client;
    private final PatientCheckService patientCheckService;

    public AppointmentService(AppointmentRepository repository, MedicalResourceClient client,
                              PatientCheckService patientCheckService) {
        this.repository = repository;
        this.client = client;
        this.patientCheckService = patientCheckService;
    }

    @Transactional
    public AppointmentResponseDTO create(AppointmentRequestDTO request) {
        patientCheckService.checkPatient(request.patientId());
        client.checkDoctor(request.doctorId());
        String status = request.status() == null ? "PENDING" : request.status();
        Appointment appointment = new Appointment(request.patientId(), request.doctorId(),
            request.appointmentDate(), request.reason(), status);
        return AppointmentResponseDTO.from(repository.save(appointment));
    }
}
