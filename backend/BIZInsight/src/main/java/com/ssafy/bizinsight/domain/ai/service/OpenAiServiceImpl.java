package com.ssafy.bizinsight.domain.ai.service;

import com.ssafy.bizinsight.domain.ai.util.OpenAiClient;
import com.ssafy.bizinsight.domain.ai.util.PromptBuilder;
import com.ssafy.bizinsight.domain.company.entity.Company;
import com.ssafy.bizinsight.domain.company.repository.CompanyRepository;
import com.ssafy.bizinsight.infra.redis.entity.AiResponseCacheEntity;
import com.ssafy.bizinsight.infra.redis.repository.AiResponseCacheRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class OpenAiServiceImpl implements OpenAiService {

    private final OpenAiClient openAiClient;
    private final PromptBuilder promptBuilder;
    private final CompanyRepository companyRepository;
    private final AiResponseCacheRepository aiResponseCacheRepository;

    @Value("${ai.cache.ttl-seconds:604800}")
    private long aiCacheTtlSeconds;

    @Override
    public Mono<?> newsCompleteData(String newsJson) {
        return null;
    }

    @Override
    public Mono<String> relatedCompaniesGraph(Long companyId) {
        String cacheKey = "relatedCompaniesGraph:" + companyId;

        return Mono.fromCallable(() -> aiResponseCacheRepository.findById(cacheKey))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(cached -> {
                    if (cached.isPresent()) {
                        return Mono.just(sanitizeResponse(cached.get().getResponse()));
                    }

                    return Mono.fromCallable(() -> {
                                Company company = companyRepository.findById(companyId)
                                        .orElseThrow(() -> new RuntimeException("기업 정보를 찾을 수 없습니다"));

                                return promptBuilder.buildRelatedCompaniesGraphPrompt(
                                        company.getCorpName()
                                );
                            })
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(openAiClient::getChatCompletionAsync)
                            .map(this::sanitizeResponse)
                            .flatMap(response -> Mono.fromCallable(() -> {
                                        aiResponseCacheRepository.save(
                                                AiResponseCacheEntity.builder()
                                                        .key(cacheKey)
                                                        .response(response)
                                                        .ttl(aiCacheTtlSeconds)
                                                        .build()
                                        );
                                        return response;
                                    })
                                    .subscribeOn(Schedulers.boundedElastic()));
                })
                .onErrorResume(e ->
                        Mono.just("""
                                {
                                  "error": "%s"
                                }
                                """.formatted(e.getMessage()))
                );
    }

    @Override
    public Mono<String> relationAnalyzeReport(Long baseCompanyId, Long compareCompanyId) {
        String cacheKey = "relationAnalyzeReport:v2:" + baseCompanyId + ":" + compareCompanyId;

        return Mono.fromCallable(() -> aiResponseCacheRepository.findById(cacheKey))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(cached -> {
                    if (cached.isPresent()) {
                        return Mono.just(sanitizeResponse(cached.get().getResponse()));
                    }

                    return Mono.fromCallable(() -> {
                                Company baseCompany = companyRepository.findById(baseCompanyId)
                                        .orElseThrow(() -> new RuntimeException("기준 기업을 찾을 수 없습니다"));
                                Company compareCompany = companyRepository.findById(compareCompanyId)
                                        .orElseThrow(() -> new RuntimeException("비교 기업을 찾을 수 없습니다"));

                                return promptBuilder.buildRelationAnalyzeReportPrompt(
                                        baseCompany.getCorpName(), compareCompany.getCorpName()
                                );
                            })
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(openAiClient::getChatCompletionAsync)
                            .map(this::sanitizeResponse)
                            .flatMap(response -> Mono.fromCallable(() -> {
                                        aiResponseCacheRepository.save(
                                                AiResponseCacheEntity.builder()
                                                        .key(cacheKey)
                                                        .response(response)
                                                        .ttl(aiCacheTtlSeconds)
                                                        .build()
                                        );
                                        return response;
                                    })
                                    .subscribeOn(Schedulers.boundedElastic()));
                });
    }

    @Override
    public Mono<String> relationAnalyzeGraph(Long baseCompanyId, Long compareCompanyId) {
        String cacheKey = "relationAnalyzeGraph:" + baseCompanyId + ":" + compareCompanyId;

        return Mono.fromCallable(() -> aiResponseCacheRepository.findById(cacheKey))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(cached -> {
                    if (cached.isPresent()) {
                        return Mono.just(sanitizeResponse(cached.get().getResponse()));
                    }

                    return Mono.fromCallable(() -> {
                                Company baseCompany = companyRepository.findById(baseCompanyId)
                                        .orElseThrow(() -> new RuntimeException("기준 기업을 찾을 수 없습니다"));
                                Company compareCompany = companyRepository.findById(compareCompanyId)
                                        .orElseThrow(() -> new RuntimeException("비교 기업을 찾을 수 없습니다"));

                                return promptBuilder.buildRelationAnalyzeGraphPrompt(
                                        baseCompany.getCorpName(), compareCompany.getCorpName()
                                );
                            })
                            .subscribeOn(Schedulers.boundedElastic())
                            .flatMap(openAiClient::getChatCompletionAsync)
                            .map(this::sanitizeResponse)
                            .flatMap(response -> Mono.fromCallable(() -> {
                                        aiResponseCacheRepository.save(
                                                AiResponseCacheEntity.builder()
                                                        .key(cacheKey)
                                                        .response(response)
                                                        .ttl(aiCacheTtlSeconds)
                                                        .build()
                                        );
                                        return response;
                                    })
                                    .subscribeOn(Schedulers.boundedElastic()));
                });
    }

    private String sanitizeResponse(String response) {
        if (response == null) {
            return null;
        }
        String trimmed = response.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline >= 0) {
                trimmed = trimmed.substring(firstNewline + 1).trim();
            } else {
                trimmed = trimmed.substring(3).trim();
            }
        }
        if (trimmed.endsWith("```")) {
            trimmed = trimmed.substring(0, trimmed.length() - 3).trim();
        }
        return trimmed;
    }
}
