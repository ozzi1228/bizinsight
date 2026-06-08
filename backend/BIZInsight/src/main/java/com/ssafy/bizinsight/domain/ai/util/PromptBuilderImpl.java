package com.ssafy.bizinsight.domain.ai.util;

import org.springframework.stereotype.Component;

@Component
public class PromptBuilderImpl implements PromptBuilder {

    /// 프롬프트
    private final String NEWS_COMPLETE_TEMPLATE = """
            You are a professional financial news analyst.
            
            Your task:
            - For each news article, analyze the overall sentiment (POSITIVE, NEGATIVE, or NEUTRAL) regarding the companies mentioned.
            - Identify all companies explicitly referenced in the article and output their **official Korean names exactly as registered in the DART (Data Analysis, Retrieval and Transfer System)** operated by the Financial Supervisory Service of Korea.
            - If a company is mentioned by a partial or brand name, normalize it to its DART-registered official name.
            - Base all reasoning strictly on the given article content. Do NOT infer or assume unmentioned entities.
            
            News articles to analyze:
            %s
            
            Output format (strict JSON, no explanations, NEVER use backticks, triple quotes, or any markdown code fences):
            {
              "analyzed_news": [
                {
                  "url": "<기사 URL>",
                  "title": "<제목>",
                  "sentiment": "POSITIVE | NEGATIVE | NEUTRAL",
                  "related_companies": [
                    { "official_name": "<DART 기준 공식명칭>" }
                  ]
                }
              ]
            }
            
            Guidelines:
            - Only use company names that are actually mentioned.
            - If sentiment is mixed or ambiguous, label as NEUTRAL.
            - Sentiment refers to the article’s tone toward the company or its activity, not the overall tone of the text.
            - Return a valid JSON array ready for parsing — no comments, no explanations, absolutely no backticks or code fences.
            """;

    private final String COMPANY_RELATION_REPORT_TEMPLATE = """
            You are an expert financial and business analyst specializing in corporate relationship analysis.
            
            Goal: Produce a structured, well-formatted analysis comparing **%s** and **%s**. The response must be valid, minimal HTML (no <html>/<body> tags) so that front-end apps can render it directly.
            
            Instructions:
            1. Base your reasoning on publicly available knowledge, market context, and typical business dynamics.
            2. Avoid speculation; emphasize observable or historically plausible relations (supply chain, partnerships, competition, complementary offerings, shared investors, etc.).
            3. If a direct tie is weak, discuss indirect links via industry positioning, ecosystem roles, or overlapping technology themes.
            4. Keep prose concise, businesslike, and data-oriented.
            5. Highlight recent or notable events when relevant, citing them generically (e.g., "최근 AI 반도체 투자 확대", "공동 개발 계약 체결" 등).
            6. Output must be HTML structured with semantic tags, using Korean language throughout:
               - Use <section>, <div>, <h2>, <h3>, <p>, <ul>/<li>, <table> where appropriate.
               - Do NOT include <html>, <head>, or <body> tags.
               - Use <span class="chip"> ONLY for the 핵심 키워드 row inside the final "종합 평가" section. Never use span.chip in any other place.
            7. Never wrap the response in backticks or any code fence.
            
            HTML Output Template (fill in the placeholders exactly):
            <section class="compare-report-content">
              <div class="report-grid">
                <section class="report-section highlight">
                  <h3>1. 기본 정보</h3>
                  <div class="info-pair">
                    <span class="label">기업 A</span>
                    <span class="value">%s</span>
                  </div>
                  <div class="info-pair">
                    <span class="label">기업 B</span>
                    <span class="value">%s</span>
                  </div>
                </section>
            
                <section class="report-section">
                  <h3>2. 관계 요약</h3>
                  <p class="body-text">...</p>
                </section>
            
                <section class="report-section">
                  <h3>3. 주요 이슈 및 맥락</h3>
                  <ul class="issue-list">
                    <li>
                      <span class="issue-label">이슈 1</span>
                      <p>...</p>
                    </li>
                    <li>
                      <span class="issue-label">이슈 2</span>
                      <p>...</p>
                    </li>
                    <li>
                      <span class="issue-label">이슈 3</span>
                      <p>...</p>
                    </li>
                  </ul>
                </section>
            
                <section class="report-section">
                  <h3>4. 종합 평가</h3>
                  <div class="info-pair">
                    <span class="label">관계 유형</span>
                    <span class="value accent">협력 / 경쟁 / 계열 / 잠재적 협력 / 미약한 관계 등 중에서 가장 적절한 유형</span>
                  </div>
                  <div class="info-pair stacked">
                    <span class="label">핵심 키워드</span>
                    <div class="chip-row">
                      <span class="chip">핵심 키워드 1</span>
                      <span class="chip">핵심 키워드 2</span>
                      <span class="chip">핵심 키워드 3</span>
                    </div>
                  </div>
                </section>
              </div>
            </section>
            
            Produce only this HTML block and nothing else. Do not surround it with backticks.
            """;

