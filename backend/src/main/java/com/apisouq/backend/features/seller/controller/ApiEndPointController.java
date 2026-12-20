package com.apisouq.backend.features.seller.controller;

import com.apisouq.backend.features.seller.dto.ApiEndPointDTO;
import com.apisouq.backend.features.seller.endpoint.dto.EndPointCard;
import com.apisouq.backend.features.seller.service.ApiEndPointService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/endpoints")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class ApiEndPointController {

    private final ApiEndPointService apiEndPointService;

//    @PostMapping("/createEndpoint")
//    public ResponseEntity<ApiEndPointDTO> updateEndPoint(
//            @RequestBody ApiEndPointDTO dto) {
//        return ResponseEntity
//                .status(HttpStatus.CREATED)
//                .body(apiEndPointService.createEndPoint(dto));
//    }

    @PutMapping("/updateEndpoint")
    public ResponseEntity<ApiEndPointDTO> updateEndPoint(

            @RequestBody ApiEndPointDTO dto) {



        return ResponseEntity.ok(
                apiEndPointService.updateEndPoint(dto)
        );
    }

    @DeleteMapping("/deleteEndpoint/{id}")
    public ResponseEntity<Void> deleteEndPoint(
            @PathVariable Integer id) {

        apiEndPointService.deleteEndPoint(id);

        return ResponseEntity.noContent().build();
    }
    @GetMapping("/getAllEndpointsOfProject/{projectId}")
    public ResponseEntity<List<EndPointCard>> getAllEndpointsOfProject(
            @PathVariable Integer projectId) {

        return ResponseEntity.ok(
                apiEndPointService.getAllEndpointsOfProject(projectId)
        );
    }

    @GetMapping("/getCertainEndPoint/{projectId}/{endPointId}")
    public ResponseEntity<ApiEndPointDTO> getCertainEndPoint(
            @PathVariable Integer projectId,
            @PathVariable Integer endPointId) {

        return ResponseEntity.ok(
                apiEndPointService.getCertainEndPoint(projectId, endPointId)
        );
    }

    @PostMapping("/initialize")
    @PreAuthorize("hasRole('USER')")
  public ResponseEntity< EndPointCard> initializeEndPoint(@RequestBody EndPointCard endPointCard){
      System.out.println("fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff");
        endPointCard=  apiEndPointService.initializeEndPoint(endPointCard);
      return ResponseEntity.status(HttpStatus.CREATED)
              .body(endPointCard);

    }
    
}