package com.ssafy.bizinsight.domain.news.repository;

import com.ssafy.bizinsight.domain.news.entity.News;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NewsRepository extends JpaRepository<News, Long> {

    boolean existsByUrl(String url);

    List<News> findByCompanyName(String companyName);

    Page<News> findByCompanyNameOrderByPublishedAtDesc(String companyName, Pageable pageable);
}