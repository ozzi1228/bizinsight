package com.ssafy.bizinsight.domain.stock.entity;

import com.ssafy.bizinsight.domain.company.dto.SectorDistributionRow;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(schema = "stock", indexes = {
    @Index(name = "idx_stock_cnt", columnList = "stock_cnt DESC"),
    @Index(name = "idx_market_cap", columnList = "market_cap DESC"),
    @Index(name = "idx_trading_volume_rate", columnList = "trading_volume_rate DESC"),
    @Index(name = "idx_transaction_amount_rate", columnList = "transaction_amount_rate DESC")
})
public class Sector {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sector_id")
    private Long id;
    private String marketType;
    private String sectorName;
    private Long companyCount;
    private Long stockCnt;
    private Long listedStockCnt;
    private Long marketCap;
    private Double marketCapRate;
    private Long tradingVolume;
    private Double tradingVolumeRate;
    private Long transactionAmount;
    private Double transactionAmountRate;
    private LocalDate baseDate;

    public void updateFrom(SectorDistributionRow r) {
        this.sectorName = r.sectorName();
        this.companyCount = r.companyCount();
        this.stockCnt = r.stockCount();
        this.listedStockCnt = r.listedStockCount();
        this.marketCap = r.marketCap();
        this.marketCapRate = r.marketCapRate();
        this.tradingVolume = r.tradingVolume();
        this.tradingVolumeRate = r.tradingVolumeRate();
        this.transactionAmount = r.transactionAmount();
        this.transactionAmountRate = r.transactionAmountRate();
        this.baseDate = LocalDate.now();
    }
}
