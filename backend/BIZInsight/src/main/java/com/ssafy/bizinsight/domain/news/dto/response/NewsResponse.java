package com.ssafy.bizinsight.domain.news.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class NewsResponse {

    private String title;
    private String originallink;  // 기사 원문 링크. 이름 수정하면 API 못받아옴
    private String link;  // 네이버 뉴스에 올라갈 경우 링크. 안올라갈 경우 원문 링크와 동일
    private String description;  // 요약
    private String pubDate;  // 발행 날짜
}
