package com.ssafy.bizinsight.global.dataIngest.krx.util.parser;

import com.ssafy.bizinsight.global.dataIngest.krx.dto.CompanyInfoRow;
import com.ssafy.bizinsight.global.util.AbstractCsvParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

@Component
public class CompanyInfoParser extends AbstractCsvParser<CompanyInfoRow> {

    @Override
    protected CompanyInfoRow parse(CSVRecord c) {
        return new CompanyInfoRow(
            c.get("종목코드"), // stockCode
            c.get("업종코드"), // sectorCode
            c.get("업종명")  // sectorName
        );
    }
}

