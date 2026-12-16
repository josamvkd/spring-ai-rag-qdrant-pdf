package com.josamtechie.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rag")
public class RagController
{

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Value("classpath:prompts/system-data-prompt.st")
    private Resource template;


    public RagController(ChatClient chatClient, VectorStore vectorStore)
    {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

    @GetMapping("/connect")
    public String connectToRagAI(@RequestParam String message)
    //public String connectToRagAI(@RequestParam String message, @RequestHeader String username)
    {
        // R -> Retrieval: Search for relevant documents in the vector store based on the user's message
        String normalized = message.trim().replaceAll("\\s+", " ");
        SearchRequest searchRequest = SearchRequest.builder()
                .query(normalized.toLowerCase())
                .topK(3) // Number of top results to retrieve
                .similarityThreshold(0.5)
                .build();
        // A -> Augmentation: Retrieve the relevant documents from the vector store
        List<Document> similarDocuments = vectorStore.similaritySearch(searchRequest);

        // Extract the text from the retrieved documents and prepare them for the generative AI model
        String similarResults = similarDocuments.stream().map(Document::getText).collect(Collectors.joining("\n\n"));
        // G -> Generation: Use the generative AI model to generate a response based on the user's message and the retrieved documents
        return chatClient.prompt()
                .system(promptSystemSpec -> promptSystemSpec.text(template).param("documents", similarResults))
                .user(message)
                .call()
                .content();

    }
}