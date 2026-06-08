package com.ssafy.bizinsight.domain.company.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "company_code", schema = "company")
public class CompanyCode {

    @Id
    @Column(unique = true)
    private String corpCode;
    @Column(unique = true)
    private String stockCode;
}
