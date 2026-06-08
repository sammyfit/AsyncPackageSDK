package com.supplierpkgmgmt.asyncpkg.dto;

/**
 * Immediate response for {@code POST /kbCreateTestPackage}.
 *
 * <pre>
 * {
 *    "requestId": "REQ12445",
 *    "status": "ACCEPTED"
 * }
 * </pre>
 */
public class CreatePackageResponse {

    private String requestId;
    private PackageStatus status;

    public CreatePackageResponse() {
    }

    public CreatePackageResponse(String requestId, PackageStatus status) {
        this.requestId = requestId;
        this.status = status;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public PackageStatus getStatus() {
        return status;
    }

    public void setStatus(PackageStatus status) {
        this.status = status;
    }
}
