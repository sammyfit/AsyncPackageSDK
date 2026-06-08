package com.supplierpkgmgmt.asyncpkg.service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Performs the long-running package generation off the request thread.
 *
 * <p>While work is in progress the marker file keeps its {@code .lck} extension. On success it is
 * renamed to {@code .ready}; on any failure it is renamed to {@code .failed}. The GET endpoint reads
 * that extension to report status.
 */
@Service
public class PackageGenerationService {

    private static final Logger log = LoggerFactory.getLogger(PackageGenerationService.class);

    /** The two excel files that make up a test package. */
    private static final String[] EXCEL_FILES = {"TestPackage_1.xlsx", "TestPackage_2.xlsx"};

    /**
     * Generates the excel files for a package and flips the marker file to its terminal extension.
     *
     * @param folder     the {@code <requestId>} package folder
     * @param markerName the base marker name (e.g. {@code 08062026143000}) without extension
     * @param requestId  the request id, used for logging
     */
    @Async("packageTaskExecutor")
    public void generatePackage(Path folder, String markerName, String requestId) {
        Path lockFile = folder.resolve(markerName + MarkerFiles.EXT_LOCK);
        try {
            log.info("Starting package generation for requestId={} in {}", requestId, folder);

            for (String fileName : EXCEL_FILES) {
                writeExcelFile(folder.resolve(fileName), requestId, fileName);
            }

            Path readyFile = folder.resolve(markerName + MarkerFiles.EXT_READY);
            Files.move(lockFile, readyFile, StandardCopyOption.ATOMIC_MOVE);
            log.info("Package generation completed for requestId={} -> {}", requestId, readyFile);
        } catch (Exception ex) {
            log.error("Package generation failed for requestId={}", requestId, ex);
            markFailed(folder, markerName, lockFile);
        }
    }

    /** Renames the {@code .lck} marker to {@code .failed}; best-effort. */
    private void markFailed(Path folder, String markerName, Path lockFile) {
        try {
            Path failedFile = folder.resolve(markerName + MarkerFiles.EXT_FAILED);
            if (Files.exists(lockFile)) {
                Files.move(lockFile, failedFile, StandardCopyOption.ATOMIC_MOVE);
            } else {
                // Lock file was already consumed/missing; still leave a failure marker behind.
                Files.createFile(failedFile);
            }
        } catch (IOException ioe) {
            log.error("Could not write .failed marker for {}", folder, ioe);
        }
    }

    /** Writes a minimal but valid .xlsx workbook so the package contains real excel files. */
    private void writeExcelFile(Path target, String requestId, String fileName) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("TestData");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("RequestId");
            header.createCell(1).setCellValue("FileName");
            header.createCell(2).setCellValue("GeneratedColumn");

            Row data = sheet.createRow(1);
            data.createCell(0).setCellValue(requestId);
            data.createCell(1).setCellValue(fileName);
            Cell c = data.createCell(2);
            c.setCellValue("sample-value");

            try (OutputStream out = Files.newOutputStream(target)) {
                workbook.write(out);
            }
        }
        log.debug("Wrote excel file {}", target);
    }
}
