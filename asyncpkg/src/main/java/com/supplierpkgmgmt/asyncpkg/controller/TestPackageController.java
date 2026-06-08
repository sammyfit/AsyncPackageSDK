package com.supplierpkgmgmt.asyncpkg.controller;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.supplierpkgmgmt.asyncpkg.dto.CreatePackageRequest;
import com.supplierpkgmgmt.asyncpkg.dto.CreatePackageResponse;
import com.supplierpkgmgmt.asyncpkg.dto.GetPackageResponse;
import com.supplierpkgmgmt.asyncpkg.dto.PackageStatus;
import com.supplierpkgmgmt.asyncpkg.service.TestPackageService;

/**
 * REST endpoints for the async test-package workflow.
 *
 * <ul>
 *   <li>{@code POST /kbCreateTestPackage} – accept a request, create the folder + lock marker, and
 *       kick off async generation; responds {@code ACCEPTED} immediately.</li>
 *   <li>{@code GET /kbGetTestPackage/{requestId}} – report current status from the marker file.</li>
 * </ul>
 */
@RestController
public class TestPackageController {

    private final TestPackageService service;

    public TestPackageController(TestPackageService service) {
        this.service = service;
    }

    @PostMapping("/kbCreateTestPackage")
    public ResponseEntity<CreatePackageResponse> createTestPackage(
            @RequestBody CreatePackageRequest request) throws IOException {

        if (request.getRequestId() == null || request.getRequestId().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new CreatePackageResponse(request.getRequestId(), PackageStatus.FAILED));
        }

        CreatePackageResponse response = service.acceptCreation(request.getRequestId().trim());
        return ResponseEntity.accepted().body(response);
    }

    @GetMapping("/kbGetTestPackage/{requestId}")
    public ResponseEntity<GetPackageResponse> getTestPackage(@PathVariable String requestId) {
        GetPackageResponse response = service.getStatus(requestId);
        if (response.getStatus() == PackageStatus.NOT_FOUND) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(response);
    }
}
