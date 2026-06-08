package com.ssafy.bizinsight.domain.news.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "news")
public class News {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "news_id")
    private Long newsId;  // PK

    private String companyName;  // 검색한 회사의 이름
    private Long companyId;  // 회사 ID            TODO 관계 매핑 필요

    @Column(unique = true, length = 1000) // 네이버 리다이렉트 URL이 길 수 있어 길이 여유
    private String url;  // 기사 URL
    private String title;  // 기사 제목
    private NewsSentiment sentiment;  // 분류(긍정, 부정, 중립)
    private LocalDateTime publishedAt;  // 뉴스 발행 시각
    @CreationTimestamp
    private LocalDateTime ingestedAt;  // DB 저장 시각. 자동 주입
}