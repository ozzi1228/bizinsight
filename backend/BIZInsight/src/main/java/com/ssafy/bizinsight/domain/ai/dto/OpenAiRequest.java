package com.ssafy.bizinsight.domain.ai.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpenAiRequest {
    private String model;
    private List<OpenAiMessage> messages;
}
