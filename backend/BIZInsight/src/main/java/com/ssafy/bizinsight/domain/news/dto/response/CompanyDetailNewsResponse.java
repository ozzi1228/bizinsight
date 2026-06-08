package com.ssafy.bizinsight.domain.news.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class CompanyDetailNewsResponse {

    private String title;
    private String link;  // 네이버 뉴스에 올라갈 경우 링크. 안올라갈 경우 원문 링크와 동일
    private String pubDate;  // 발행 날짜
}