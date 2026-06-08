package com.ssafy.bizinsight.global.dataIngest.krx.util.parser;

import com.ssafy.bizinsight.domain.company.dto.SectorDistributionRow;
import com.ssafy.bizinsight.global.util.AbstractCsvParser;
import com.ssafy.bizinsight.global.util.StringParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

@Component
public class SectorDistributionParser extends AbstractCsvParser<SectorDistributionRow> {

    @Override
    protected SectorDistributionRow parse(CSVRecord cols) {
        return new SectorDistributionRow(
            cols.get("업종명"),
            StringParser.parseLong(cols.get("회사수")),
            StringParser.parseLong(cols.get("종목수")),
            StringParser.parseLong(cols.get("상장주식수")),
            StringParser.parseLong(cols.get("시가총액_금액")),
            StringParser.parseDouble(cols.get("시가총액_비중")),
            StringParser.parseLong(cols.get("거래량_수량")),
            StringParser.parseDouble(cols.get("거래량_비중")),
            StringParser.parseLong(cols.get("거래대금_금액")),
            StringParser.parseDouble(cols.get("거래대금_비중"))
        );
    }
}
