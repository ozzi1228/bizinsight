package com.ssafy.bizinsight.domain.ai.service;

import com.ssafy.bizinsight.domain.news.entity.News;
import reactor.core.publisher.Mono;

public interface OpenAiService {

    // 뉴스 관련
    Mono<?> newsCompleteData(String newsJson);  // 뉴스기사 내용 보고 관련된 회사, 감성분석 매핑해서 완성된 뉴스 객체로 반환

    // 관계된 기업 그래프
    Mono<String> relatedCompaniesGraph(Long companyId);

    // 기업 관계성 분석
    Mono<String> relationAnalyzeReport(Long baseCompanyId, Long compareCompanyId); // 관계성 분석 보고서

    Mono<String> relationAnalyzeGraph(Long baseCompanyId, Long compareCompanyId);  // 관계성 분석 그래프



}
