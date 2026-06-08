package com.ssafy.bizinsight.domain.company.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchListResponse {

    private Long id;
    private String companyName;
    private String stockCode;
}
