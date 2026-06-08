package com.supplierpkgmgmt.asyncpkg.dto;

/**
 * Status values surfaced to clients, derived from the extension of the 0&nbsp;KB marker file.
 *
 * <ul>
 *   <li>{@code .lck}    -&gt; {@link #IN_PROGRESS}</li>
 *   <li>{@code .failed} -&gt; {@link #FAILED}</li>
 *   <li>{@code .ready}  -&gt; {@link #READY}</li>
 * </ul>
 */
public enum PackageStatus {
    ACCEPTED,
    IN_PROGRESS,
    READY,
    FAILED,
    NOT_FOUND
}
