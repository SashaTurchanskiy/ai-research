package com.research.ai.embed;


import com.research.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    private final EmbeddingModel embeddingModel;

    @GetMapping("/embedding")
    public ApiResponse<?> createEmbedding(
            @RequestParam(required = true) String text
    ){
        return ApiResponse.ok(embeddingModel.embed(text));
    }

}
