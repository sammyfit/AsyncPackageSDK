package com.supplierpkgmgmt.asyncpkg.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.supplierpkgmgmt.asyncpkg.config.PackageProperties;
import com.supplierpkgmgmt.asyncpkg.dto.CreatePackageResponse;
import com.supplierpkgmgmt.asyncpkg.dto.GetPackageResponse;
import com.supplierpkgmgmt.asyncpkg.dto.PackageStatus;

/**
 * Coordinates the synchronous part of the workflow:
 * <ul>
 *   <li>on POST: create the {@code <requestId>} folder, drop the initial {@code .lck} marker, then
 *       kick off async generation and return {@code ACCEPTED} immediately;</li>
 *   <li>on GET: locate the folder and report status from the marker file's extension.</li>
 * </ul>
 */
@Service
public class TestPackageService {

    private static final Logger log = LoggerFactory.getLogger(TestPackageService.class);

    /** Marker filename rule: DDMMYYYYHHMMSS. */
    private static final DateTimeFormatter MARKER_NAME_FORMAT =
            DateTimeFormatter.ofPattern("ddMMyyyyHHmmss");

    private final PackageProperties properties;
    private final PackageGenerationService generationService;

    public TestPackageService(PackageProperties properties,
                              PackageGenerationService generationService) {
        this.properties = properties;
        this.generationService = generationService;
    }

    /**
     * Synchronously prepares the package folder and lock marker, then triggers async generation.
     *
     * @return an {@code ACCEPTED} response to return immediately to the caller
     */
    public CreatePackageResponse acceptCreation(String requestId) throws IOException {
        Path folder = resolvePackageFolder(requestId);
        Files.createDirectories(folder);

        String markerName = LocalDateTime.now().format(MARKER_NAME_FORMAT);
        Path lockFile = folder.resolve(markerName + MarkerFiles.EXT_LOCK);

        // 0 KB marker: creation has started and is in progress.
        if (!Files.exists(lockFile)) {
            Files.createFile(lockFile);
        }
        log.info("Accepted requestId={}, created folder {} with marker {}",
                requestId, folder, lockFile.getFileName());

        // Fire-and-forget; the request thread returns ACCEPTED right away.
        generationService.generatePackage(folder, markerName, requestId);

        return new CreatePackageResponse(requestId, PackageStatus.ACCEPTED);
    }

    /**
     * Reports the current status for a request by inspecting the marker file's extension.
     */
    public GetPackageResponse getStatus(String requestId) {
        Path folder = resolvePackageFolder(requestId);
        if (!Files.isDirectory(folder)) {
            return new GetPackageResponse(requestId, PackageStatus.NOT_FOUND, null);
        }

        Optional<String> markerExt = findMarkerExtension(folder);
        if (markerExt.isEmpty()) {
            // Folder exists but no marker file present.
            return new GetPackageResponse(requestId, PackageStatus.NOT_FOUND, null);
        }

        switch (markerExt.get()) {
            case MarkerFiles.EXT_READY:
                return new GetPackageResponse(requestId, PackageStatus.READY,
                        folder.toAbsolutePath().toString());
            case MarkerFiles.EXT_FAILED:
                return new GetPackageResponse(requestId, PackageStatus.FAILED, null);
            case MarkerFiles.EXT_LOCK:
            default:
                return new GetPackageResponse(requestId, PackageStatus.IN_PROGRESS, null);
        }
    }

    /** Resolves {@code <baseDirectory>/<requestId>}. */
    private Path resolvePackageFolder(String requestId) {
        return Paths.get(properties.getBaseDirectory(), requestId);
    }

    /** Finds the first marker file in the folder and returns its known extension, if any. */
    private Optional<String> findMarkerExtension(Path folder) {
        try (Stream<Path> files = Files.list(folder)) {
            return files
                    .map(p -> p.getFileName().toString().toLowerCase())
                    .map(name -> {
                        if (name.endsWith(MarkerFiles.EXT_READY)) {
                            return MarkerFiles.EXT_READY;
                        }
                        if (name.endsWith(MarkerFiles.EXT_FAILED)) {
                            return MarkerFiles.EXT_FAILED;
                        }
                        if (name.endsWith(MarkerFiles.EXT_LOCK)) {
                            return MarkerFiles.EXT_LOCK;
                        }
                        return null;
                    })
                    .filter(java.util.Objects::nonNull)
                    // If multiple markers somehow exist, prefer a terminal state over the lock.
                    .sorted((a, b) -> Integer.compare(rank(b), rank(a)))
                    .findFirst();
        } catch (IOException e) {
            log.error("Could not list marker files in {}", folder, e);
            return Optional.empty();
        }
    }

    /** Terminal states rank higher than the lock so they win if several markers coexist. */
    private int rank(String ext) {
        switch (ext) {
            case MarkerFiles.EXT_READY:
                return 2;
            case MarkerFiles.EXT_FAILED:
                return 2;
            case MarkerFiles.EXT_LOCK:
            default:
                return 1;
        }
    }
}
