# HR FAQ Chatbot - Spring AI Assignment

A Spring Boot application that demonstrates the use of Spring AI with OpenAI GPT-4 to create an HR FAQ chatbot. This assignment is designed to be completed in 1-2 hours and showcases basic AI integration with Spring Boot.

## 🎯 Assignment Overview

**Objective**: Build a REST API service that uses Spring AI to create an intelligent HR FAQ chatbot that responds to user questions based on provided HR context.

**Learning Goals**:
- Set up Spring Boot with Spring AI
- Configure OpenAI integration
- Create a REST API with proper error handling
- Implement context-aware AI responses
- Build a simple web interface for testing

## 🏗️ Project Structure

```
src/
├── main/
│   ├── java/com/example/hrfqachatbot/
│   │   ├── HrFaqChatbotApplication.java     # Main Spring Boot application
│   │   ├── controller/
│   │   │   └── ChatController.java          # REST API endpoints
│   │   ├── model/
│   │   │   ├── ChatRequest.java             # Request DTO
│   │   │   └── ChatResponse.java            # Response DTO
│   │   └── service/
│   │       └── HrFaqService.java            # AI service with HR context
│   └── resources/
│       ├── application.yml                  # Configuration with OpenAI settings
│       └── static/
│           └── index.html                   # Web interface for testing
```

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- OpenAI API key

### Setup Instructions

1. **Clone/Download the project**
   ```bash
   cd C:\GEN_AI
   ```

2. **Configure OpenAI API Key**
   
   Option A: Set environment variable
   ```bash
   set OPENAI_API_KEY=your-openai-api-key-here
   ```
   
   Option B: Edit `application.yml` directly
   ```yaml
   spring:
     ai:
       openai:
         api-key: your-openai-api-key-here
   ```

3. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

4. **Access the Application**
   - Web Interface: http://localhost:8080
   - Health Check: http://localhost:8080/api/chat/health
   - API Endpoint: POST http://localhost:8080/api/chat/ask

## 🔧 Configuration

The application uses the following configuration in `application.yml`:

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY:your-openai-api-key-here}
      chat:
        options:
          model: gpt-4
          temperature: 0.7
          max-tokens: 500
          top-p: 0.9
```

## 📡 API Endpoints

### POST /api/chat/ask
Send a question to the HR chatbot.

**Request Body:**
```json
{
  "message": "How many days of annual leave do I get?"
}
```

**Response:**
```json
{
  "response": "Based on our HR policies, employees get 25 days of annual leave per year...",
  "timestamp": "2024-01-15T10:30:00",
  "model": "gpt-4"
}
```

### GET /api/chat/health
Health check endpoint.

## 🤖 HR Context

The chatbot is pre-configured with comprehensive HR information including:
- Leave policies (annual, sick, maternity, paternity)
- Working hours and remote work options
- Benefits (health, dental, 401(k), life insurance)
- Expense policies
- Performance review processes
- General workplace policies

## 🧪 Testing

### Using the Web Interface
1. Open http://localhost:8080 in your browser
2. Type questions in the chat interface
3. Click example questions to test different scenarios

### Using curl
```bash
curl -X POST http://localhost:8080/api/chat/ask \
  -H "Content-Type: application/json" \
  -d '{"message": "What are the working hours?"}'
```

### Example Questions to Test
- "How many days of annual leave do I get?"
- "What are the working hours?"
- "Can I work remotely?"
- "What health insurance benefits are available?"
- "How do I request time off?"

## 📚 Key Concepts Demonstrated

1. **Spring AI Integration**: Using `ChatClient` for OpenAI communication
2. **Context-Aware Responses**: Providing HR context to guide AI responses
3. **REST API Design**: Proper request/response DTOs and error handling
4. **Configuration Management**: YAML-based configuration with environment variables
5. **Frontend Integration**: Simple HTML interface for testing

## 🔍 Assignment Tasks

### Basic Tasks (1 hour)
- [x] Set up Spring Boot project with Spring AI
- [x] Configure OpenAI API integration
- [x] Create REST API endpoints
- [x] Implement HR context in the service
- [x] Test with basic questions

### Advanced Tasks (additional 1 hour)
- [ ] Add conversation history/memory
- [ ] Implement rate limiting
- [ ] Add more HR topics to the context
- [ ] Create unit tests
- [ ] Add logging and monitoring
- [ ] Implement response caching

## 🛠️ Troubleshooting

### Common Issues

1. **OpenAI API Key Error**
   - Ensure your API key is valid and has sufficient credits
   - Check that the environment variable is set correctly

2. **Port Already in Use**
   - Change the port in `application.yml`:
   ```yaml
   server:
     port: 8081
   ```

3. **Java Version Issues**
   - Ensure you're using Java 17 or higher
   - Check with: `java -version`

## 📖 Additional Resources

- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
- [OpenAI API Documentation](https://platform.openai.com/docs)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)

## 🎉 Success Criteria

The assignment is complete when:
- ✅ Application starts without errors
- ✅ Web interface loads at http://localhost:8080
- ✅ Chatbot responds to HR-related questions
- ✅ API endpoints work correctly
- ✅ Responses are contextually relevant to HR policies

---

**Happy Coding! 🤖✨** 