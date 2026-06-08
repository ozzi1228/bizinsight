package com.ssafy.bizinsight.domain.ai.dto;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class OpenAiResponse {
    private String id;
    private Long created;
    private List<Choice> choices;

    @Getter
    public static class Choice {
        private int index;
        private OpenAiMessage message;
        private String finishReason;
    }
}
