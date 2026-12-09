package com.apisouq.backend.features.marktplace.controller;

import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.marktplace.dto.ApiCardDto;
import com.apisouq.backend.features.marktplace.dto.ApiFilterRequest;
import com.apisouq.backend.features.marktplace.dto.FilterOptionsDto;
import com.apisouq.backend.features.marktplace.service.FilterOptionsService;
import com.apisouq.backend.features.marktplace.service.MarketPlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class MarketPlaceController {

    private final MarketPlaceService marketPlaceService;
    private final FilterOptionsService filterOptionsService;

    @GetMapping
    public ResponseEntity<Page<ApiCardDto>> getProjects(
            @ModelAttribute ApiFilterRequest filter,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(marketPlaceService.searchApis(filter, pageable));
    }

    @GetMapping("/filters")
    public ResponseEntity<FilterOptionsDto> getFilterOptions() {
        return ResponseEntity.ok(filterOptionsService.getFilterOptions());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        return buildBadRequest(ex.getMessage());
    }

    @ExceptionHandler({BindException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> handleInvalidParameterType(Exception ex) {
        return buildBadRequest("Invalid filter parameter format");
    }

    private ResponseEntity<ErrorResponse> buildBadRequest(String message) {
        ErrorResponse body = new ErrorResponse(
                Instant.now().toString(),
                HttpStatus.BAD_REQUEST.value(),
                "Bad Request",
                message != null ? message : "Invalid request parameters"
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    public record ErrorResponse(String timestamp, int status, String error, String message) {}

    @GetMapping("/mine")
    public ResponseEntity<Page<ApiCardDto>> getMyProjects(
            @AuthenticationPrincipal UserEntity currentUser,
            @ModelAttribute ApiFilterRequest filter,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(marketPlaceService.getMyProjects(currentUser.getId(),filter, pageable));
    }


    @GetMapping("/subscribed")
    public ResponseEntity<Page<ApiCardDto>> getMySubscribedProjects(
            @AuthenticationPrincipal UserEntity currentUser,
            @ModelAttribute ApiFilterRequest filter,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(marketPlaceService.getSubscribedProjects(currentUser.getId(),filter, pageable));
    }
}