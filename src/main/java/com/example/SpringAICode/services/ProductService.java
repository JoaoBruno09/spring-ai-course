package com.example.SpringAICode.services;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ChatClient chatClient;
    private final AiImageGeneratorService aiImageGenService;
    private final ResourceLoader resourceLoader;


    public String generateDescription(String name, String category) {
        String promptStringTemplate = "";
        try {
            promptStringTemplate = Files.readString(resourceLoader
                    .getResource("classpath:prompts/description-generator-prompt.st")
                    .getFile()
                    .toPath());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Map<String, Object> promptVariables = Map.of("name", name, "category", category);

        PromptTemplate promptTemplate = PromptTemplate.builder()
                .template(promptStringTemplate)
                .variables(promptVariables)
                .build();

        return chatClient.prompt(promptTemplate.create())
                .call()
                .chatResponse()
                .getResult()
                .getOutput()
                .getText();
    }

    public byte[] generateImage(String name, String category, String description) {
        String imagePrompt = String.format("""
                Generate a highly realistic, professional-grade e-commerce product image.
                                
                 Product Details:
                 - Category: %s
                 - Name: '%s'
                 - Description: %s
                 
                 Requirements:
                 - Use a clean, minimalistic, white or very light grey background.
                 - Ensure the product is well-lit with soft, natural-looking lighting.
                 - Add realistic shadows and soft reflections to ground the product naturally.
                 - No humans, brand logos, watermarks, or text overlays should be visible.
                 - Showcase the product from its most flattering angle that highlights key features.
                 - Ensure the product occupies a prominent position in the frame, centered or slightly off-centered.
                 - Maintain a high resolution and sharpness, ensuring all textures, colors, and details are clear.
                 - Follow the typical visual style of top e-commerce websites like Amazon, Flipkart, or Shopify.
                 - Make the product appear life-like and professionally photographed in a studio setup.
                 - The final image should look immediately ready for use on an e-commerce website without further editing.
                 """, category, name, description);

        return aiImageGenService.generateImage(imagePrompt);
    }
}
