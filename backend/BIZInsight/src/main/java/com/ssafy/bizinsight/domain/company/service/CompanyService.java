package com.ssafy.bizinsight.domain.company.service;

import com.ssafy.bizinsight.domain.company.dto.response.CompanyDetailResponse;
import com.ssafy.bizinsight.domain.company.dto.response.SearchListResponse;
import com.ssafy.bizinsight.domain.company.entity.Ticker;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface CompanyService {

    List<Ticker> insertTickersByCSV(MultipartFile csvFile);

    void insertCompanyCodesByXML(MultipartFile xmlFile);

    void insertCompanyByStockCode();

    List<SearchListResponse> searchCompanyListByKeywords(String keyword);

    CompanyDetailResponse searchCompanyDetail(Long companyId);
}
