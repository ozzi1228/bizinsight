package com.ssafy.bizinsight.global.dataIngest.krx.util;

import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.FileToDownload;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.OtpPayloadBuilders;
import com.ssafy.bizinsight.global.dataIngest.krx.util.payloadBuilder.PayloadKeys;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
public class KrxDataDownloadClient {

    private final WebClient webClient;
    private final OtpPayloadBuilders otpPayloadBuilders;

    public KrxDataDownloadClient(OtpPayloadBuilders otpPayloadBuilders) {
        this.webClient = WebClient.builder()
            .baseUrl("https://data.krx.co.kr")
            .defaultHeaders(
                h -> {
                    h.add(HttpHeaders.USER_AGENT, "Mozilla/5.0");
                    h.add(HttpHeaders.ACCEPT,
                        "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7");
                    h.add(HttpHeaders.ACCEPT_ENCODING, "gzip, deflate, br, zstd");
                    h.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE);
                }
            )
            .codecs(configurer -> {configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024);})
            .build();
        this.otpPayloadBuilders = otpPayloadBuilders;
    }

    public Mono<String> getOtpCode(MultiValueMap<String, String> formData) {
        return this.webClient.post()
            .uri("/comm/fileDn/GenerateOTP/generate.cmd")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(BodyInserters.fromFormData(formData))
            .retrieve()
            .bodyToMono(String.class);
    }

    public Mono<byte[]> downloadCsv(FileToDownload file, Map<PayloadKeys, String> overrides) {

        MultiValueMap<String, String> payload = otpPayloadBuilders.build(file, overrides);

        return getOtpCode(payload)
            .flatMap(otp ->
                webClient.post()
                    .uri("/comm/fileDn/download_csv/download.cmd")
                    .body(BodyInserters.fromFormData("code", otp))
                    .exchangeToMono(response -> {
                        if (response.statusCode().is2xxSuccessful()) {
                            return response.bodyToMono(byte[].class);
                        } else {
                            return response.bodyToMono(String.class)
                                .flatMap(body -> Mono.error(
                                    new RuntimeException("KRX CSV 파일 다운로드 에러: " + body)));
                        }
                    })
            )
            .subscribeOn(Schedulers.boundedElastic());
    }

}