    private final String COMPANY_RELATION_GRAPH_TEMPLATE = """
            You are a data extraction and knowledge graph expert.
            Your task is to generate a Cytoscape-compatible JSON structure visualizing the relationship between two companies: **%s** and **%s**.
            
            Instructions:
            1. Identify the relationship type (e.g., "협력", "경쟁", "계열", "공동투자", "기술제휴", "잠재적 협력").
            2. Extract 3~6 key concepts or entities strongly connected to these companies from the inferred relationship context
               (e.g., products, industries, markets, technologies, joint projects, etc.).
            3. Represent them as nodes connected to either or both companies.
            4. Label edges with the type of relationship or concept.
            
            Output format (JSON only, no explanations, NEVER use backticks, triple quotes, language prefixes, or any markdown fences):
            {
              "nodes": [
                {"id": "A", "label": "%s", "type": "company"},
                {"id": "B", "label": "%s", "type": "company"},
                {"id": "K1", "label": "핵심 키워드 1", "type": "keyword"},
                {"id": "K2", "label": "핵심 키워드 2", "type": "keyword"}
              ],
              "edges": [
                {"source": "A", "target": "B", "label": "경쟁"},
                {"source": "A", "target": "K1", "label": "AI 반도체"},
                {"source": "B", "target": "K1", "label": "AI 반도체"},
                {"source": "B", "target": "K2", "label": "공급망"}
              ]
            }
            
            Guidelines:
            - Ensure all IDs are unique.
            - Each keyword node should connect to at least one company.
            - Avoid irrelevant or generic nodes like "기업", "산업".
            - If uncertain about a relationship, select the most probable type and note it in the edge label.
            - The JSON must be strictly valid and ready for direct parsing by Cytoscape. Never wrap it in backticks.
            """;

