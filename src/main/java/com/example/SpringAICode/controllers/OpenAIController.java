package com.example.SpringAICode.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping(path = "/api/openai")
@RequiredArgsConstructor
public class OpenAIController {

    private final ChatClient chatClient;
    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;

    /**
     * Simple communication with a model
     *
     * @param message
     * @return chatClient model response
     */
    @GetMapping("/{message}")
    public ResponseEntity<String> getAnswer(@PathVariable String message) {
        //Get response
        /*String response = chatClient
                .prompt(message)
                .call()
                .content();*/

        ChatResponse chatResponse = chatClient
                .prompt(message)
                .call()
                .chatResponse();

        //Use Metadata from ChatResponse object, in this case we are printing the model we are using
        log.info(chatResponse.getMetadata().getModel());

        //Another way to get response
        String response = chatResponse.getResult().getOutput().getText();


        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint to recommend a movie
     * Created this endpoint in order to make use of PromptTemplate
     *
     * @param type
     * @param year
     * @param lang
     * @return response from openAI chat
     */
    @PostMapping("/recommend")
    public String recommend(@RequestParam String type, @RequestParam String year, @RequestParam String lang) {

        String tempt = """
                 I want to watch a {type} movie tonight with a good rating,
                 looking for movies around this year {year}.
                 The language I'm looking for is {lang}.
                 Suggest one specific movie and tell me the cast and lenght of the movie.
                                 
                 response format should be:
                 1. Movie name:
                 \n2. Basic plot:
                 \n3. Cast:
                 \n4. Length:
                 \n5: IMDB rating:                 
                """;

        PromptTemplate promptTemplate = new PromptTemplate(tempt);
        Prompt prompt = promptTemplate.create(Map.of("type", type, "year", year, "lang", lang));

        return chatClient
                .prompt(prompt)
                .call()
                .content();
    }

    /**
     * It uses text-embedding-3-large embedding model to get embeddings for a specific text
     * If two words are similar then their embedding will be near
     * https://docs.spring.io/spring-ai/reference/api/embeddings.html
     *
     * @param text
     * @return text embeddings
     */
    @PostMapping("/embedding")
    public float[] embedding(@RequestParam String text) {
        return embeddingModel.embed(text);
    }

    /**
     * Analyzes the similarity between two texts using Law of Cosines
     * https://docs.spring.io/spring-ai/reference/api/vectordbs/understand-vectordbs.html
     *
     * @param text1
     * @param text2
     * @return the percentage of the similarity with two words
     */
    @PostMapping("/similarity")
    public double getSimilarity(@RequestParam String text1, @RequestParam String text2) {

        //Get embeddings for both texts
        float[] embedding1 = embeddingModel.embed(text1);
        float[] embedding2 = embeddingModel.embed(text2);

        double dotProduct = 0;
        double norm1 = 0;
        double norm2 = 0;

        for (int i = 0; i < embedding1.length; i++) {
            dotProduct += embedding1[i] * embedding2[i];
            norm1 += Math.pow(embedding1[i], 2);
            norm2 += Math.pow(embedding2[i], 2);
        }

        return dotProduct * 100 / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * Store into a vector database products coming from a txt.file
     * split the text file into chunks and store them into vector database
     *
     * @param text
     * @return
     */
    @PostMapping("/product")
    public List<Document> getProducts(@RequestParam String text) {
        //topK gets only the two first results found
        return vectorStore.similaritySearch(SearchRequest.builder().query(text).topK(2).build());
    }

    /**
     * Get an answer based on the product_details.txt
     * This is called as RAG (Retrieval Augmented Search)
     *
     * @param query
     * @return chat client model response
     */
    @PostMapping("/ask")
    public String getAnswerUsingRAG(@RequestParam String query) {
        return chatClient
                .prompt(query)
                .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .call()
                .content();
    }

    /**
     * Use Case for Sctructured Output Converter: used to get a specific data type like JSON, TOON, XML
     * https://docs.spring.io/spring-ai/reference/api/structured-output-converter.html
     */

}
