package com.ssafy.bizinsight.domain.company.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompanyXML {

    @JacksonXmlProperty(localName = "corp_code")
    private String corpCode;

    @JacksonXmlProperty(localName = "corp_name")
    private String corpName;

    @JacksonXmlProperty(localName = "corp_eng_name")
    private String corpEngName;

    @JacksonXmlProperty(localName = "stock_code")
    private String stockCode;

    @JacksonXmlProperty(localName = "modify_date")
    private String modifyDate;
}
