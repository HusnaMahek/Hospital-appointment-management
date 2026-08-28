package com.hospital.controller;

import com.hospital.dto.WaitlistRequest;
import com.hospital.model.WaitlistEntry;
import com.hospital.service.WaitlistService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/waitlist")
public class WaitlistController {
    private final WaitlistService waitlistService;

    public WaitlistController(WaitlistService waitlistService) {
        this.waitlistService = waitlistService;
    }

    @PostMapping
    public WaitlistEntry join(@Valid @RequestBody WaitlistRequest request) {
        return waitlistService.add(request);
    }

    @GetMapping
    public List<WaitlistEntry> getWaitlist(@RequestParam Long doctorId,
                                           @RequestParam LocalDate date) {
        return waitlistService.getWaitlist(doctorId, date);
    }
}
