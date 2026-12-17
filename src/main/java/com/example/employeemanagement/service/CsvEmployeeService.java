package com.example.employeemanagement.service;

import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.EmployeeId;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class CsvEmployeeService {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final EmployeeRepository repository;

    public CsvEmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UploadResult upload(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a non-empty CSV file.");
        }
        if (file.getOriginalFilename() == null
                || !file.getOriginalFilename().toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("Only .csv files are supported.");
        }

        int inserted = 0;
        int rejected = 0;
        List<String> errors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String header = reader.readLine();
            if (header == null || !header.replace("\uFEFF", "").trim()
                    .equalsIgnoreCase("employee_id,department_code,employee_name,email,salary")) {
                throw new IllegalArgumentException(
                        "CSV header must be: employee_id,department_code,employee_name,email,salary");
            }

            String line;
            int rowNumber = 1;
            while ((line = reader.readLine()) != null) {
                rowNumber++;
                if (line.isBlank()) {
                    continue;
                }

                try {
                    String[] columns = line.split(",", -1);
                    if (columns.length != 5) {
                        throw new IllegalArgumentException("Expected exactly 5 columns.");
                    }

                    Long employeeId = Long.parseLong(columns[0].trim());
                    String departmentCode = columns[1].trim();
                    String employeeName = columns[2].trim();
                    String email = columns[3].trim();
                    BigDecimal salary = new BigDecimal(columns[4].trim());

                    if (employeeId <= 0 || departmentCode.isBlank() || employeeName.isBlank()) {
                        throw new IllegalArgumentException("Employee ID, department code and name are required.");
                    }
                    if (!EMAIL_PATTERN.matcher(email).matches()) {
                        throw new IllegalArgumentException("Invalid email address.");
                    }
                    if (salary.signum() < 0) {
                        throw new IllegalArgumentException("Salary cannot be negative.");
                    }

                    EmployeeId id = new EmployeeId(employeeId, departmentCode);
                    if (repository.existsById(id)) {
                        throw new IllegalArgumentException("Composite key already exists in database.");
                    }
                    if (repository.existsByEmail(email)) {
                        throw new IllegalArgumentException("Email already exists in database.");
                    }

                    repository.save(new Employee(id, employeeName, email, salary));
                    inserted++;
                } catch (RuntimeException ex) {
                    rejected++;
                    errors.add("Row " + rowNumber + ": " + ex.getMessage());
                }
            }
        }

        return new UploadResult(inserted, rejected, errors);
    }

    public record UploadResult(int insertedCount, int rejectedCount, List<String> errors) {
    }
}
