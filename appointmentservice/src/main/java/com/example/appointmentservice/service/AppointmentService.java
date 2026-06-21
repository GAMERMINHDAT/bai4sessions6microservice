package com.example.appointmentservice.service;

import com.example.appointmentservice.dto.AppointmentRequest;
import com.example.appointmentservice.dto.AppointmentResponse;
import com.example.appointmentservice.dto.DoctorResponse;
import com.example.appointmentservice.dto.PatientResponse;
import com.example.appointmentservice.model.Appointment;
import com.example.appointmentservice.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final RestTemplate restTemplate;

    // URLs của các service (sử dụng tên service đăng ký trên Eureka)
    private static final String PATIENT_SERVICE_URL = "http://patient-service/api/v1/patients/";
    private static final String DOCTOR_SERVICE_URL = "http://doctor-service/api/v1/doctors/";

    public AppointmentResponse createAppointment(AppointmentRequest request) {
        // 1. Kiểm tra Patient có tồn tại không
        PatientResponse patient = checkPatientExists(request.getPatientId());
        if (patient == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Patient with ID " + request.getPatientId() + " does not exist");
        }

        // 2. Kiểm tra Doctor có tồn tại không
        DoctorResponse doctor = checkDoctorExists(request.getDoctorId());
        if (doctor == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Doctor with ID " + request.getDoctorId() + " does not exist");
        }

        // 3. Tạo appointment mới
        Appointment appointment = new Appointment();
        appointment.setPatientId(request.getPatientId());
        appointment.setDoctorId(request.getDoctorId());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setReason(request.getReason());
        appointment.setStatus("PENDING");

        // 4. Lưu vào database
        Appointment savedAppointment = appointmentRepository.save(appointment);

        // 5. Trả về response
        return mapToResponse(savedAppointment);
    }

    private PatientResponse checkPatientExists(Long patientId) {
        try {
            String url = PATIENT_SERVICE_URL + patientId;
            return restTemplate.getForObject(url, PatientResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to connect to Patient Service: " + e.getMessage());
        }
    }

    private DoctorResponse checkDoctorExists(Long doctorId) {
        try {
            String url = DOCTOR_SERVICE_URL + doctorId;
            return restTemplate.getForObject(url, DoctorResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to connect to Doctor Service: " + e.getMessage());
        }
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getPatientId(),
                appointment.getDoctorId(),
                appointment.getAppointmentDate(),
                appointment.getReason(),
                appointment.getStatus()
        );
    }



}