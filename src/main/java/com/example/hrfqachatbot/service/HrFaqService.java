package com.example.hrfqachatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HrFaqService {
    
    private static final Logger logger = LoggerFactory.getLogger(HrFaqService.class);
    
    private final ChatClient chatClient;
    private final ToolRegistry toolRegistry;
    private final String hrContext;
    
    @Autowired
    public HrFaqService(ChatClient chatClient, ToolRegistry toolRegistry) {
        this.chatClient = chatClient;
        this.toolRegistry = toolRegistry;
        this.hrContext = buildHrContext();
        logger.info("HrFaqService initialized with {} available tools", toolRegistry.getAvailableTools().size());
    }
    
    public String getResponse(String userQuestion) {
        logger.info("=== STARTING NEW CONVERSATION ===");
        logger.info("User Question: {}", userQuestion);
        
        try {
            // Create system message with HR context and tool information
            logger.debug("Building enhanced context with tools...");
            SystemMessage systemMessage = new SystemMessage(buildEnhancedContext());
            
            // Create user message with the question
            UserMessage userMessage = new UserMessage(userQuestion);
            
            // Create prompt with both messages
            Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
            logger.debug("Created prompt with system and user messages");
            
            // Get response from AI
            logger.info("Calling AI model (GPT-4) for initial response...");
            ChatResponse response = chatClient.call(prompt);
            String aiResponse = response.getResult().getOutput().getContent();
            logger.info("AI Initial Response: {}", aiResponse);
            
            // Check if AI wants to use a tool
            logger.debug("Checking if AI response contains tool call...");
            ToolRegistry.ToolCall toolCall = toolRegistry.parseToolCall(aiResponse);
            
            if (toolCall != null) {
                logger.info("🎯 TOOL CALL DETECTED!");
                logger.info("Tool Name: {}", toolCall.getToolName());
                logger.info("Tool Parameters: {}", toolCall.getParameters());
                
                // Execute the tool
                logger.info("Executing tool: {} with parameters: {}", toolCall.getToolName(), toolCall.getParameters());
                String toolResult = toolRegistry.executeTool(toolCall.getToolName(), toolCall.getParameters());
                logger.info("Tool Execution Result: {}", toolResult);
                
                // Create a follow-up prompt with the tool result
                logger.info("Creating follow-up prompt with tool result...");
                SystemMessage followUpSystemMessage = new SystemMessage(buildEnhancedContext());
                UserMessage followUpUserMessage = new UserMessage(
                    "User asked: " + userQuestion + "\n\n" +
                    "I called tool: " + toolCall.getToolName() + "\n" +
                    "Tool result: " + toolResult + "\n\n" +
                    "Please provide a helpful response to the user's original question using the tool result."
                );
                
                Prompt followUpPrompt = new Prompt(List.of(followUpSystemMessage, followUpUserMessage));
                logger.info("Calling AI model for follow-up response with tool result...");
                ChatResponse followUpResponse = chatClient.call(followUpPrompt);
                String finalResponse = followUpResponse.getResult().getOutput().getContent();
                logger.info("AI Final Response (with tool result): {}", finalResponse);
                logger.info("=== CONVERSATION COMPLETED WITH TOOL USAGE ===");
                return finalResponse;
            } else {
                logger.info("No tool call detected - returning direct AI response");
                logger.info("=== CONVERSATION COMPLETED WITHOUT TOOL USAGE ===");
                return aiResponse;
            }
            
        } catch (Exception e) {
            logger.error("Error in getResponse method", e);
            logger.info("=== CONVERSATION FAILED ===");
            return "I apologize, but I encountered an error while processing your request. Please try again or contact HR directly.";
        }
    }
    
    private String buildEnhancedContext() {
        logger.debug("Building enhanced context with HR policies and tool descriptions");
        String enhancedContext = hrContext + "\n\n" + toolRegistry.getToolDescriptions() + "\n\n" + 
               buildToolUsageInstructions();
        logger.debug("Enhanced context length: {} characters", enhancedContext.length());
        return enhancedContext;
    }
    
    private String buildToolUsageInstructions() {
        logger.debug("Building tool usage instructions for AI");
        return """
            TOOL USAGE INSTRUCTIONS:
            
            When a user asks for specific calculations or actions, you can use the available tools.
            To use a tool, respond with the format:
            TOOL_CALL: tool_name(parameter1=value1, parameter2=value2)
            
            Examples:
            - If user asks "What's my leave balance for EMP001?", use: TOOL_CALL: calculate_leave_balance(employee_id=EMP001, leave_type=annual)
            - If user asks "Calculate my salary with benefits for EMP002", use: TOOL_CALL: calculate_salary_benefits(employee_id=EMP002)
            - If user asks "Check if EMP003 worked 45 hours this week", use: TOOL_CALL: check_working_hours(employee_id=EMP003, hours_worked=45)
            
            Available Employee IDs: EMP001, EMP002, EMP003, EMP004, EMP005
            
            After using a tool, provide a helpful response to the user based on the tool result.
            """;
    }
    
    private String buildHrContext() {
        logger.debug("Building HR context with policies and information");
        return """
            You are an HR Assistant chatbot. You have access to the following HR FAQ information. 
            Please answer questions based on this context. If a question is not covered in this context, 
            politely inform the user that you don't have specific information about that topic and suggest 
            they contact HR directly.
            
            HR FAQ CONTEXT:
            
            LEAVE POLICIES:
            - Annual Leave: Employees get 25 days of annual leave per year
            - Sick Leave: Up to 10 days of paid sick leave per year
            - Maternity Leave: 12 weeks of paid maternity leave
            - Paternity Leave: 2 weeks of paid paternity leave
            - Leave requests must be submitted at least 2 weeks in advance
            
            WORKING HOURS:
            - Standard working hours: 9:00 AM - 5:00 PM, Monday to Friday
            - Flexible working hours available with manager approval
            - Overtime is paid at 1.5x regular rate
            - Remote work is allowed up to 3 days per week
            
            BENEFITS:
            - Health insurance covers 80% of medical expenses
            - Dental insurance covers 50% of dental procedures
            - 401(k) matching up to 6% of salary
            - Life insurance coverage equal to 2x annual salary
            - Gym membership reimbursement up to $50/month
            
            EXPENSES:
            - Business travel expenses are reimbursed with receipts
            - Meal allowance: $25/day for business travel
            - Parking expenses reimbursed for business meetings
            - Home office equipment provided for remote workers
            
            PERFORMANCE:
            - Annual performance reviews in December
            - Quarterly check-ins with managers
            - Performance bonuses based on company and individual performance
            - Promotion opportunities reviewed annually
            
            GENERAL POLICIES:
            - Dress code: Business casual
            - Parking: Free parking available on company premises
            - Internet: Company provides high-speed internet for remote work
            - Equipment: Laptops and necessary software provided
            - Training: Annual training budget of $1000 per employee
            
            Please provide helpful, accurate responses based on this information. 
            Be friendly and professional in your tone.
            """;
    }
} 