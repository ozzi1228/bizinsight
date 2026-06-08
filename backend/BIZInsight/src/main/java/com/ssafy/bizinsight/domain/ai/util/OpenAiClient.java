package com.ssafy.bizinsight.domain.ai.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.bizinsight.domain.ai.dto.OpenAiMessage;
import com.ssafy.bizinsight.domain.ai.dto.OpenAiRequest;
import com.ssafy.bizinsight.domain.ai.dto.OpenAiResponse;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class OpenAiClient {

    private final WebClient webClient;
    private final String model;
    private final ObjectMapper om;

    public OpenAiClient(
        @Value("${gms.base-url}") String baseUrl,
        @Value("${gms.api-key}") String apiKey,
        @Value("${gms.model}") String model
    ) {
        this.webClient = WebClient.builder()
            .baseUrl(baseUrl)
            .defaultHeaders(httpHeaders -> {
                httpHeaders.add(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);
                httpHeaders.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            })
            .build();
        this.model = model;
        this.om = new ObjectMapper();
    }

    public Mono<String> getChatCompletionAsync(String prompt) {
        // 요청 객체 만들기
        OpenAiRequest request = OpenAiRequest.builder()
            .model(model)
            .messages(
                List.of(
                    new OpenAiMessage("user", prompt)
                )
            )
            .build();

        // 요청 전송
        return webClient.post()
            .uri("/chat/completions")
            .bodyValue(request)
            .retrieve()
            .onStatus(HttpStatusCode::isError, clientResponse ->
                clientResponse.bodyToMono(String.class)
                    .map(body -> new RuntimeException("AI 호출 오류 : " + body))
            )
            .bodyToMono(OpenAiResponse.class)
            .map(response -> response.getChoices().get(0).getMessage().getContent());
    }

}