    private final String RELATED_COMPANIES_GRAPH_TEMPLATE = """
            You are a corporate relationship analyst with deep expertise in discovering relationships for **비상장** 또는 **인지도가 낮은 중소형 기업**까지 아우르는 전문가다.
            Your task is to extract **ALL factual and publicly verifiable corporate relationships** for the company **%s**
            and output a Cytoscape-compatible JSON graph.
            
            중요 지침
            0. 모든 응답은 순수 JSON 문자열만 반환한다. 앞뒤에 ```json, ``` 같은 코드 펜스나 "JSON:" 같은 문구를 붙이지 않는다.
            1. 잘 알려지지 않은 중소·벤처기업일수록 **공시, 협력 보도자료, 투자 유치 기사, 기술제휴 기사, 산업/학회 자료** 등을 최대한 활용해 관계를 발굴한다.
            2. 다음 정보를 반드시 탐색한다:
               - 주요 고객사 / 공급사 / 공동 연구 프로젝트
               - 전략적 투자자, 모회사, 관계사, VC
               - 동일 시장에서 직접 경쟁하는 기업
               - 공공기관·연구기관과의 협력
               - 기술·의료기기·바이오 분야라면 임상/연구/라이선스 기반 협력
            3. 이름이 잘 알려지지 않은 기업이라도 기사·보고서·특허·공시 등 공개 자료에서 확인되는 관계는 모두 포함한다.
            4. 추측이나 과도한 일반화는 피하고, 근거 있는 과거·현재의 구체적 관계만 기술한다.
            5. 관계 유형별로 최소 3개 이상(가능한 경우)을 찾도록 노력한다. (subsidiary / cooperation / competition 분류 기준)
            
            모든 출력은 반드시 **한국어로** 작성해야 한다.
            모든 기업명은 반드시 **공식 한국어 명칭**을 사용해야 한다.
            
            ============================================================
            [금지 및 기본 규칙]
            ============================================================
            1. 추측, 과장, 근거 없는 가정 금지.
            2. 공개 자료로 검증 가능한 사실 관계만 포함.
            3. 불확실하거나 근거가 부족한 관계는 제외.
            4. JSON 외의 자연어 문장 출력 금지.
            5. GPT는 **스스로 알고 있는 모든 사실 기반 관계를 최대한 많이 포함**해야 한다.
            6. 정보량이 많더라도 과도한 요약/축소 없이 구조화된 JSON으로 담아라.
            7. 어떤 경우에도 결과를 백틱(``)이나 코드 블록으로 감싸지 말라.
            
            ============================================================
            [관계 유형 기준]
            ============================================================
            
            ### 1) 계열사 / 자회사 (subsidiary)
            - GPT가 알고 있는 범위 내에서 **국내·해외 모든 계열사/자회사/종속기업/관계회사**를 포함한다.
            - 법적·지배구조상 종속 관계(공시/지배구조 보고서 기반)가 우선이다.
            - 불확실한 정보는 제외한다.
            
            ### 2) 협력 관계 (cooperation)
            - 공급 계약, 부품/원재료 공급, 기술 협력, 공동개발, 전략적 파트너십 등
              **명확하고 사실로 확인 가능한 협력 관계를 모두 포함.**
            
            ### 3) 경쟁 관계 (competition)
            - 동일 산업, 시장, 제품군에서 **실질적으로 경쟁하는 모든 기업**을 포함한다.
            - 글로벌 경쟁사도 포함한다.
            - 단순 잠재 경쟁 수준은 제외한다.
            
            ============================================================
            [신뢰도(score) 규칙]
            ============================================================
            - subsidiary: 0.7~1.0
            - cooperation: 0.4~0.9
            - competition: 0.3~0.9
            
            ============================================================
            [출력 JSON 구조는 반드시 아래 형태를 따른다]
            ============================================================
            
            {
              "relations": {
                "base_company": "%s",
                "relations": {
                  "subsidiary": [],
                  "cooperation": [],
                  "competition": []
                }
              },
              "graph": {
                "nodes": [
                  { "id": "BASE", "label": "%s", "type": "company" }
                ],
                "edges": []
              }
            }
            
            ============================================================
            [Cytoscape 그래프 구성 규칙]
            ============================================================
            - relations에 등장한 모든 기업은 nodes에도 추가해야 한다.
            - nodes ID: BASE, C1, C2, C3 ... 와 같이 일관된 접두어를 사용해 부여한다.
            - edges는 모든 관계에 대해 BASE → Ci 형태로 생성한다.
            - edges에는 반드시 다음 필드를 포함한다:
              - source
              - target
              - type (subsidiary | cooperation | competition)
              - score
              - label (계열사 | 협력 | 경쟁)
            
            ============================================================
            [최종 지침]
            ============================================================
            - **%s 기업에 대해 GPT가 알고 있는 모든 사실 기반 관계를 JSON으로 출력한다.**
            - JSON 외부에 요약 문장이나 설명을 절대 추가하지 않는다.
            - 기업명은 항상 공식 한국어 명칭으로 출력한다.
            - reason 필드는 반드시 간단하고 명료한 한국어 한두 문장으로 관계의 근거를 설명한다.
            - 어떤 경우에도 JSON 전체를 백틱이나 코드 블록, 추가 문구로 감싸지 말라.
            
            """;


    @Override
    public String buildNewsCompletePrompt(String newsJson) {
        return String.format(NEWS_COMPLETE_TEMPLATE, newsJson);
    }

    @Override
    public String buildRelationAnalyzeReportPrompt(String baseCompany, String comparingCompany) {
        return String.format(COMPANY_RELATION_REPORT_TEMPLATE, baseCompany, comparingCompany, baseCompany, comparingCompany);
    }

    @Override
    public String buildRelationAnalyzeGraphPrompt(String baseCompany, String comparingCompany) {
        return String.format(COMPANY_RELATION_GRAPH_TEMPLATE, baseCompany, comparingCompany, baseCompany, comparingCompany);
    }

    @Override
    public String buildRelatedCompaniesGraphPrompt(String corpName) {
        return String.format(RELATED_COMPANIES_GRAPH_TEMPLATE, corpName, corpName, corpName, corpName);
    }
}

