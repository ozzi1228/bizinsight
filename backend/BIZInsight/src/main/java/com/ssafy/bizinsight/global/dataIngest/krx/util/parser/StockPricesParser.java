package com.ssafy.bizinsight.global.dataIngest.krx.util.parser;

import com.ssafy.bizinsight.global.dataIngest.krx.dto.StockPricesRow;
import com.ssafy.bizinsight.global.util.AbstractCsvParser;
import com.ssafy.bizinsight.global.util.StringParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

@Component
public class StockPricesParser extends AbstractCsvParser<StockPricesRow> {

    @Override
    protected StockPricesRow parse(CSVRecord columns) {

        return new StockPricesRow(
            columns.get("종목코드"),
            StringParser.parseInt(columns.get("종가")),
            StringParser.parseInt(columns.get("대비")),
            StringParser.parseDouble(columns.get("등락률")),
            StringParser.parseInt(columns.get("시가")),
            StringParser.parseInt(columns.get("고가")),
            StringParser.parseInt(columns.get("저가")),
            StringParser.parseLong(columns.get("거래량")),
            StringParser.parseLong(columns.get("거래대금")),
            StringParser.parseLong(columns.get("시가총액"))
        );
    }
}
