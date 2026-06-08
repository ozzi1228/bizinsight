package com.ssafy.bizinsight.global.dataIngest.krx.util.parser;

import com.ssafy.bizinsight.global.dataIngest.krx.dto.SectorClassificationRow;
import com.ssafy.bizinsight.global.util.AbstractCsvParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

@Component
public class SectorClassificationParser extends AbstractCsvParser<SectorClassificationRow> {

    @Override
    protected SectorClassificationRow parse(CSVRecord c) {

        return new SectorClassificationRow(
            c.get("종목코드"),
            c.get("업종명")
        );
    }
}
