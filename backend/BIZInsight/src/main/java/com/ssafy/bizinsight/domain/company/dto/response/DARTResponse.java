package com.ssafy.bizinsight.domain.company.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class DARTResponse {

    private String status;        // 에러 및 정보 코드
    private String message;       // 에러 및 정보 메시지

    @JsonProperty("corp_name")
    private String corpName;      // 정식명칭

    @JsonProperty("corp_name_eng")
    private String corpNameEng;   // 영문정식명칭

    @JsonProperty("stock_name")
    private String stockName;     // 종목명 또는 약식명칭

    @JsonProperty("stock_code")
    private String stockCode;     // 주식 종목코드

    @JsonProperty("ceo_nm")
    private String ceoName;       // 대표자명

    @JsonProperty("corp_cls")
    private String corporationClass; // 법인구분

    @JsonProperty("jurir_no")
    private String juridicalNumber;  // 법인등록번호

    @JsonProperty("bizr_no")
    private String businessNumber;   // 사업자등록번호

    private String adres;         // 주소

    @JsonProperty("hm_url")
    private String homeUrl;       // 홈페이지

    @JsonProperty("ir_url")
    private String irUrl;         // IR 홈페이지

    @JsonProperty("phn_no")
    private String phoneNumber;   // 전화번호

    @JsonProperty("fax_no")
    private String faxNumber;     // 팩스번호

    @JsonProperty("induty_code")
    private String industryCode;  // 업종코드

    @JsonProperty("est_dt")
    private String establishDate; // 설립일 (YYYYMMDD)

    @JsonProperty("acc_mt")
    private String accountMonth;  // 결산월(MM)
}