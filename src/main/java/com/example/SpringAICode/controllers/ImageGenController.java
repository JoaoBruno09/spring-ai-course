package com.example.SpringAICode.controllers;

import com.example.SpringAICode.services.AiImageGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/openai/imagegen")
@RequiredArgsConstructor
public class ImageGenController {

    private final AiImageGeneratorService aiImageGeneratorService;

    /**
     * Get a generated image in byte format
     *
     * @param imagePrompt prompt to generate image
     * @return chat model response with image
     */
    @GetMapping
    public byte[] generateImage(@RequestParam String imagePrompt) {
        return aiImageGeneratorService.generateImage(imagePrompt);
    }
}
