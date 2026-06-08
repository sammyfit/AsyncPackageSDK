package com.supplierpkgmgmt.asyncpkg.dto;

/**
 * Request body for {@code POST /kbCreateTestPackage}.
 *
 * <pre>
 * {
 *    "requestId": "REQ12445",
 *    "scope": "CREATE"
 * }
 * </pre>
 */
public class CreatePackageRequest {

    private String requestId;
    private String scope;

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }
}
