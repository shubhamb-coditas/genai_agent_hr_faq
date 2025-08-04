package com.example.hrfqachatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class HrToolsService {
    
    private static final Logger logger = LoggerFactory.getLogger(HrToolsService.class);
    
    // Simulated employee database
    private final Map<String, EmployeeData> employeeDatabase = new HashMap<>();
    private final Random random = new Random();
    
    public HrToolsService() {
        logger.info("Initializing HrToolsService with sample employee data...");
        // Initialize with sample employee data
        initializeSampleData();
        logger.info("HrToolsService initialized with {} employees", employeeDatabase.size());
    }
    
    /**
     * Tool 1: Calculate Leave Balance
     */
    public String calculateLeaveBalance(String employeeId, String leaveType) {
        logger.info("🛠️ Tool: calculateLeaveBalance - Employee: {}, Leave Type: {}", employeeId, leaveType);
        
        EmployeeData employee = employeeDatabase.get(employeeId);
        if (employee == null) {
            logger.warn("❌ Employee not found: {}", employeeId);
            return "Employee not found. Please check the employee ID.";
        }
        
        logger.debug("Found employee: {} ({})", employeeId, employee.getName());
        
        switch (leaveType.toLowerCase()) {
            case "annual":
                logger.debug("Annual leave balance for {}: {} days", employeeId, employee.getAnnualLeaveBalance());
                return String.format("Employee %s has %d days of annual leave remaining.", 
                    employeeId, employee.getAnnualLeaveBalance());
            case "sick":
                logger.debug("Sick leave balance for {}: {} days", employeeId, employee.getSickLeaveBalance());
                return String.format("Employee %s has %d days of sick leave remaining.", 
                    employeeId, employee.getSickLeaveBalance());
            case "maternity":
                logger.debug("Maternity leave balance for {}: {} weeks", employeeId, employee.getMaternityLeaveBalance());
                return String.format("Employee %s has %d weeks of maternity leave remaining.", 
                    employeeId, employee.getMaternityLeaveBalance());
            case "paternity":
                logger.debug("Paternity leave balance for {}: {} weeks", employeeId, employee.getPaternityLeaveBalance());
                return String.format("Employee %s has %d weeks of paternity leave remaining.", 
                    employeeId, employee.getPaternityLeaveBalance());
            default:
                logger.warn("Invalid leave type requested: {}", leaveType);
                return "Invalid leave type. Please specify: annual, sick, maternity, or paternity.";
        }
    }
    
    /**
     * Tool 2: Calculate Salary with Benefits
     */
    public String calculateSalaryWithBenefits(String employeeId) {
        logger.info("🛠️ Tool: calculateSalaryWithBenefits - Employee: {}", employeeId);
        
        EmployeeData employee = employeeDatabase.get(employeeId);
        if (employee == null) {
            logger.warn("❌ Employee not found: {}", employeeId);
            return "Employee not found. Please check the employee ID.";
        }
        
        logger.debug("Calculating benefits for employee: {} (Base Salary: ${})", employeeId, employee.getBaseSalary());
        
        double baseSalary = employee.getBaseSalary();
        double healthInsurance = baseSalary * 0.08; // 8% of salary
        double dentalInsurance = baseSalary * 0.02; // 2% of salary
        double lifeInsurance = baseSalary * 0.01; // 1% of salary
        double totalBenefits = healthInsurance + dentalInsurance + lifeInsurance;
        double totalCompensation = baseSalary + totalBenefits;
        
        logger.debug("Benefits calculation for {}: Health=${}, Dental=${}, Life=${}, Total=${}", 
            employeeId, healthInsurance, dentalInsurance, lifeInsurance, totalBenefits);
        
        return String.format("""
            Salary Breakdown for Employee %s:
            - Base Salary: $%.2f
            - Health Insurance: $%.2f
            - Dental Insurance: $%.2f
            - Life Insurance: $%.2f
            - Total Benefits: $%.2f
            - Total Compensation: $%.2f
            """, employeeId, baseSalary, healthInsurance, dentalInsurance, 
            lifeInsurance, totalBenefits, totalCompensation);
    }
    
    /**
     * Tool 3: Check Working Hours Compliance
     */
    public String checkWorkingHoursCompliance(String employeeId, int hoursWorked) {
        logger.info("🛠️ Tool: checkWorkingHoursCompliance - Employee: {}, Hours: {}", employeeId, hoursWorked);
        
        EmployeeData employee = employeeDatabase.get(employeeId);
        if (employee == null) {
            logger.warn("❌ Employee not found: {}", employeeId);
            return "Employee not found. Please check the employee ID.";
        }
        
        logger.debug("Checking hours compliance for employee: {} (Base Salary: ${})", employeeId, employee.getBaseSalary());
        
        int standardHours = 40;
        int overtimeHours = Math.max(0, hoursWorked - standardHours);
        double overtimeRate = 1.5;
        double overtimePay = overtimeHours * (employee.getBaseSalary() / 2080) * overtimeRate;
        
        logger.debug("Hours analysis for {}: Standard={}, Worked={}, Overtime={}, OvertimePay=${}", 
            employeeId, standardHours, hoursWorked, overtimeHours, overtimePay);
        
        if (hoursWorked > 40) {
            return String.format("""
                Working Hours Report for Employee %s:
                - Hours Worked: %d
                - Standard Hours: %d
                - Overtime Hours: %d
                - Overtime Pay: $%.2f
                - Note: Overtime hours exceed standard workweek
                """, employeeId, hoursWorked, standardHours, overtimeHours, overtimePay);
        } else {
            return String.format("""
                Working Hours Report for Employee %s:
                - Hours Worked: %d
                - Standard Hours: %d
                - Status: Within standard workweek
                """, employeeId, hoursWorked, standardHours);
        }
    }
    
    /**
     * Tool 4: Calculate Training Budget Remaining
     */
    public String calculateTrainingBudgetRemaining(String employeeId) {
        logger.info("🛠️ Tool: calculateTrainingBudgetRemaining - Employee: {}", employeeId);
        
        EmployeeData employee = employeeDatabase.get(employeeId);
        if (employee == null) {
            logger.warn("❌ Employee not found: {}", employeeId);
            return "Employee not found. Please check the employee ID.";
        }
        
        logger.debug("Calculating training budget for employee: {} (Used: ${})", employeeId, employee.getTrainingBudgetUsed());
        
        double annualBudget = 1000.0;
        double usedBudget = employee.getTrainingBudgetUsed();
        double remainingBudget = annualBudget - usedBudget;
        double utilization = (usedBudget / annualBudget) * 100;
        
        logger.debug("Training budget for {}: Annual=${}, Used=${}, Remaining=${}, Utilization={}%", 
            employeeId, annualBudget, usedBudget, remainingBudget, utilization);
        
        return String.format("""
            Training Budget for Employee %s:
            - Annual Budget: $%.2f
            - Used Budget: $%.2f
            - Remaining Budget: $%.2f
            - Utilization: %.1f%%
            """, employeeId, annualBudget, usedBudget, remainingBudget, utilization);
    }
    
    /**
     * Tool 5: Generate Leave Request
     */
    public String generateLeaveRequest(String employeeId, String leaveType, 
                                     String startDate, String endDate, String reason) {
        logger.info("🛠️ Tool: generateLeaveRequest - Employee: {}, Type: {}, Dates: {} to {}", 
            employeeId, leaveType, startDate, endDate);
        
        EmployeeData employee = employeeDatabase.get(employeeId);
        if (employee == null) {
            logger.warn("❌ Employee not found: {}", employeeId);
            return "Employee not found. Please check the employee ID.";
        }
        
        logger.debug("Generating leave request for employee: {} ({})", employeeId, employee.getName());
        
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        long daysRequested = ChronoUnit.DAYS.between(start, end) + 1;
        
        String requestId = "LR-" + System.currentTimeMillis();
        
        logger.debug("Leave request details: ID={}, Days={}, Reason={}", requestId, daysRequested, reason);
        
        return String.format("""
            Leave Request Generated:
            - Request ID: %s
            - Employee ID: %s
            - Employee Name: %s
            - Leave Type: %s
            - Start Date: %s
            - End Date: %s
            - Days Requested: %d
            - Reason: %s
            - Status: Pending Approval
            - Note: Please submit this request to your manager for approval
            """, requestId, employeeId, employee.getName(), leaveType, 
            startDate, endDate, daysRequested, reason);
    }
    
    /**
     * Tool 6: Check Remote Work Eligibility
     */
    public String checkRemoteWorkEligibility(String employeeId) {
        logger.info("🛠️ Tool: checkRemoteWorkEligibility - Employee: {}", employeeId);
        
        EmployeeData employee = employeeDatabase.get(employeeId);
        if (employee == null) {
            logger.warn("❌ Employee not found: {}", employeeId);
            return "Employee not found. Please check the employee ID.";
        }
        
        logger.debug("Checking remote work eligibility for employee: {} (Performance: {}/5)", 
            employeeId, employee.getPerformanceRating());
        
        boolean hasHomeOffice = employee.isHasHomeOffice();
        boolean hasInternet = employee.isHasInternet();
        int performanceRating = employee.getPerformanceRating();
        
        logger.debug("Remote work criteria for {}: HomeOffice={}, Internet={}, Performance={}", 
            employeeId, hasHomeOffice, hasInternet, performanceRating);
        
        if (hasHomeOffice && hasInternet && performanceRating >= 3) {
            logger.debug("Employee {} is ELIGIBLE for remote work", employeeId);
            return String.format("""
                Remote Work Eligibility for Employee %s:
                - Home Office Setup: ✅ Available
                - Internet Connection: ✅ Available
                - Performance Rating: %d/5 ✅ Meets requirement
                - Remote Work Status: ELIGIBLE
                - Maximum Remote Days: 3 days per week
                """, employeeId, performanceRating);
        } else {
            logger.debug("Employee {} is NOT ELIGIBLE for remote work", employeeId);
            return String.format("""
                Remote Work Eligibility for Employee %s:
                - Home Office Setup: %s
                - Internet Connection: %s
                - Performance Rating: %d/5
                - Remote Work Status: NOT ELIGIBLE
                - Reason: Does not meet all requirements
                """, employeeId, 
                hasHomeOffice ? "✅ Available" : "❌ Not available",
                hasInternet ? "✅ Available" : "❌ Not available",
                performanceRating);
        }
    }
    
    /**
     * Tool 7: Calculate Performance Bonus
     */
    public String calculatePerformanceBonus(String employeeId) {
        logger.info("🛠️ Tool: calculatePerformanceBonus - Employee: {}", employeeId);
        
        EmployeeData employee = employeeDatabase.get(employeeId);
        if (employee == null) {
            logger.warn("❌ Employee not found: {}", employeeId);
            return "Employee not found. Please check the employee ID.";
        }
        
        logger.debug("Calculating performance bonus for employee: {} (Rating: {}/5, Salary: ${})", 
            employeeId, employee.getPerformanceRating(), employee.getBaseSalary());
        
        int performanceRating = employee.getPerformanceRating();
        double baseSalary = employee.getBaseSalary();
        double bonusPercentage = 0.0;
        
        switch (performanceRating) {
            case 5: bonusPercentage = 0.15; break; // 15% for exceptional
            case 4: bonusPercentage = 0.10; break; // 10% for above average
            case 3: bonusPercentage = 0.05; break; // 5% for average
            case 2: bonusPercentage = 0.02; break; // 2% for below average
            default: bonusPercentage = 0.0; break; // 0% for poor
        }
        
        double bonusAmount = baseSalary * bonusPercentage;
        
        logger.debug("Performance bonus for {}: Rating={}, Percentage={}%, Amount=${}", 
            employeeId, performanceRating, bonusPercentage * 100, bonusAmount);
        
        return String.format("""
            Performance Bonus Calculation for Employee %s:
            - Performance Rating: %d/5
            - Base Salary: $%.2f
            - Bonus Percentage: %.1f%%
            - Bonus Amount: $%.2f
            - Performance Level: %s
            """, employeeId, performanceRating, baseSalary, 
            bonusPercentage * 100, bonusAmount, getPerformanceLevel(performanceRating));
    }
    
    private String getPerformanceLevel(int rating) {
        switch (rating) {
            case 5: return "Exceptional";
            case 4: return "Above Average";
            case 3: return "Average";
            case 2: return "Below Average";
            default: return "Poor";
        }
    }
    
    private void initializeSampleData() {
        logger.info("📊 Initializing sample employee data...");
        
        employeeDatabase.put("EMP001", new EmployeeData("John Smith", 75000, 15, 8, 12, 2, 300, 3, true, true));
        employeeDatabase.put("EMP002", new EmployeeData("Sarah Johnson", 85000, 20, 5, 12, 2, 150, 4, true, true));
        employeeDatabase.put("EMP003", new EmployeeData("Mike Davis", 65000, 10, 10, 12, 2, 800, 2, false, true));
        employeeDatabase.put("EMP004", new EmployeeData("Lisa Wilson", 90000, 25, 3, 12, 2, 50, 5, true, true));
        employeeDatabase.put("EMP005", new EmployeeData("David Brown", 70000, 18, 7, 12, 2, 200, 3, true, false));
        
        logger.info("✅ Sample data initialized with {} employees", employeeDatabase.size());
        logger.debug("Employee IDs: {}", employeeDatabase.keySet());
    }
    
    // Inner class to represent employee data
    private static class EmployeeData {
        private final String name;
        private final double baseSalary;
        private final int annualLeaveBalance;
        private final int sickLeaveBalance;
        private final int maternityLeaveBalance;
        private final int paternityLeaveBalance;
        private final double trainingBudgetUsed;
        private final int performanceRating;
        private final boolean hasHomeOffice;
        private final boolean hasInternet;
        
        public EmployeeData(String name, double baseSalary, int annualLeaveBalance, 
                          int sickLeaveBalance, int maternityLeaveBalance, int paternityLeaveBalance,
                          double trainingBudgetUsed, int performanceRating, 
                          boolean hasHomeOffice, boolean hasInternet) {
            this.name = name;
            this.baseSalary = baseSalary;
            this.annualLeaveBalance = annualLeaveBalance;
            this.sickLeaveBalance = sickLeaveBalance;
            this.maternityLeaveBalance = maternityLeaveBalance;
            this.paternityLeaveBalance = paternityLeaveBalance;
            this.trainingBudgetUsed = trainingBudgetUsed;
            this.performanceRating = performanceRating;
            this.hasHomeOffice = hasHomeOffice;
            this.hasInternet = hasInternet;
        }
        
        // Getters
        public String getName() { return name; }
        public double getBaseSalary() { return baseSalary; }
        public int getAnnualLeaveBalance() { return annualLeaveBalance; }
        public int getSickLeaveBalance() { return sickLeaveBalance; }
        public int getMaternityLeaveBalance() { return maternityLeaveBalance; }
        public int getPaternityLeaveBalance() { return paternityLeaveBalance; }
        public double getTrainingBudgetUsed() { return trainingBudgetUsed; }
        public int getPerformanceRating() { return performanceRating; }
        public boolean isHasHomeOffice() { return hasHomeOffice; }
        public boolean isHasInternet() { return hasInternet; }
    }
} 