package com.example.SpringAICode.controllers;

import com.example.SpringAICode.models.Movie;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "/api/openai")
@RequiredArgsConstructor
public class MovieController {

    private final ChatClient chatClient;

    /**
     * Get a list of movies according to actor's name
     * Makes use of ListOutputConverter to convert the response into a list
     *
     * @param name actor's name
     * @return chat model response
     */
    @GetMapping("/movies")
    public List<String> getMovies(@RequestParam String name) {
        String message = """
                List top 5 movies of {name}
                {format}
                """;

        ListOutputConverter opCon = new ListOutputConverter(new DefaultConversionService());

        PromptTemplate template = new PromptTemplate(message);
        Prompt prompt = template.create(Map.of("name", name, "format", opCon.getFormat()));

        return opCon.convert(chatClient.prompt(prompt).call().content());
    }

    /**
     * Get the best movie according to actor's name
     * Makes use of BeanOutputConverter in order to convert to a custom class (Movie.class)
     *
     * @param name actor's name
     * @return chat model response
     */
    @GetMapping("/movie/data")
    public Movie getMovieData(@RequestParam String name) {
        String message = """
                Get the best movie of {name}
                {format}
                """;

        BeanOutputConverter<Movie> opCon = new BeanOutputConverter<>(Movie.class);

        PromptTemplate template = new PromptTemplate(message);
        Prompt prompt = template.create(Map.of("name", name, "format", opCon.getFormat()));

        return opCon.convert(chatClient.prompt(prompt).call().content());
    }

    /**
     * Get he top 5 movies according to actor's name
     * Makes use of BeanOutputConverter in order to convert into a List of a custom class (Movie.class)
     *
     * @param name actor's name
     * @return chat model response
     */
    @GetMapping("/moviesList")
    public List<Movie> getMoviesList(@RequestParam String name) {
        String message = """
                Top 5 movies of {name}
                {format}
                """;

        BeanOutputConverter<List<Movie>> opCon = new BeanOutputConverter<>(
                new ParameterizedTypeReference<List<Movie>>() {
                }
        );

        PromptTemplate template = new PromptTemplate(message);
        Prompt prompt = template.create(Map.of("name", name, "format", opCon.getFormat()));

        return opCon.convert(chatClient.prompt(prompt).call().content());
    }
}
