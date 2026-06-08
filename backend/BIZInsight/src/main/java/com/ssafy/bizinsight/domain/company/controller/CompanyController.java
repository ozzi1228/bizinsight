package com.ssafy.bizinsight.domain.company.controller;

import com.ssafy.bizinsight.domain.ai.service.OpenAiService;
import com.ssafy.bizinsight.domain.company.dto.response.CompanyDetailResponse;
import com.ssafy.bizinsight.domain.company.dto.response.SearchListResponse;
import com.ssafy.bizinsight.domain.company.entity.Company;
import com.ssafy.bizinsight.domain.company.service.CompanyFetchService;
import com.ssafy.bizinsight.domain.company.service.CompanyService;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final CompanyFetchService companyFetchService;
    private final OpenAiService openAiService;

    /**
     * CSV 파일을 읽어서 필요한 회사들의 Ticker 저장
     * <p>
     * DB가 날아갈시 가장 먼저 실행 필요
     *
     * @param csvFile
     * @return
     */
    @PostMapping(value = "/ticker", consumes = "multipart/form-data")
    public ResponseEntity<?> insertTickers(@RequestPart("file") MultipartFile csvFile) {
        return ResponseEntity.ok().body(companyService.insertTickersByCSV(csvFile));
    }

    /**
     * 기업 한 개의 데이터를 검색 후 반환
     *
     * @param corpCode 기업 고유 코드
     * @return 기업의 정보
     */
    @GetMapping("/dart")
    public ResponseEntity<Company> getOneCompanyDataFromDart(@RequestParam String corpCode) {
        return ResponseEntity.ok().body(companyFetchService.getOneCompanyDataFromDart(corpCode));
    }

    @PostMapping(value = "/code", consumes = "multipart/form-data")
    public ResponseEntity<Void> insertCompanyCodes(@RequestPart("file") MultipartFile xmlFile) {
        companyService.insertCompanyCodesByXML(xmlFile);

        return ResponseEntity.ok().build();
    }

    /**
     * 회사 정보 검색 후 정보 삽입
     *
     * @return
     */
    @PostMapping("/insert")
    public ResponseEntity<Void> insertCompanyByStockCode() {
        companyService.insertCompanyByStockCode();

        return ResponseEntity.ok().build();
    }

    /**
     * 연관된 기업 목록 보여주기
     *
     * @param keyword
     * @return
     */
    @GetMapping("/search")
    public ResponseEntity<List<SearchListResponse>> searchCompanyListByKeywords(
            @RequestParam String keyword) {
        return ResponseEntity.ok().body(companyService.searchCompanyListByKeywords(keyword));
    }

    /**
     * 기업의 상세 정보 반환
     *
     * @param companyId
     * @return
     */
    @GetMapping("/search/{companyId}")
    public ResponseEntity<CompanyDetailResponse> searchCompanyDetail(@PathVariable Long companyId) {
        return ResponseEntity.ok().body(companyService.searchCompanyDetail(companyId));
    }

    /**
     * 기업 간 관계 분석 레포트
     */
    @PostMapping("/{companyId}/analysis-report")
    public Mono<ResponseEntity<String>> relationReport(
            @PathVariable Long companyId,
            @RequestParam Long compare
    ) {
        return openAiService.relationAnalyzeReport(companyId, compare)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(
                        ResponseEntity.ok("{\"error\": \"" + e.getMessage() + "\"}")
                ));
    }

    /**
     * 기업 간 관계 분석 그래프
     */
    @PostMapping("/{companyId}/analysis-graph")
    public Mono<ResponseEntity<String>> relationGraph(
            @PathVariable Long companyId,
            @RequestParam Long compare
    ) {
        return openAiService.relationAnalyzeGraph(companyId, compare)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(
                        ResponseEntity.ok("{\"error\": \"" + e.getMessage() + "\"}")
                ));
    }

    /**
     * 단일 기업의 관련 기업 그래프 (협력/경쟁/계열사 기반)
     */
    @GetMapping("/{companyId}/related-graph")
    public Mono<ResponseEntity<String>> relatedCompaniesGraph(@PathVariable Long companyId) {
        return openAiService.relatedCompaniesGraph(companyId)
                .map(ResponseEntity::ok)
                .onErrorResume(e -> Mono.just(
                        ResponseEntity.ok("{\"error\": \"" + e.getMessage() + "\"}")
                ));
    }
}