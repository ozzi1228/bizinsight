package com.ssafy.bizinsight.domain.ai.util;

public interface PromptBuilder {

    String buildNewsCompletePrompt(String newsJson); // 뉴스기사 분석 프롬프트 빌더

    String buildRelationAnalyzeReportPrompt(String baseCompany, String comparingCompany);  // 관계성 분석 보고서 프롬프트 빌더

    String buildRelationAnalyzeGraphPrompt(String baseCompany, String comparingCompany);   // 관계성 분석 그래프 프롬프트 빌더

    String buildRelatedCompaniesGraphPrompt(String corpName);
}
