package com.campusconnect.controller;

import com.campusconnect.service.ExportImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * REST controller for Export/Import operations.
 */
@RestController
@RequestMapping("/api/v1/export")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasAnyRole('ADMIN', 'MODERATOR')")
public class ExportController {
    
    private final ExportImportService exportImportService;
    
    /**
     * Export all students to Excel
     */
    @GetMapping("/students")
    public ResponseEntity<byte[]> exportStudents(@RequestAttribute("collegeId") String collegeId) {
        try {
            byte[] excelData = exportImportService.exportStudentsToExcel(collegeId);
            
            String filename = "students_" + getTimestamp() + ".xlsx";
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excelData);
        } catch (Exception e) {
            log.error("Error exporting students", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Export placement report to Excel
     */
    @GetMapping("/placement-report")
    public ResponseEntity<byte[]> exportPlacementReport(@RequestAttribute("collegeId") String collegeId) {
        try {
            byte[] excelData = exportImportService.exportPlacementReport(collegeId);
            
            String filename = "placement_report_" + getTimestamp() + ".xlsx";
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excelData);
        } catch (Exception e) {
            log.error("Error exporting placement report", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Export job applications to Excel
     */
    @GetMapping("/applications")
    public ResponseEntity<byte[]> exportApplications(
            @RequestAttribute("collegeId") String collegeId,
            @RequestParam(required = false) Long jobDriveId) {
        try {
            byte[] excelData = exportImportService.exportApplications(collegeId, jobDriveId);
            
            String filename = "applications_" + getTimestamp() + ".xlsx";
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(excelData);
        } catch (Exception e) {
            log.error("Error exporting applications", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Import students from Excel
     */
    @PostMapping("/import/students")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExportImportService.ImportResult> importStudents(
            @RequestParam("file") MultipartFile file,
            @RequestAttribute("collegeId") String collegeId) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            ExportImportService.ImportResult result = exportImportService.importStudentsFromExcel(file, collegeId);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error importing students", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    private String getTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
    }
}
