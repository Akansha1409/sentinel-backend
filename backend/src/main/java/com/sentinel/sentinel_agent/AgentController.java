package com.sentinel.sentinel_agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
@CrossOrigin(origins = "http://localhost:5173")
public class AgentController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    // We inject ChatClient.Builder to create a fresh "Agent" instance
    public AgentController(ChatClient.Builder builder, VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        this.chatClient = builder
                .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore))
                .build();
    }

    // 1. CHAT ENDPOINT: Ask the AI questions about your data
    @GetMapping("/chat")
    public Map<String, String> chat(@RequestParam String message) {
        String response = chatClient.prompt()
                .user(message)
                .call()
                .content();
        return Map.of("answer", response);
    }

    // 2. LEARN ENDPOINT: Feed the AI new information
    @PostMapping("/learn")
    public String learn(@RequestBody String text) {
        Document doc = new Document(text);
        vectorStore.add(List.of(doc));
        return "Agent has successfully learned this information!";
    }
}