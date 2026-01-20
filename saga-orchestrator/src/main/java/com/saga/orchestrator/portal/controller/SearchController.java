package com.saga.orchestrator.portal.controller;

import com.saga.orchestrator.portal.dto.ProcessInstanceDto;
import com.saga.orchestrator.portal.dto.SearchRequestDto;
import com.saga.orchestrator.portal.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portal/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @PostMapping
    public ResponseEntity<List<ProcessInstanceDto>> searchProcessInstances(@RequestBody SearchRequestDto searchRequest) {
        List<ProcessInstanceDto> results = searchService.searchProcessInstances(searchRequest);
        return ResponseEntity.ok(results);
    }
}