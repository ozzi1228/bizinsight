package com.ssafy.bizinsight.global.dataIngest.krx.util.parser;

import com.ssafy.bizinsight.global.dataIngest.krx.dto.StockInfoRow;
import com.ssafy.bizinsight.global.util.AbstractCsvParser;
import com.ssafy.bizinsight.global.util.StringParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

@Component
public class StockInfoParser extends AbstractCsvParser<StockInfoRow> {

    @Override
    protected StockInfoRow parse(CSVRecord columns) {
        return new StockInfoRow(
            columns.get("표준코드"),
            columns.get("단축코드"),
            columns.get("한글 종목명"),
            columns.get("한글 종목약명"),
            columns.get("영문 종목명"),
            columns.get("상장일"),
            columns.get("시장구분"),
            StringParser.parseLong(columns.get("상장주식수"))
        );
    }
}
