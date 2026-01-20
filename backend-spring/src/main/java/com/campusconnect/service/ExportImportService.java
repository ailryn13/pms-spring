package com.campusconnect.service;

import com.campusconnect.model.Application;
import com.campusconnect.model.JobDrive;
import com.campusconnect.model.Student;
import com.campusconnect.repository.ApplicationRepository;
import com.campusconnect.repository.JobDriveRepository;
import com.campusconnect.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

/**
 * Service for Export/Import functionality.
 * Supports Excel (XLSX) format.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ExportImportService {
    
    private final StudentRepository studentRepository;
    private final JobDriveRepository jobDriveRepository;
    private final ApplicationRepository applicationRepository;
    
    /**
     * Export all students for a college to Excel
     */
    @Transactional(readOnly = true)
    public byte[] exportStudentsToExcel(String collegeId) throws IOException {
        List<Student> students = studentRepository.findByCollegeId(collegeId);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Students");
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID", "Full Name", "Email", "Mobile", "Branch", 
                "10th %", "12th %", "CGPA", "Active Backlogs", "History Backlogs",
                "Verified", "Placed", "Placement Status", "Placement Type",
                "Placed Company", "Offer CTC", "Gender", "Created At"
            };
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Create data rows
            int rowNum = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(student.getId());
                row.createCell(1).setCellValue(nullSafe(student.getFullName()));
                row.createCell(2).setCellValue(nullSafe(student.getEmail()));
                row.createCell(3).setCellValue(nullSafe(student.getMobileNumber()));
                row.createCell(4).setCellValue(nullSafe(student.getBranch()));
                setCellBigDecimal(row.createCell(5), student.getTenthPercentage());
                setCellBigDecimal(row.createCell(6), student.getTwelfthPercentage());
                setCellBigDecimal(row.createCell(7), student.getCurrentCgpa());
                row.createCell(8).setCellValue(student.getActiveBacklogs() != null ? student.getActiveBacklogs() : 0);
                row.createCell(9).setCellValue(student.getHistoryBacklogs() != null ? student.getHistoryBacklogs() : 0);
                row.createCell(10).setCellValue(Boolean.TRUE.equals(student.getIsVerified()) ? "Yes" : "No");
                row.createCell(11).setCellValue(Boolean.TRUE.equals(student.getIsPlaced()) ? "Yes" : "No");
                row.createCell(12).setCellValue(nullSafe(student.getPlacementStatus()));
                row.createCell(13).setCellValue(nullSafe(student.getPlacementType()));
                row.createCell(14).setCellValue(nullSafe(student.getPlacedCompany()));
                setCellBigDecimal(row.createCell(15), student.getOfferCtc());
                row.createCell(16).setCellValue(nullSafe(student.getGender()));
                row.createCell(17).setCellValue(student.getCreatedAt() != null ? student.getCreatedAt().toString() : "");
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
    
    /**
     * Export placement statistics to Excel
     */
    @Transactional(readOnly = true)
    public byte[] exportPlacementReport(String collegeId) throws IOException {
        List<Student> students = studentRepository.findByCollegeId(collegeId);
        List<JobDrive> jobDrives = jobDriveRepository.findByCollegeId(collegeId);
        
        try (Workbook workbook = new XSSFWorkbook()) {
            // Sheet 1: Placement Summary
            createPlacementSummarySheet(workbook, students, collegeId);
            
            // Sheet 2: Placed Students
            createPlacedStudentsSheet(workbook, students);
            
            // Sheet 3: Job Drives
            createJobDrivesSheet(workbook, jobDrives);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
    
    /**
     * Export job applications to Excel
     */
    @Transactional(readOnly = true)
    public byte[] exportApplications(String collegeId, Long jobDriveId) throws IOException {
        List<Application> applications;
        if (jobDriveId != null) {
            applications = applicationRepository.findByJobDriveId(jobDriveId);
        } else {
            applications = applicationRepository.findByCollegeId(collegeId);
        }
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Applications");
            
            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "Application ID", "Student Name", "Student Email", "Job Title",
                "Company", "Status", "Applied At", "Updated At"
            };
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // Create data rows
            int rowNum = 1;
            for (Application app : applications) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(app.getId());
                row.createCell(1).setCellValue(app.getStudent() != null ? app.getStudent().getFullName() : "");
                row.createCell(2).setCellValue(app.getStudent() != null ? app.getStudent().getEmail() : "");
                row.createCell(3).setCellValue(app.getJobDrive() != null ? app.getJobDrive().getJobTitle() : "");
                row.createCell(4).setCellValue(app.getJobDrive() != null ? app.getJobDrive().getCompanyName() : "");
                row.createCell(5).setCellValue(app.getStatus() != null ? app.getStatus().name() : "");
                row.createCell(6).setCellValue(app.getCreatedAt() != null ? app.getCreatedAt().toString() : "");
                row.createCell(7).setCellValue(app.getUpdatedAt() != null ? app.getUpdatedAt().toString() : "");
            }
            
            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
    
    /**
     * Import students from Excel
     */
    public ImportResult importStudentsFromExcel(MultipartFile file, String collegeId) throws IOException {
        ImportResult result = new ImportResult();
        
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            // Skip header row
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    String email = getCellStringValue(row.getCell(2)); // Email column
                    if (email == null || email.isBlank()) {
                        result.addError(i, "Email is required");
                        continue;
                    }
                    
                    // Check if student already exists
                    Optional<Student> existing = studentRepository.findByEmailAndCollegeId(email, collegeId);
                    if (existing.isPresent()) {
                        result.addSkipped(i, "Student already exists: " + email);
                        continue;
                    }
                    
                    Student student = Student.builder()
                            .fullName(getCellStringValue(row.getCell(1)))
                            .email(email)
                            .mobileNumber(getCellStringValue(row.getCell(3)))
                            .branch(getCellStringValue(row.getCell(4)))
                            .tenthPercentage(getCellBigDecimal(row.getCell(5)))
                            .twelfthPercentage(getCellBigDecimal(row.getCell(6)))
                            .currentCgpa(getCellBigDecimal(row.getCell(7)))
                            .activeBacklogs(getCellIntValue(row.getCell(8)))
                            .historyBacklogs(getCellIntValue(row.getCell(9)))
                            .collegeId(collegeId)
                            .isVerified(false)
                            .isPlaced(false)
                            .build();
                    
                    studentRepository.save(student);
                    result.addSuccess();
                } catch (Exception e) {
                    result.addError(i, "Error processing row: " + e.getMessage());
                }
            }
        }
        
        return result;
    }
    
    // Helper methods
    private void createPlacementSummarySheet(Workbook workbook, List<Student> students, String collegeId) {
        Sheet sheet = workbook.createSheet("Summary");
        
        long total = students.size();
        long placed = students.stream().filter(s -> Boolean.TRUE.equals(s.getIsPlaced())).count();
        long verified = students.stream().filter(s -> Boolean.TRUE.equals(s.getIsVerified())).count();
        
        int rowNum = 0;
        createSummaryRow(sheet, rowNum++, "Total Students", String.valueOf(total));
        createSummaryRow(sheet, rowNum++, "Verified Students", String.valueOf(verified));
        createSummaryRow(sheet, rowNum++, "Placed Students", String.valueOf(placed));
        createSummaryRow(sheet, rowNum++, "Placement Rate", String.format("%.2f%%", total > 0 ? (placed * 100.0 / total) : 0));
        
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }
    
    private void createPlacedStudentsSheet(Workbook workbook, List<Student> students) {
        Sheet sheet = workbook.createSheet("Placed Students");
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Name", "Email", "Branch", "Company", "CTC (LPA)", "Placement Type"};
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        int rowNum = 1;
        for (Student student : students) {
            if (!Boolean.TRUE.equals(student.getIsPlaced())) continue;
            
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(nullSafe(student.getFullName()));
            row.createCell(1).setCellValue(nullSafe(student.getEmail()));
            row.createCell(2).setCellValue(nullSafe(student.getBranch()));
            row.createCell(3).setCellValue(nullSafe(student.getPlacedCompany()));
            setCellBigDecimal(row.createCell(4), student.getOfferCtc());
            row.createCell(5).setCellValue(nullSafe(student.getPlacementType()));
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    private void createJobDrivesSheet(Workbook workbook, List<JobDrive> jobDrives) {
        Sheet sheet = workbook.createSheet("Job Drives");
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Company", "Job Title", "Location", "Package (LPA)", "Status", "Applications", "Drive Date"};
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        int rowNum = 1;
        for (JobDrive drive : jobDrives) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(nullSafe(drive.getCompanyName()));
            row.createCell(1).setCellValue(nullSafe(drive.getJobTitle()));
            row.createCell(2).setCellValue(nullSafe(drive.getLocation()));
            setCellBigDecimal(row.createCell(3), drive.getSalary());
            row.createCell(4).setCellValue(drive.getStatus() != null ? drive.getStatus().name() : "");
            row.createCell(5).setCellValue(drive.getApplicationCount() != null ? drive.getApplicationCount() : 0);
            row.createCell(6).setCellValue(drive.getDriveDate() != null ? drive.getDriveDate().toString() : "");
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    private void createSummaryRow(Sheet sheet, int rowNum, String label, String value) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(label);
        row.createCell(1).setCellValue(value);
    }
    
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
    
    private String nullSafe(String value) {
        return value != null ? value : "";
    }
    
    private void setCellBigDecimal(Cell cell, BigDecimal value) {
        if (value != null) {
            cell.setCellValue(value.doubleValue());
        }
    }
    
    private String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> null;
        };
    }
    
    private BigDecimal getCellBigDecimal(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case NUMERIC -> BigDecimal.valueOf(cell.getNumericCellValue());
            case STRING -> {
                try {
                    yield new BigDecimal(cell.getStringCellValue());
                } catch (NumberFormatException e) {
                    yield null;
                }
            }
            default -> null;
        };
    }
    
    private Integer getCellIntValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case NUMERIC -> (int) cell.getNumericCellValue();
            case STRING -> {
                try {
                    yield Integer.parseInt(cell.getStringCellValue());
                } catch (NumberFormatException e) {
                    yield null;
                }
            }
            default -> null;
        };
    }
    
    /**
     * Result of import operation
     */
    public static class ImportResult {
        private int successCount = 0;
        private List<String> errors = new ArrayList<>();
        private List<String> skipped = new ArrayList<>();
        
        public void addSuccess() {
            successCount++;
        }
        
        public void addError(int row, String message) {
            errors.add("Row " + row + ": " + message);
        }
        
        public void addSkipped(int row, String message) {
            skipped.add("Row " + row + ": " + message);
        }
        
        public int getSuccessCount() {
            return successCount;
        }
        
        public List<String> getErrors() {
            return errors;
        }
        
        public List<String> getSkipped() {
            return skipped;
        }
        
        public int getTotalProcessed() {
            return successCount + errors.size() + skipped.size();
        }
    }
}
