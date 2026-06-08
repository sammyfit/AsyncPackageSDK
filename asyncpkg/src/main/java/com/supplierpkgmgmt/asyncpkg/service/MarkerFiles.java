package com.supplierpkgmgmt.asyncpkg.service;

/**
 * Extensions of the 0&nbsp;KB marker file whose name follows the {@code DDMMYYYYHHMMSS} rule and
 * whose extension carries the current request status.
 */
public final class MarkerFiles {

    /** Creation started / in progress. */
    public static final String EXT_LOCK = ".lck";

    /** Generation completed successfully. */
    public static final String EXT_READY = ".ready";

    /** Generation failed. */
    public static final String EXT_FAILED = ".failed";

    private MarkerFiles() {
    }
}
