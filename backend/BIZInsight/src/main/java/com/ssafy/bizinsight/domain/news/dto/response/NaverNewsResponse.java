package com.ssafy.bizinsight.domain.news.dto.response;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class NaverNewsResponse {

    private List<NewsResponse> items;
}