package com.example.hrfqachatbot.model;

import java.time.LocalDateTime;

public class ChatResponse {
    
    private String response;
    private LocalDateTime timestamp;
    private String model;
    
    public ChatResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    public ChatResponse(String response, String model) {
        this.response = response;
        this.model = model;
        this.timestamp = LocalDateTime.now();
    }
    
    public String getResponse() {
        return response;
    }
    
    public void setResponse(String response) {
        this.response = response;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getModel() {
        return model;
    }
    
    public void setModel(String model) {
        this.model = model;
    }
} 