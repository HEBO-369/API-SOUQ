package com.apisouq.backend.features.seller.controller;

import com.apisouq.backend.features.seller.dto.ApiEndPointDTO;
import com.apisouq.backend.features.seller.service.ApiEndPointService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/endpoints")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class ApiEndPointController {

    private final ApiEndPointService apiEndPointService;

    @PostMapping("/createEndpoint")
    public ResponseEntity<ApiEndPointDTO> createEndPoint(
            @RequestBody ApiEndPointDTO dto) {
System.out.println("hhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhhh");
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(apiEndPointService.createEndPoint(dto));
    }

    @PutMapping("/updateEndpoint")
    public ResponseEntity<ApiEndPointDTO> updateEndPoint(

            @RequestBody ApiEndPointDTO dto) {



        return ResponseEntity.ok(
                apiEndPointService.updateEndPoint(dto)
        );
    }

    @DeleteMapping("/deleteEndpoint{id}")
    public ResponseEntity<Void> deleteEndPoint(
            @PathVariable Integer id) {

        apiEndPointService.deleteEndPoint(id);

        return ResponseEntity.noContent().build();
    }
}