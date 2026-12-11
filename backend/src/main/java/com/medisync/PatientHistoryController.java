package com.medisync;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-only clinical history for a single patient.
 */
@RestController
@RequestMapping("/api/patients")
public class PatientHistoryController {

    private final PatientHistoryService service;

    public PatientHistoryController(PatientHistoryService service) {
        this.service = service;
    }

    @GetMapping("/{id}/history")
    public PatientHistory history(@PathVariable Long id) {
        return service.history(id);
    }
}
