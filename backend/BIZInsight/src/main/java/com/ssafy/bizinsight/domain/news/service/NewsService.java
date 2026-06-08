package com.ssafy.bizinsight.domain.news.service;

import com.ssafy.bizinsight.domain.news.dto.response.CompanyDetailNewsResponse;
import com.ssafy.bizinsight.domain.news.dto.response.NewsResponse;
import java.util.List;

public interface NewsService {

    List<NewsResponse> getNewsByAPI(String keyword);

    List<CompanyDetailNewsResponse> getNewsByDB(String keyword);
}
