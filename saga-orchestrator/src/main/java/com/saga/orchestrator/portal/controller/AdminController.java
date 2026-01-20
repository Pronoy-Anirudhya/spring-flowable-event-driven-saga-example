package com.saga.orchestrator.portal.controller;

import com.saga.orchestrator.portal.dto.JobDto;
import com.saga.orchestrator.portal.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/portal/admin")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/jobs")
    public ResponseEntity<List<JobDto>> getAllJobs() {
        List<JobDto> jobs = adminService.getAllJobs();
        return ResponseEntity.ok(jobs);
    }

    @PostMapping("/jobs/{jobId}/move-back")
    public ResponseEntity<Void> moveJobBack(@PathVariable String jobId) {
        adminService.moveJobBackToExecutableQueue(jobId);
        return ResponseEntity.ok().build();
    }
}