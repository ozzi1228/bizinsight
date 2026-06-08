package com.ssafy.bizinsight.domain.company.dto.response;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CompanyInfoResponse {

    private Long id;
    private String corpName;      // 정식명칭
    private String corpNameEng;   // 영문정식명칭
    private String corpCode;  // 회사 고유번호
    private String stockName;     // 종목명 또는 약식명칭
    private String stockCode;     // 주식 종목코드
    private String ceoName;       // 대표자명
    private String corporationClass; // 법인구분
    private String address;         // 주소
    private String homeUrl;       // 홈페이지
    private String industryCode;  // 업종코드
    private LocalDate establishDate; // 설립일 (YYYYMMDD)
    private String accountMonth;  // 결산월(MM)
}