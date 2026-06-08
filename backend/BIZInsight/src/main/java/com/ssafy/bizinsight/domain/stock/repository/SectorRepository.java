package com.ssafy.bizinsight.domain.stock.repository;

import com.ssafy.bizinsight.domain.stock.entity.Sector;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SectorRepository extends JpaRepository<Sector, Long> {

    Optional<Sector> findBySectorNameIgnoreCaseAndMarketType(String sectorName, String marketType);

}
