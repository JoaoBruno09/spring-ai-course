package com.example.SpringAICode.configs;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    /**
     * Bean creation for a vector store using an embedding model so we do not need to always create a bean of this type
     * Here it is used SimpleVectorStore for learning pursposes (in memory vector store)
     * Spring AI contains more vector stores
     * https://docs.spring.io/spring-ai/reference/api/vectordbs.html
     *
     * @param embeddingModel
     * @return a VectorStore using an embeddingModel
     */
    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }

    /**
     * Bean creation for a ChatClient to build a ChatClient
     * ChatClient.Builder is good when we want to use one only model
     * Spring AI Advisor can be useful when we want to save our chat history
     * This ChatClient is using an in memory chat with ChatMemory
     * If I want to use more than one model then, OpenAiChatModel is better then ChatClient
     *
     * @param builder to build a ChatClient bean
     * @return a ChatClient Bean
     */
    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultOptions(ChatOptions.builder().temperature(1.0).build())
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().build()).build())
                .build();
    }
}
