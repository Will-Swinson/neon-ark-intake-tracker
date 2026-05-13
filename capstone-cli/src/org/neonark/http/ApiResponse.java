package org.neonark.http;

/**
 * Immutable value type holding an HTTP response from the backend.
 * Helper methods map common status codes to readable boolean checks,
 * keeping controller-style logic out of the CLI menu handlers.
 */
public record ApiResponse(int status, String body) {
    public boolean isSuccess() { return status >= 200 && status < 300; }
    public boolean isNotFound() { return status == 404; }
    public boolean isConflict()  { return status == 409; }
    public boolean isBadRequest(){ return status == 400; }
}
