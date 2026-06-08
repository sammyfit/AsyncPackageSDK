package com.supplierpkgmgmt.asyncpkg.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Response for {@code GET /kbGetTestPackage/{requestId}}.
 *
 * <pre>
 * {
 *    "requestId": "REQ12445",
 *    "status": "READY",
 *    "directory": "DIRECTORY_PATH"
 * }
 * </pre>
 *
 * {@code directory} is {@code null} unless the package is {@link PackageStatus#READY}.
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public class GetPackageResponse {

    private String requestId;
    private PackageStatus status;
    private String directory;

    public GetPackageResponse() {
    }

    public GetPackageResponse(String requestId, PackageStatus status, String directory) {
        this.requestId = requestId;
        this.status = status;
        this.directory = directory;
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

    public String getDirectory() {
        return directory;
    }

    public void setDirectory(String directory) {
        this.directory = directory;
    }
}
