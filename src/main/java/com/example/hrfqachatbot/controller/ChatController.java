package com.example.hrfqachatbot.controller;

import com.example.hrfqachatbot.model.ChatRequest;
import com.example.hrfqachatbot.model.ChatResponse;
import com.example.hrfqachatbot.service.HrFaqService;
import com.example.hrfqachatbot.service.ToolRegistry;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {
    
    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);
    
    private final HrFaqService hrFaqService;
    private final ToolRegistry toolRegistry;
    
    @Autowired
    public ChatController(HrFaqService hrFaqService, ToolRegistry toolRegistry) {
        this.hrFaqService = hrFaqService;
        this.toolRegistry = toolRegistry;
        logger.info("ChatController initialized with {} available tools", toolRegistry.getAvailableTools().size());
    }
    
    @PostMapping("/ask")
    public ResponseEntity<ChatResponse> askQuestion(@Valid @RequestBody ChatRequest request) {
        logger.info("📨 API Request: POST /api/chat/ask");
        logger.info("User Message: {}", request.getMessage());
        
        try {
            logger.debug("Calling HrFaqService.getResponse()...");
            String aiResponse = hrFaqService.getResponse(request.getMessage());
            
            ChatResponse response = new ChatResponse(aiResponse, "gpt-4");
            logger.info("✅ API Response: Success (Response length: {} characters)", aiResponse.length());
            logger.debug("Full AI Response: {}", aiResponse);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("❌ API Error: Exception occurred while processing request", e);
            ChatResponse errorResponse = new ChatResponse(
                "I apologize, but I'm experiencing technical difficulties. Please try again later or contact HR directly.",
                "gpt-4"
            );
            logger.info("Returning error response to user");
            return ResponseEntity.ok(errorResponse);
        }
    }
    
    @GetMapping("/tools")
    public ResponseEntity<Map<String, ToolRegistry.ToolFunction>> getAvailableTools() {
        logger.info("📨 API Request: GET /api/chat/tools");
        Map<String, ToolRegistry.ToolFunction> tools = toolRegistry.getAvailableTools();
        logger.info("✅ Returning {} available tools", tools.size());
        logger.debug("Available tools: {}", tools.keySet());
        return ResponseEntity.ok(tools);
    }
    
    @GetMapping("/tools/descriptions")
    public ResponseEntity<String> getToolDescriptions() {
        logger.info("📨 API Request: GET /api/chat/tools/descriptions");
        String descriptions = toolRegistry.getToolDescriptions();
        logger.info("✅ Returning tool descriptions ({} characters)", descriptions.length());
        logger.debug("Tool descriptions: {}", descriptions);
        return ResponseEntity.ok(descriptions);
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        logger.info("📨 API Request: GET /api/chat/health");
        String healthMessage = "HR FAQ Chatbot with Tools is running!";
        logger.info("✅ Health check successful");
        return ResponseEntity.ok(healthMessage);
    }
} 