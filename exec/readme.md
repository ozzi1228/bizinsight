1. 
* Java17, Spring Boot

* 배포 env 파일 
```
DB_URL=jdbc:postgresql://k13a109.p.ssafy.io:5432/bizinsight
POSTGRES_DB=bizinsight
POSTGRES_USER=postgres
POSTGRES_PASSWORD=ssafya109db

REDIS_HOST=redis
REDIS_PORT=6379
REDIS_PASSWORD=ssafya109redis

NAVER_CLIENT_ID=m_wg55QAj_nMMCWrLFQy
NAVER_CLIENT_SECRET=BnCOPIZNrd

GPT_API_KEY=S13P32A109-c6c40da8-6b92-492a-953d-d25224ae5b8d

DART_API_KEY=2285b6cc2f8fe1e063accde47dd600ecc7eb2bb2


STOCK_APP_KEY=PS683IT7knAJvERJ7NZ0N21w7ouVq25eKcRW
STOCK_APP_SECRET=LOglfuDHRnW+EtsoUennf4EGiFu7VjnbZiD05xffpX9nH6uftFt65vIAr4Taq6dHZKxP2GePTJnlljW0M4lBdWseS0KpHLbu3KPqfGMabVdy9m6Z7vW4VLqSg5GnLJjs8VinC2ZKrG6cd0QoUVTY1egnaN+zNuq5ftVn8YtvB4PkiRvSTgI=

VITE_API_BASE_URL=http://k13a109.p.ssafy.io
```

2. 외부 서비스 인증 필요 없음

3. 별도 첨부

4.
    * Main page
        서비스 소개 페이지.

        상단 중앙에 기업 검색창 클릭.
        기업명 검색.
        해당하는 기업명 클릭.
        상세 페이지(서비스 페이지)로 이동.

        오늘의 인기 기업 / 거래량 TOP5 기업 리스트 목록 출력.
        기업 클릭 시 해당 기업 상세 페이지로 이동.
        
        기업명 검색.
        연관 뉴스 목록 출력.

    * Service page
        기업 정보 제공.
        기업 주가 정보 제공
        기업의 계열, 협력, 경쟁사 정보 제공
        기업의 연관 뉴스 목록 제공.

        기간별 / 종가, 시가총액, 거래량 그래프로 시각화.
        비교할 기업명 검색 > 해당 기업도 그래프에 추가.

        관계(계열, 혐력, 경쟁, 기타)를 선택 시 해당 기업와 연관된 기업 표기. 

        비교할 기업 검색.
        해당 기업과 현재 기업의 관계를 시각화.
        기술, 도메인 등 상세 정보 포함.

        AI가 요약한 리포트 생성 후 출력.
        
        현재 기업의 뉴스 리스트 조회.
        클릭 시 뉴스 페이지로 이동.

        