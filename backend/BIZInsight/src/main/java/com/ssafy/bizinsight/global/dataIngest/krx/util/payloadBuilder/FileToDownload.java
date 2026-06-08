package com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder;

import static java.util.Map.entry;

import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys.MktIdIndex;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys.MktTpCdIndex;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys.MoneyIndex;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys.ShareIndex;
import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum FileToDownload {
    STOCK_INFO(
        "전종목 기본정보",
        Map.of(
            PayloadKeys.LOCALE, "ko_KR",
            PayloadKeys.CSVXLS_ISNO, "false",
            PayloadKeys.NAME, "fileDown",
            PayloadKeys.MKT_ID, MktIdIndex.ALL.getValue(),
            PayloadKeys.SHARE, ShareIndex.ONE_STOCK.getValue(),
            PayloadKeys.URL, "dbms/MDC/STAT/standard/MDCSTAT01901"
        )
    ),

    COMPANY_INFO(
        "상장회사 상세정보",
        Map.ofEntries(
            entry(PayloadKeys.LOCALE, "ko_KR"),
            entry(PayloadKeys.CSVXLS_ISNO, "false"),
            entry(PayloadKeys.NAME, "fileDown"),
            entry(PayloadKeys.MKT_TP_CD, MktTpCdIndex.ALL.getValue()),
            entry(PayloadKeys.SHARE, ShareIndex.ONE_STOCK.getValue()),
            entry(PayloadKeys.MONEY, MoneyIndex.WON.getValue()),
            entry(PayloadKeys.URL, "dbms/MDC/STAT/standard/MDCSTAT03402"),
            entry(PayloadKeys.ISU_SRT_CD, "ALL"),
            entry(PayloadKeys.ISU_SRT_CD2, "ALL"),
            entry(PayloadKeys.CODENMISUSRTCD_FINDER_LISTISU0_3, "AP%EC%8B%9C%EC%8A%A4%ED%85%9C")
        )
    ),

    SECTOR_DISTRIBUTION(
        "업종별 분포",
        Map.of(
            PayloadKeys.LOCALE, "ko_KR",
            PayloadKeys.CSVXLS_ISNO, "false",
            PayloadKeys.NAME, "fileDown",
            PayloadKeys.MKT_ID, MktIdIndex.KOSPI.getValue(),
            PayloadKeys.SEG_TP_CD, "ALL",
            PayloadKeys.MONEY, MoneyIndex.WON.getValue(),
            PayloadKeys.SHARE, ShareIndex.ONE_STOCK.getValue(),
            PayloadKeys.URL, "dbms/MDC/STAT/standard/MDCSTAT03801"
        )
    ),

    SECTOR_CLASSIFICATION(
        "업종 분류",
        Map.of(
            PayloadKeys.LOCALE, "ko_KR",
            PayloadKeys.CSVXLS_ISNO, "false",
            PayloadKeys.MKT_ID, MktIdIndex.KOSPI.getValue(),
            PayloadKeys.MONEY, MoneyIndex.WON.getValue(),
            PayloadKeys.URL, "dbms/MDC/STAT/standard/MDCSTAT03901"
        )
    ),

    STOCK_PRICES(
        "전종목 시세",
        Map.of(
            PayloadKeys.LOCALE, "ko_KR",
            PayloadKeys.CSVXLS_ISNO, "false",
            PayloadKeys.NAME, "fileDown",
            PayloadKeys.URL, "dbms/MDC/STAT/standard/MDCSTAT01501",
            PayloadKeys.MONEY, MoneyIndex.WON.getValue(),
            PayloadKeys.SHARE, ShareIndex.ONE_STOCK.getValue(),
            PayloadKeys.MKT_ID, MktIdIndex.ALL.getValue()
        )
    );

    private final String menu;
    private final Map<PayloadKeys, String> defaultFields;
}
