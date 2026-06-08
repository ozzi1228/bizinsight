package com.ssafy.bizinsight.global.dataIngest;

import com.ssafy.bizinsight.global.dataIngest.krx.service.KrxMasterIngestService;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/ingest")
public class DataIngestController {

    private final KrxMasterIngestService masterIngestService;

    @PostMapping("/krx")
    public ResponseEntity<String> runKrxIngest(
        @RequestParam(defaultValue = "700") int days,
        @RequestParam LocalDate date
    ) {
        masterIngestService.ingestAllKrxData(days, date);
        return ResponseEntity.ok("KRX 백필 시작");
    }
}
