package com.ssafy.bizinsight.domain.company.service;

import com.ssafy.bizinsight.domain.company.dto.response.DARTResponse;
import com.ssafy.bizinsight.domain.company.entity.Company;
import com.ssafy.bizinsight.domain.company.repository.CompanyRepository;
import com.ssafy.bizinsight.global.util.DateUtil;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class CompanyFetchService {

    private final CompanyRepository companyRepository;
    private final RestTemplate restTemplate;

    @Value("${dart.api-key}")
    private String dartApiKey;
    private final String dartRequestUrl = "https://opendart.fss.or.kr/api/company.json";

    @Transactional
    public Company getOneCompanyDataFromDart(String corpCode) {

        Optional<Company> optionalCompany = companyRepository.findByCorpCode(corpCode);

        if (optionalCompany.isPresent()) {
            return optionalCompany.get();
        }

        DARTResponse dartResponse = restTemplate.getForObject(
            dartRequestUrl + "?crtfc_key=" + dartApiKey + "&corp_code=" + corpCode,
            DARTResponse.class);

        Company company = Company.builder().corpName(dartResponse.getCorpName())
            .corpNameEng(dartResponse.getCorpNameEng()).corpCode(corpCode)
            .stockName(dartResponse.getStockName()).stockCode(dartResponse.getStockCode())
            .ceoName(dartResponse.getCeoName()).corporationClass(dartResponse.getCorporationClass())
            .juridicalNumber(dartResponse.getJuridicalNumber())
            .businessNumber(dartResponse.getBusinessNumber()).address(dartResponse.getAdres())
            .homeUrl(dartResponse.getHomeUrl()).irUrl(dartResponse.getIrUrl())
            .phoneNumber(dartResponse.getPhoneNumber()).faxNumber(dartResponse.getFaxNumber())
            .industryCode(dartResponse.getIndustryCode())
            .establishDate(DateUtil.toLocalDate(dartResponse.getEstablishDate()))
            .accountMonth(dartResponse.getAccountMonth()).build();

        companyRepository.save(company);

        return company;
    }
}
