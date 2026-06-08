package com.ssafy.bizinsight.domain.company.service;

import static com.ssafy.bizinsight.domain.company.util.TickerCSVReader.get;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.ssafy.bizinsight.domain.company.dto.ListCompanyXML;
import com.ssafy.bizinsight.domain.company.dto.response.CompanyDetailResponse;
import com.ssafy.bizinsight.domain.company.dto.response.CompanyInfoResponse;
import com.ssafy.bizinsight.domain.company.dto.response.SearchListResponse;
import com.ssafy.bizinsight.domain.company.entity.Company;
import com.ssafy.bizinsight.domain.company.entity.CompanyCode;
import com.ssafy.bizinsight.domain.company.entity.Ticker;
import com.ssafy.bizinsight.domain.company.repository.CompanyCodeRepository;
import com.ssafy.bizinsight.domain.company.repository.CompanyRepository;
import com.ssafy.bizinsight.domain.company.repository.TickerRepository;
import com.ssafy.bizinsight.domain.news.service.NewsService;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.io.ByteOrderMark;
import org.apache.commons.io.input.BOMInputStream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final TickerRepository tickerRepository;
    private final CompanyCodeRepository companyCodeRepository;
    private final CompanyFetchService companyFetchService;
    private final NewsService newsService;

    @Override
    @Transactional
    public List<Ticker> insertTickersByCSV(MultipartFile csvFile) {
        if (csvFile.isEmpty()) {
            throw new IllegalArgumentException("빈 파일입니다.");
        }

        try (InputStream raw = csvFile.getInputStream(); BOMInputStream bomIn = new BOMInputStream(
            raw, ByteOrderMark.UTF_8, ByteOrderMark.UTF_16LE,
            ByteOrderMark.UTF_16BE); Reader reader = new BufferedReader(
            new InputStreamReader(bomIn, StandardCharsets.UTF_8)); CSVParser parser = new CSVParser(
            reader, CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setTrim(true)
            .setIgnoreEmptyLines(true).build())) {

            List<Ticker> tickers = new ArrayList<>();
            List<Ticker> tickerTemp = new ArrayList<>();
            List<String> tickerWaitList = new ArrayList<>();

            for (CSVRecord r : parser) {
                String market = get(r, "market");
                String ticker = get(r, "ticker");
                String name = get(r, "name");

                if (market == null || ticker == null || name == null) {
                    continue;
                }

                tickerTemp.add(
                    Ticker.builder().market(market).companyName(name).stockCode(ticker).build());
                tickerWaitList.add(ticker);
            }

            Set<String> tickerAlreadyExist = new HashSet<>(
                tickerRepository.findExistingTickers(tickerWaitList));

            for (Ticker ticker : tickerTemp) {
                if (tickerAlreadyExist.contains(ticker.getStockCode())) {
                    continue;
                }

                tickers.add(ticker);
            }

            tickerRepository.saveAll(tickers);

            return tickers;
        } catch (IOException e) {
            throw new RuntimeException("CSV 파일 읽기 실패");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }


    @Transactional
    @Override
    public void insertCompanyCodesByXML(MultipartFile xmlFile) {
        try (InputStream inputStream = xmlFile.getInputStream()) {
            XmlMapper xmlMapper = new XmlMapper();
            ListCompanyXML result = xmlMapper.readValue(inputStream, ListCompanyXML.class);

            Set<String> allCorpCodes = new HashSet<>(companyCodeRepository.findAllCorpCodes());
            List<CompanyCode> companyCodes = new ArrayList<>();

            result.getList().forEach(item -> {
                if (item.getStockCode() != null && !item.getStockCode().isBlank()) {  // 비상장 기업 제외
                    if (!allCorpCodes.contains(item.getCorpCode())) {
                        companyCodes.add(CompanyCode.builder().corpCode(item.getCorpCode())
                            .stockCode(item.getStockCode()).build());
                    }
                }
            });

            companyCodeRepository.saveAll(companyCodes);
        } catch (Exception e) {
            throw new RuntimeException("XML 파싱 실패: " + e.getMessage(), e);
        }
    }

    @Transactional
    @Override
    public void insertCompanyByStockCode() {
        List<String> allCorpCodesHavingTicker = tickerRepository.findAllCorpCodesHavingTicker();

        Set<String> allCorpCodesInCompany = new HashSet<>(companyRepository.findAllCorpCodes());

        allCorpCodesHavingTicker.removeAll(allCorpCodesInCompany);

        for (String corpCode : allCorpCodesHavingTicker) {
            try {
                companyFetchService.getOneCompanyDataFromDart(corpCode);

                Thread.sleep(200);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public List<SearchListResponse> searchCompanyListByKeywords(String keyword) {
        List<Company> companies = companyRepository.findByCorpNameContainingIgnoreCase(keyword);

        List<SearchListResponse> searchListResponses = new ArrayList<>();

        for (Company company : companies) {
            searchListResponses.add(
                SearchListResponse.builder().id(company.getId()).companyName(company.getCorpName())
                    .stockCode(company.getStockCode()).build());
        }

        return searchListResponses;
    }

    @Override
    public CompanyDetailResponse searchCompanyDetail(Long companyId) {
        Company company = companyRepository.findById(companyId)
            .orElseThrow(() -> new IllegalArgumentException("기업 정보를 찾을 수 없습니다."));

        CompanyInfoResponse companyInfoResponse = CompanyInfoResponse.builder()
            .id(company.getId())  // ID
            .corpName(company.getCorpName())  // 회사 명
            .corpNameEng(company.getCorpNameEng())  // 회사 영문 명
            .corpCode(company.getCorpCode())  // 회사 코드
            .stockName(company.getStockName())  // 종목 명
            .stockCode(company.getStockCode())  // 종목 코드
            .ceoName(company.getCeoName())  // 대표자명
            .corporationClass(company.getCorporationClass())  // 법인구분
            .address(company.getAddress())  // 주소
            .homeUrl(company.getHomeUrl())  // 홈페이지
            .industryCode(company.getIndustryCode())  // 업종코드
            .establishDate(company.getEstablishDate())  // 설립일
            .accountMonth(company.getAccountMonth())  // 결산월
            .build();

        return CompanyDetailResponse.builder().companyInfo(companyInfoResponse)  // 회사 기본 정보
            .news(newsService.getNewsByDB(companyInfoResponse.getStockName()))  // 회사와 연관된 뉴스
            .build();
    }
}
