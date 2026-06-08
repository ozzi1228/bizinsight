package com.ssafy.bizinsight.domain.company.repository;

import com.ssafy.bizinsight.domain.company.entity.Company;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByCorpCode(String corpCode);

    Optional<Company> findByStockCode(String stockCode);

    @Query("SELECT c.corpCode FROM Company c")
    List<String> findAllCorpCodes();

    List<Company> findByCorpName(String corpName);

    List<Company> findByCorpNameContaining(String corpName);

    List<Company> findByCorpNameContainingIgnoreCase(String corpName);
}