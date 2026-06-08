package com.ssafy.bizinsight.domain.stock.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
@Table(
    schema = "stock",
    indexes = {
        @Index(name = "idx_stock_code", columnList = "stock_code"),
        @Index(name = "idx_base_date", columnList = "base_date")
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "unq_base_date_and_stock_code",
            columnNames = {"base_date", "stock_code"}
        )
    }
)
public class StockPricesHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stock_price_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stock_code", nullable = false)
    private Stock stock;

    @Column(name = "base_date", nullable = false)
    private LocalDate baseDate;

    private int endPrice;
    private int difference;
    private double differenceRate;
    private int startPrice;
    private int highPrice;
    private int lowPrice;
    private long transactionCnt;
    private long transactionAmount;
    private long marketCap;
}
