package com.example.hrfqachatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ToolRegistry {
    
    private static final Logger logger = LoggerFactory.getLogger(ToolRegistry.class);
    
    private final HrToolsService hrToolsService;
    private final Map<String, ToolFunction> availableTools;
    
    @Autowired
    public ToolRegistry(HrToolsService hrToolsService) {
        this.hrToolsService = hrToolsService;
        this.availableTools = new HashMap<>();
        logger.info("Initializing ToolRegistry...");
        registerTools();
        logger.info("ToolRegistry initialized with {} tools", availableTools.size());
    }
    
    /**
     * Register all available tools
     */
    private void registerTools() {
        logger.info("🔧 Registering HR tools...");
        
        // Tool 1: Calculate Leave Balance
        logger.debug("Registering tool: calculate_leave_balance");
        availableTools.put("calculate_leave_balance", new ToolFunction(
            "calculate_leave_balance",
            "Calculate remaining leave balance for an employee",
            "employee_id,leave_type",
            (params) -> {
                logger.debug("Executing calculate_leave_balance with params: {}", params);
                String employeeId = params.get("employee_id");
                String leaveType = params.get("leave_type");
                return hrToolsService.calculateLeaveBalance(employeeId, leaveType);
            }
        ));
        
        // Tool 2: Calculate Salary with Benefits
        logger.debug("Registering tool: calculate_salary_benefits");
        availableTools.put("calculate_salary_benefits", new ToolFunction(
            "calculate_salary_benefits",
            "Calculate total salary including all benefits",
            "employee_id",
            (params) -> {
                logger.debug("Executing calculate_salary_benefits with params: {}", params);
                String employeeId = params.get("employee_id");
                return hrToolsService.calculateSalaryWithBenefits(employeeId);
            }
        ));
        
        // Tool 3: Check Working Hours Compliance
        logger.debug("Registering tool: check_working_hours");
        availableTools.put("check_working_hours", new ToolFunction(
            "check_working_hours",
            "Check if working hours comply with company policy and calculate overtime",
            "employee_id,hours_worked",
            (params) -> {
                logger.debug("Executing check_working_hours with params: {}", params);
                String employeeId = params.get("employee_id");
                int hoursWorked = Integer.parseInt(params.get("hours_worked"));
                return hrToolsService.checkWorkingHoursCompliance(employeeId, hoursWorked);
            }
        ));
        
        // Tool 4: Calculate Training Budget
        logger.debug("Registering tool: calculate_training_budget");
        availableTools.put("calculate_training_budget", new ToolFunction(
            "calculate_training_budget",
            "Calculate remaining training budget for an employee",
            "employee_id",
            (params) -> {
                logger.debug("Executing calculate_training_budget with params: {}", params);
                String employeeId = params.get("employee_id");
                return hrToolsService.calculateTrainingBudgetRemaining(employeeId);
            }
        ));
        
        // Tool 5: Generate Leave Request
        logger.debug("Registering tool: generate_leave_request");
        availableTools.put("generate_leave_request", new ToolFunction(
            "generate_leave_request",
            "Generate a formal leave request with all details",
            "employee_id,leave_type,start_date,end_date,reason",
            (params) -> {
                logger.debug("Executing generate_leave_request with params: {}", params);
                String employeeId = params.get("employee_id");
                String leaveType = params.get("leave_type");
                String startDate = params.get("start_date");
                String endDate = params.get("end_date");
                String reason = params.get("reason");
                return hrToolsService.generateLeaveRequest(employeeId, leaveType, startDate, endDate, reason);
            }
        ));
        
        // Tool 6: Check Remote Work Eligibility
        logger.debug("Registering tool: check_remote_work_eligibility");
        availableTools.put("check_remote_work_eligibility", new ToolFunction(
            "check_remote_work_eligibility",
            "Check if an employee is eligible for remote work",
            "employee_id",
            (params) -> {
                logger.debug("Executing check_remote_work_eligibility with params: {}", params);
                String employeeId = params.get("employee_id");
                return hrToolsService.checkRemoteWorkEligibility(employeeId);
            }
        ));
        
        // Tool 7: Calculate Performance Bonus
        logger.debug("Registering tool: calculate_performance_bonus");
        availableTools.put("calculate_performance_bonus", new ToolFunction(
            "calculate_performance_bonus",
            "Calculate performance bonus based on employee rating",
            "employee_id",
            (params) -> {
                logger.debug("Executing calculate_performance_bonus with params: {}", params);
                String employeeId = params.get("employee_id");
                return hrToolsService.calculatePerformanceBonus(employeeId);
            }
        ));
        
        logger.info("✅ All {} tools registered successfully", availableTools.size());
    }
    
    /**
     * Get all available tools
     */
    public Map<String, ToolFunction> getAvailableTools() {
        logger.debug("Retrieving {} available tools", availableTools.size());
        return availableTools;
    }
    
    /**
     * Execute a tool by name with parameters
     */
    public String executeTool(String toolName, Map<String, String> parameters) {
        logger.info("🛠️ Executing tool: {} with parameters: {}", toolName, parameters);
        
        ToolFunction tool = availableTools.get(toolName);
        if (tool == null) {
            logger.error("❌ Tool '{}' not found. Available tools: {}", toolName, availableTools.keySet());
            return "Tool '" + toolName + "' not found. Available tools: " + availableTools.keySet();
        }
        
        try {
            logger.debug("Starting execution of tool: {}", toolName);
            String result = tool.execute(parameters);
            logger.info("✅ Tool '{}' executed successfully", toolName);
            logger.debug("Tool '{}' result: {}", toolName, result);
            return result;
        } catch (Exception e) {
            logger.error("❌ Error executing tool '{}': {}", toolName, e.getMessage(), e);
            return "Error executing tool '" + toolName + "': " + e.getMessage();
        }
    }
    
    /**
     * Parse tool call from AI response
     */
    public ToolCall parseToolCall(String aiResponse) {
        logger.debug("🔍 Parsing tool call from AI response...");
        logger.debug("AI Response to parse: {}", aiResponse);
        
        // Pattern to match tool calls in AI response
        Pattern pattern = Pattern.compile("TOOL_CALL:\\s*([a-zA-Z_]+)\\s*\\(([^)]*)\\)");
        Matcher matcher = pattern.matcher(aiResponse);
        
        if (matcher.find()) {
            String toolName = matcher.group(1);
            String paramsString = matcher.group(2);
            Map<String, String> params = parseParameters(paramsString);
            
            logger.info("🎯 Tool call parsed successfully!");
            logger.info("Tool Name: {}", toolName);
            logger.info("Parameters String: {}", paramsString);
            logger.info("Parsed Parameters: {}", params);
            
            return new ToolCall(toolName, params);
        } else {
            logger.debug("No tool call pattern found in AI response");
            return null;
        }
    }
    
    /**
     * Parse parameters from string format
     */
    private Map<String, String> parseParameters(String paramsString) {
        logger.debug("Parsing parameters from string: '{}'", paramsString);
        Map<String, String> params = new HashMap<>();
        
        if (paramsString.trim().isEmpty()) {
            logger.debug("Empty parameter string, returning empty map");
            return params;
        }
        
        String[] pairs = paramsString.split(",");
        logger.debug("Found {} parameter pairs", pairs.length);
        
        for (String pair : pairs) {
            String[] keyValue = pair.trim().split("=");
            if (keyValue.length == 2) {
                String key = keyValue[0].trim();
                String value = keyValue[1].trim().replaceAll("['\"]", "");
                params.put(key, value);
                logger.debug("Parsed parameter: {} = {}", key, value);
            } else {
                logger.warn("Invalid parameter format: {}", pair);
            }
        }
        
        logger.debug("Final parsed parameters: {}", params);
        return params;
    }
    
    /**
     * Get tool descriptions for AI context
     */
    public String getToolDescriptions() {
        logger.debug("Generating tool descriptions for AI context");
        StringBuilder descriptions = new StringBuilder();
        descriptions.append("Available Tools:\n");
        
        for (ToolFunction tool : availableTools.values()) {
            descriptions.append(String.format("- %s: %s (Parameters: %s)\n", 
                tool.getName(), tool.getDescription(), tool.getParameters()));
        }
        
        String result = descriptions.toString();
        logger.debug("Generated tool descriptions ({} characters)", result.length());
        return result;
    }
    
    /**
     * Tool Function class
     */
    public static class ToolFunction {
        private final String name;
        private final String description;
        private final String parameters;
        private final ToolExecutor executor;
        
        public ToolFunction(String name, String description, String parameters, ToolExecutor executor) {
            this.name = name;
            this.description = description;
            this.parameters = parameters;
            this.executor = executor;
        }
        
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getParameters() { return parameters; }
        
        public String execute(Map<String, String> parameters) {
            return executor.execute(parameters);
        }
    }
    
    /**
     * Tool Call class
     */
    public static class ToolCall {
        private final String toolName;
        private final Map<String, String> parameters;
        
        public ToolCall(String toolName, Map<String, String> parameters) {
            this.toolName = toolName;
            this.parameters = parameters;
        }
        
        public String getToolName() { return toolName; }
        public Map<String, String> getParameters() { return parameters; }
    }
    
    /**
     * Tool Executor interface
     */
    @FunctionalInterface
    public interface ToolExecutor {
        String execute(Map<String, String> parameters);
    }
} 