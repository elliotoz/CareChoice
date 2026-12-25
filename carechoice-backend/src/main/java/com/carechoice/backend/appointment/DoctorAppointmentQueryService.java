package com.carechoice.backend.appointment;

import com.carechoice.backend.doctor.DoctorProfileRepository;
import com.carechoice.backend.identity.AppUser;
import com.carechoice.backend.identity.AppUserRepository;
import com.carechoice.backend.identity.Role;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DoctorAppointmentQueryService {

    private static final String TIME_ZONE = "Europe/Istanbul";

    private final AppointmentRepository appointmentRepository;
    private final AppUserRepository userRepository;
    private final DoctorProfileRepository doctorRepository;

    public DoctorAppointmentQueryService(
            AppointmentRepository appointmentRepository,
            AppUserRepository userRepository,
            DoctorProfileRepository doctorRepository) {

        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional(readOnly = true)
    public List<DoctorAppointmentResponse> getMyAppointments(
            String authenticatedEmail) {

        if (authenticatedEmail == null
                || authenticatedEmail.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Doctor authentication required"
            );
        }

        AppUser user = userRepository
                .findByEmailIgnoreCase(authenticatedEmail)
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Doctor session is no longer valid"
                ));

        boolean isDoctor = user.getRoles()
                .stream()
                .anyMatch(role ->
                        role.getName() == Role.RoleName.DOCTOR
                );

        if (!isDoctor) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Doctor access required"
            );
        }

        doctorRepository
                .findByDoctorIdAndActiveTrue(user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Doctor account is inactive"
                ));

        return appointmentRepository
                .findByDoctor_DoctorIdOrderByAppointmentDateAscStartTimeAsc(
                        user.getId()
                )
                .stream()
                .map(appointment -> {

                    AppUser patient = appointment.getPatient();

                    String patientName = patient.getFullName();

                    if (patientName == null || patientName.isBlank()) {
                        patientName = patient.getEmail();
                    }

                    return new DoctorAppointmentResponse(
                            appointment.getAppointmentId(),
                            patient.getId(),
                            patientName,
                            patient.getEmail(),
                            appointment.getDoctor().getDoctorId(),
                            appointment.getAppointmentDate(),
                            appointment.getStartTime(),
                            appointment.getEndTime(),
                            appointment.getStatus(),
                            TIME_ZONE
                    );
                })
                .toList();
    }

    public record DoctorAppointmentResponse(
            UUID appointmentId,
            UUID patientId,
            String patientName,
            String patientEmail,
            UUID doctorId,
            LocalDate appointmentDate,
            LocalTime startTime,
            LocalTime endTime,
            Appointment.Status status,
            String timeZone
    ) {
    }
}
