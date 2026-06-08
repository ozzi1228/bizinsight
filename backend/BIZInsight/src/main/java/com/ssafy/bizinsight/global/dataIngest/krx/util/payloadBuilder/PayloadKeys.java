package com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PayloadKeys {
    LOCALE("locale"),
    CSVXLS_ISNO("csvxls_isNo"),
    NAME("name"),
    URL("url"),

    MKT_TP_CD("mktTpCd"),
    ISU_SRT_CD("isuSrtCd"),
    ISU_SRT_CD2("isuSrtCd2"),
    SORT_TYPE("sortType"),

    SHARE("share"),
    MONEY("money"),

    MKT_ID("mktId"),
    SEG_TP_CD("segTpCd"),
    TRD_DD("trdDd"),
    CODENMISUSRTCD_FINDER_LISTISU0_3("codeNmisuSrtCd_finder_listisu0_3");

    private final String key;

    // ====== Index 값 ======

    @Getter
    @RequiredArgsConstructor
    public enum ShareIndex {
        ONE_STOCK("1"), THOUSAND("2"), MILLION("3");
        private final String value;
    }

    @Getter
    @RequiredArgsConstructor
    public enum MktIdIndex {
        ALL("ALL"), KOSPI("STK"), KOSDAQ("KSQ");
        private final String value;
    }

    @Getter
    @RequiredArgsConstructor
    public enum MktTpCdIndex {
        ALL("0"), KOSPI("1"), KOSDAQ("2"), KONEX("3");
        private final String value;
    }

    @Getter
    @RequiredArgsConstructor
    public enum MoneyIndex {
        WON("1"), THOUSAND("2"), MILLION("3");
        private final String value;
    }
}
