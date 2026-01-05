package com.example.SpringAICode;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DataInitializer {

    private final VectorStore vectorStore;

    /**
     * Reads the txt file
     * Configure the way we want to split into chunks using TokenTextSplitter
     * Splits the text into chunks
     * Stores the chunks into a vectorStore (SimpleVectorStore)
     */
    //@PostConstruct
    public void initData() {
        TextReader textReader = new TextReader(new ClassPathResource("product_details.txt"));

        //TokenTextSplitter basically it will split the txt file into chunks
        //Take a look on the TokenTextSplitter constructor, because it has the properties for chunks
        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter(100, 30, 5, 500, false);
        List<Document> documents = tokenTextSplitter.split(textReader.get());

        vectorStore.add(documents);
    }
}
