package com.apisouq.backend.features.seller.controller;

import com.apisouq.backend.features.seller.dto.*;
import com.apisouq.backend.features.seller.service.ApiProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ApiProjectController {

    private final ApiProjectService apiProjectService;

    // Initialize a new project
    @PostMapping("/initialize")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiProjectDTO> initializeProject(
            @RequestBody InitialProjectRequest request) {

        ApiProjectDTO response = apiProjectService.initializeProject(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update project information
    @PutMapping
    @PreAuthorize("hasRole('USER')")

    public ResponseEntity<ApiProjectDTO> updateProject(
            @RequestBody ApiProjectDTO apiProjectDTO) {

        ApiProjectDTO response = apiProjectService.updateProject(apiProjectDTO);

        return ResponseEntity.ok(response);
    }

    // Add category to project
    @PostMapping("/categories")
    @PreAuthorize("hasRole('USER')")

    public ResponseEntity<CategoryDTO> addCategory(
            @RequestBody CategoryDTO categoryDTO) {

        CategoryDTO response = apiProjectService.addCategory(categoryDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Add framework to project
    @PostMapping("/frameworks")
    @PreAuthorize("hasRole('USER')")

    public ResponseEntity<FrameWorkDTO> addFrameWork(
            @RequestBody FrameWorkDTO frameWorkDTO) {

        FrameWorkDTO response = apiProjectService.addFrameWork(frameWorkDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Add programming language to project
    @PostMapping("/languages")
    @PreAuthorize("hasRole('USER')")

    public ResponseEntity<ProgrammingLanguageDTO> addProgrammingLanguage(
            @RequestBody ProgrammingLanguageDTO programmingLanguageDTO) {

        ProgrammingLanguageDTO response =
                apiProjectService.addProgrammingLanguage(programmingLanguageDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}