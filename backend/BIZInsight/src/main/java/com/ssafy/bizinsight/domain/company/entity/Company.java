package com.ssafy.bizinsight.domain.company.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "company")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "company_id")
    private Long id;
    private String corpName;      // 정식명칭
    private String corpNameEng;   // 영문정식명칭
    @Column(unique = true)
    private String corpCode;  // 회사 고유번호
    private String stockName;     // 종목명 또는 약식명칭
    @Column(unique = true)
    private String stockCode;     // 주식 종목코드
    private String ceoName;       // 대표자명
    private String corporationClass; // 법인구분
    private String juridicalNumber;  // 법인등록번호
    private String businessNumber;   // 사업자등록번호
    private String address;         // 주소
    private String homeUrl;       // 홈페이지
    private String irUrl;         // IR 홈페이지
    private String phoneNumber;   // 전화번호
    private String faxNumber;     // 팩스번호
    private String industryCode;  // 업종코드
    private String sectorCode;
    private String sectorName;
    private String krxSectorCode;   // 한국거래소 업종코드
    private String krxSectorName;   // 한국거래소 업종명
    private LocalDate establishDate; // 설립일 (YYYYMMDD)
    private String accountMonth;  // 결산월(MM)
    @CreationTimestamp
    private LocalDateTime ingestedAt;  // DB 저장 시각. 자동 주입

    // =========
    public void updateSector(String sectorCode, String sectorName) {
        this.sectorCode = sectorCode;
        this.sectorName = sectorName;
    }
}
