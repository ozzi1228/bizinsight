package com.ssafy.bizinsight.domain.stock.entity;

import com.ssafy.bizinsight.global.dataIngest.krx.dto.StockInfoRow;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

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
    @Index(name = "idx_sector_id", columnList = "sector_id")
})
public class Stock {
    @Id
    private String stockCode;
    private String stockStandardCode;

    private String market;

    private String korName;
    private String korNameShort;
    private String engName;

    private String krxSectorCode;
    private String krxSectorName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sector_id")
    private Sector krxSector;

    private String listedDate;

    private Long listedStockCnt;

    public void updateFrom(StockInfoRow r) {
        this.stockCode = r.stockCode();
        this.korName = r.nameKor();
        this.korNameShort = r.nameKorShort();
        this.engName = r.nameEng();
        this.listedDate = r.listedDate();
        this.market = r.marketType();
        this.listedStockCnt = r.listedShares();
    }

    public void updateKrxSector(Sector sector) {
        this.krxSector = sector;
    }

    public void updateKrxSectorName(String code, String krxSectorName) {
        this.krxSectorCode = code;
        this.krxSectorName = krxSectorName;
    }
}
