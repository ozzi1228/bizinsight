package com.ssafy.bizinsight.domain.company.util;

import com.fasterxml.jackson.dataformat.xml.XmlFactory;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.ssafy.bizinsight.domain.company.dto.CompanyXML;
import java.io.File;

public class CompanyXMLParser {

    public static CompanyXML parse(File xmlFile) throws Exception {
        // 인코딩 선언이 있으니 보통은 XmlMapper가 알아서 처리
        XmlMapper mapper = new XmlMapper(new XmlFactory());
        // 대용량이면 아래처럼 streaming(woodstox) 활성화된 기본 XmlMapper로 바로 readValue 가능
        return mapper.readValue(xmlFile, CompanyXML.class);
    }

    // 문자열로 읽고 싶다면
    public static CompanyXML parse(String xml) throws Exception {
        XmlMapper mapper = new XmlMapper();

        return mapper.readValue(xml, CompanyXML.class);
    }
}