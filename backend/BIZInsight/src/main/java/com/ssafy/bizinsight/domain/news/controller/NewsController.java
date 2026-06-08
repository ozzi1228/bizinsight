package com.ssafy.bizinsight.domain.news.controller;

import com.ssafy.bizinsight.domain.news.dto.response.CompanyDetailNewsResponse;
import com.ssafy.bizinsight.domain.news.dto.response.NewsResponse;
import com.ssafy.bizinsight.domain.news.service.NewsService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {

    private final NewsService newsService;

    @GetMapping("")
    public ResponseEntity<List<NewsResponse>> getNews(@RequestParam String keyword) {
        return ResponseEntity.ok(newsService.getNewsByAPI(keyword));
    }

    @GetMapping("/{companyName}")
    public ResponseEntity<List<CompanyDetailNewsResponse>> getNewsFromDB(
        @PathVariable String companyName) {
        return ResponseEntity.ok(newsService.getNewsByDB(companyName));
    }
}
