package com.ssafy.bizinsight.domain.company.dto.response;

import com.ssafy.bizinsight.domain.news.dto.response.CompanyDetailNewsResponse;
import java.util.List;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CompanyDetailResponse {

    private CompanyInfoResponse companyInfo;
    private List<CompanyDetailNewsResponse> news;
    //    private List<FinancialSnapshotDto> financialSnapshots;
//    private List<StockDailyPriceDto> stockPrices;
//    private List<CompanyRelationDto> relations;
}
//
//
//@Getter
//@Builder
//public class FinancialSnapshotDto {
//
//    private int fiscalYear;
//    private int fiscalQuarter;
//    private BigDecimal revenue;
//    private BigDecimal operatingIncome;
//    private BigDecimal netIncome;
//}
//
//@Getter
//@Builder
//public class StockDailyPriceDto {
//
//    private LocalDate tradeDate;
//    private BigDecimal open;
//    private BigDecimal close;
//    private BigDecimal high;
//    private BigDecimal low;
//    private Long volume;
//}
//
//@Getter
//@Builder
//public class CompanyRelationDto {
//
//    private String relationType;  // COMPETITOR / SUBSIDIARY / SHAREHOLDER ...
//    private String targetName;
//    private Long targetId;
//}
//
//@Getter
//@Builder
//public class NewsArticleDto {
//
//    private String title;
//    private String link;
//    private LocalDate publishedDate;
//}
