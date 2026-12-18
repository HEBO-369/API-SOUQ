package com.apisouq.backend.features.seller.controller;

import com.apisouq.backend.common.service.CurrentUserService;
import com.apisouq.backend.features.seller.dto.*;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.service.ApiProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ApiProjectController {

    private final ApiProjectService apiProjectService;

    private final CurrentUserService currentUserService;

    @GetMapping("/getAllProjectsOfProvider")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ApiProjectDTO>>getAllProjectsOfProvider(){
        SellerEntity seller =currentUserService.getCurrentSeller();

      return  ResponseEntity.status(HttpStatus.OK).body(apiProjectService.getAllProjectOfUser(seller)) ;
    }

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
    // Delete category from project
    @DeleteMapping("/categories")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> deleteCategory(
            @RequestBody CategoryDTO categoryDTO) {

        apiProjectService.deleteCategory(categoryDTO);

        return ResponseEntity.noContent().build();
    }

    // Get all categories
    @GetMapping("/categories")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<CategoryDTO>> getAllCategories() {

        List<CategoryDTO> response = apiProjectService.getAllCategories();

        return ResponseEntity.ok(response);
    }


    // Delete framework from project
    @DeleteMapping("/frameworks")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> deleteFrameWork(
            @RequestBody FrameWorkDTO frameWorkDTO) {

        apiProjectService.deleteFrameWork(frameWorkDTO);

        return ResponseEntity.noContent().build();
    }

    // Get all frameworks
    @GetMapping("/frameworks")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<FrameWorkDTO>> getAllFrameWorks() {

        List<FrameWorkDTO> response = apiProjectService.getAllFrameWorks();

        return ResponseEntity.ok(response);
    }


    // Delete programming language from project
    @DeleteMapping("/programming-languages")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> deleteProgrammingLanguage(
            @RequestBody ProgrammingLanguageDTO pdto) {

        apiProjectService.deleteProgrammingLanguage(pdto);

        return ResponseEntity.noContent().build();
    }

    // Get all programming languages
    @GetMapping("/programming-languages")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<ProgrammingLanguageDTO>> getAllProgrammingLanguages() {

        List<ProgrammingLanguageDTO> response =
                apiProjectService.getAllProgrammingLanguages();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{projectId}/publish")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiProjectDTO> publishProject(@PathVariable Integer projectId) {
        return ResponseEntity.ok(apiProjectService.publish(projectId));
    }
}