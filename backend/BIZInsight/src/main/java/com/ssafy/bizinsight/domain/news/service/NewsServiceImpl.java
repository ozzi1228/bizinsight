package com.ssafy.bizinsight.domain.news.service;

import com.ssafy.bizinsight.domain.news.dto.response.CompanyDetailNewsResponse;
import com.ssafy.bizinsight.domain.news.dto.response.NaverNewsResponse;
import com.ssafy.bizinsight.domain.news.dto.response.NewsResponse;
import com.ssafy.bizinsight.domain.news.entity.News;
import com.ssafy.bizinsight.domain.news.repository.NewsRepository;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.HtmlUtils;

@Service
@RequiredArgsConstructor
@Slf4j
public class NewsServiceImpl implements NewsService {

    private final NewsRepository newsRepository;

    private final String newsRequestUrl = "https://openapi.naver.com/v1/search/news.json";
    @Value("${naver.client-id}")
    private String naverClientId;
    @Value("${naver.client-secret}")
    private String naverClientSecret;

    @Transactional
    @Override
    public List<NewsResponse> getNewsByAPI(String keyword) {
        int display = 100;
        int start = 1;
        String sort = "date";  // sim : 정확도순 내림차순, date : 날짜순 내림차순

        String requestUrl =
            newsRequestUrl + "?query=" + keyword + "&display=" + display + "&start=" + start
                + "&sort=" + sort;

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Naver-Client-Id", naverClientId);
        headers.set("X-Naver-Client-Secret", naverClientSecret);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        RestTemplate restTemplate = new RestTemplate();

        ResponseEntity<NaverNewsResponse> response = restTemplate.exchange(requestUrl,
            HttpMethod.GET, entity, NaverNewsResponse.class);

        if (response.getBody() == null) {
            throw new IllegalArgumentException("API 요청 실패");  // TODO Error Code 수정
        }

        List<NewsResponse> newsResponseList = response.getBody().getItems();
        List<News> newsList = new ArrayList<>();

        for (NewsResponse newsResponse : newsResponseList) {
            if (newsResponse.getOriginallink() == null || newsResponse.getOriginallink()
                .isBlank()) {
                continue;
            } else if (newsRepository.existsByUrl(newsResponse.getOriginallink())) {
                continue;
            }

            News news = News.builder().companyId(1L)  // AutoIncrement
                .companyName(keyword)  // 검색한 회사의 이름
                .companyId(0L)  //  TODO 외부 주입 필요
                .url(newsResponse.getOriginallink()).title(sanitize(newsResponse.getTitle()))
                .sentiment(null)  // TODO 우선 null
                .publishedAt(ZonedDateTime.parse(newsResponse.getPubDate(),
                    DateTimeFormatter.RFC_1123_DATE_TIME).toLocalDateTime())  // 발행 시간
                .build();

            newsList.add(news);
        }

        newsRepository.saveAll(newsList);

        return newsResponseList.stream()
            .map(item -> new NewsResponse(
                sanitize(item.getTitle()),
                item.getOriginallink(),
                item.getLink(),
                sanitize(item.getDescription()),
                item.getPubDate()
            ))
            .toList();
    }

    @Override
    public List<CompanyDetailNewsResponse> getNewsByDB(String keyword) {
        List<News> newsInDB = findRecentNews(keyword);

        if (newsInDB.size() < 5) {
            try {
                getNewsByAPI(keyword);
                newsInDB = findRecentNews(keyword);
            } catch (Exception e) {
                log.warn("네이버 뉴스 API 호출 실패 - keyword: {}", keyword, e);
            }
        }

        List<CompanyDetailNewsResponse> newsResponseList = new ArrayList<>();

        for (News news : newsInDB) {
            newsResponseList.add(CompanyDetailNewsResponse.builder()
                .title(sanitize(news.getTitle()))  // 정규식으로 <b> 태그 제거
                .link(news.getUrl()).pubDate(news.getPublishedAt().toString()).build());
        }

        return newsResponseList;
    }

    private List<News> findRecentNews(String keyword) {
        return newsRepository.findByCompanyNameOrderByPublishedAtDesc(keyword,
            PageRequest.of(0, 5)).getContent();
    }

    private String sanitize(String value) {
        if (value == null) {
            return null;
        }
        String withoutTags = value.replaceAll("<[^>]*>", "");
        return HtmlUtils.htmlUnescape(withoutTags);
    }
}
