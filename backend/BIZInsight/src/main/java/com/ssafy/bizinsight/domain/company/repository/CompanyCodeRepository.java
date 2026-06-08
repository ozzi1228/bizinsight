package com.ssafy.bizinsight.domain.company.repository;

import com.ssafy.bizinsight.domain.company.entity.CompanyCode;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CompanyCodeRepository extends JpaRepository<CompanyCode, Long> {

    @Query("SELECT c.corpCode FROM CompanyCode c")
    List<String> findAllCorpCodes();
}
