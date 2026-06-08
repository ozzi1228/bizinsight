package com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder;

import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

@Component
public class OtpPayloadBuilders {

    public MultiValueMap<String, String> build(FileToDownload file, Map<PayloadKeys, String> overrides) {

        LinkedMultiValueMap<String, String> payload = new LinkedMultiValueMap<>();

        file.getDefaultFields().forEach((key, value) -> payload.add(key.getKey(), value));

        if (overrides != null) {
            overrides.forEach((key, value) -> payload.add(key.getKey(), value));
        }

        return payload;
    }
}
