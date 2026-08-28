package com.hospital.service;

import com.hospital.model.Patient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailSimulationService {
    private static final Logger log = LoggerFactory.getLogger(EmailSimulationService.class);

    public void sendWaitlistNotification(Patient patient, String message) {
        log.info("SIMULATED EMAIL -> To: {}, Message: {}", patient.getEmail(), message);
    }
}
