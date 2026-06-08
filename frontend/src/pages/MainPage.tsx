import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import "./MainPage.css";

interface Company {
    id: number;
    companyName: string;
    stockCode: string;
}

interface NewsItem {
    title: string;
    originallink: string;
    link: string;
    description: string;
    pubDate: string;
}

interface PopularStockEntry {
    companyId: number | null;
    companyName: string;
    stockCode: string;
    differenceRate?: number | null;
    transactionCnt?: number | null;
}

interface PopularStocksResponse {
    baseDate: string;
    topGainers: PopularStockEntry[];
    topVolumes: PopularStockEntry[];
}

const MainPage = () => {
    const [searchTerm, setSearchTerm] = useState("");
    const [results, setResults] = useState<Company[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [newsKeyword, setNewsKeyword] = useState("");
    const [newsResults, setNewsResults] = useState<NewsItem[]>([]);
    const [newsLoading, setNewsLoading] = useState(false);
    const [showNews, setShowNews] = useState(false);
    const [popularData, setPopularData] = useState<PopularStocksResponse | null>(null);
    const [popularLoading, setPopularLoading] = useState(true);
    const [popularError, setPopularError] = useState<string | null>(null);
    const navigate = useNavigate();
    useEffect(() => {
        if (searchTerm.trim() === "") {
            setResults([]);
            return;
        }

        setLoading(true);
        setError(null);

        const debounceTimer = setTimeout(() => {
            // 로컬 개발 환경에서는 프록시 사용, 배포 환경에서는 환경 변수 사용
            const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

            const apiUrl = `${apiBaseUrl}/api/company/search?keyword=${encodeURIComponent(
                searchTerm
            )}`;

            axios
                .get<Company[]>(apiUrl)
                .then((response) => {
                    const data = response.data;
                    if (Array.isArray(data)) {
                        setResults(data);
                    } else {
                        setResults([]);
                    }
                })
                .catch((err) => {
                    console.error("검색 에러 상세:", err);
                    if (err.response) {
                        console.error("응답 상태:", err.response.status);
                        console.error("응답 데이터:", err.response.data);
                        setError(`검색 중 오류가 발생했습니다. (${err.response.status})`);
                    } else if (err.request) {
                        console.error("요청은 보냈지만 응답을 받지 못함:", err.request);
                        setError("서버에 연결할 수 없습니다.");
                    } else {
                        setError("검색 중 오류가 발생했습니다.");
                    }
                })
                .finally(() => {
                    setLoading(false);
                });
        }, 300);

        return () => clearTimeout(debounceTimer);
    }, [searchTerm]);

    const handleCompanyClick = (companyId: number) => {
        navigate(`/company-detail/${companyId}`);
    };

    // 뉴스 검색
    const searchNews = async () => {
        if (newsKeyword.trim() === "") {
            setNewsResults([]);
            setShowNews(false);
            return;
        }

        setNewsLoading(true);
        // 로컬 개발 환경에서는 프록시 사용, 배포 환경에서는 환경 변수 사용
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const response = await axios.get<NewsItem[]>(
                `${apiBaseUrl}/api/news?keyword=${encodeURIComponent(newsKeyword)}`
            );
            setNewsResults(Array.isArray(response.data) ? response.data : []);
            setShowNews(true);
        } catch (err) {
            console.error("뉴스 검색 실패:", err);
            setNewsResults([]);
        } finally {
            setNewsLoading(false);
        }
    };

    const handleNewsSearch = (e: React.FormEvent) => {
        e.preventDefault();
        searchNews();
    };

    useEffect(() => {
        const fetchPopularStocks = async () => {
            try {
                setPopularLoading(true);
                setPopularError(null);
                const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';
                const response = await axios.get<PopularStocksResponse>(`${apiBaseUrl}/api/stocks/popular`);
                setPopularData(response.data);
            } catch (err) {
                console.error("인기 기업 데이터 로딩 실패:", err);
                setPopularError("인기 기업 정보를 불러올 수 없습니다.");
            } finally {
                setPopularLoading(false);
            }
        };
        fetchPopularStocks();
    }, []);

    const handlePopularClick = (entry: PopularStockEntry) => {
        if (entry.companyId) {
            navigate(`/company-detail/${entry.companyId}`);
        } else {
            alert("해당 기업 상세 정보를 찾을 수 없습니다.");
        }
    };

    const formatRate = (value?: number | null) => {
        if (value === undefined || value === null) return "-";
        return `${value.toFixed(2)}%`;
    };

    const sanitizeNewsText = (value?: string | null) => {
        if (!value) return "";
        const plain = value.replace(/<[^>]+>/g, "");
        if (typeof window === "undefined") {
            return plain
                .replace(/&quot;/g, '"')
                .replace(/&apos;/g, "'")
                .replace(/&amp;/g, "&")
                .replace(/&lt;/g, "<")
                .replace(/&gt;/g, ">");
        }
        const parser = new DOMParser();
        const doc = parser.parseFromString(plain, "text/html");
        return doc.body.textContent || "";
    };

    const formatKoreanUnit = (value?: number | null) => {
        if (value === undefined || value === null) return "-";
        const absValue = Math.abs(value);
        const sign = value < 0 ? "-" : "";

        const units = [
            { threshold: 1_0000_0000_0000, label: "조" },
            { threshold: 1_0000_0000, label: "억" },
            { threshold: 1_0000, label: "만" }
        ];

        for (const { threshold, label } of units) {
            if (absValue >= threshold) {
                return `${sign}${(absValue / threshold).toFixed(2)}${label}`;
            }
        }
        return `${sign}${absValue.toLocaleString()}`;
    };

    return (
        <div className="main-root">

            <main className="main-content">

                {/* ======================= */}
                {/* Hero Section (Google Style) */}
                {/* ======================= */}
                <section className="hero-section-clean">
                    <h1 className="hero-title-clean">BIZ Insight</h1>
                    <p className="hero-subtitle-clean">
                        기업 인사이트 | 단 한 번의 검색
                    </p>
                    <div className="search-container-clean">
                        <input
                            type="text"
                            placeholder="기업명을 입력하세요"
                            value={searchTerm}
                            onChange={(e) => setSearchTerm(e.target.value)}
                            className="search-input-clean"
                        />

                        <div className="search-state">
                            {loading && <div className="search-loading">검색 중...</div>}
                            {error && <div className="search-error">{error}</div>}
                        </div>

                        {Array.isArray(results) && results.length > 0 && (
                            <ul className="result-list">
                                {results.map((company) => (
                                    <li
                                        key={company.id}
                                        onClick={() => handleCompanyClick(company.id)}
                                        className="result-item"
                                    >
                                        <strong className="result-name">
                                            {company.companyName}
                                        </strong>
                                        <span className="result-code">
                                            {company.stockCode}
                                        </span>
                                    </li>
                                ))}
                            </ul>
                        )}

                        {Array.isArray(results) &&
                            results.length === 0 &&
                            searchTerm.trim() !== "" &&
                            !loading &&
                            !error && (
                                <div className="search-empty">
                                    검색 결과가 없습니다.
                                </div>
                            )}
                    </div>
                </section>

                {/* ======================= */}
                {/* Popular Companies (Optional) */}
                {/* ======================= */}
                <section className="popular-section">
                    <div className="popular-header">
                        <div>
                            <h2 className="popular-title">오늘 인기 기업</h2>
                            {popularData?.baseDate && (
                                <p className="popular-date">
                                    기준: {new Date(popularData.baseDate).toLocaleDateString("ko-KR")}
                                </p>
                            )}
                        </div>
                        {popularError && <span className="popular-error">{popularError}</span>}
                    </div>
                    {popularLoading ? (
                        <div className="popular-loading">인기 기업 데이터를 불러오는 중...</div>
                    ) : popularData ? (
                        <div className="popular-panels">
                            <div className="popular-panel">
                                <div className="popular-panel-header">
                                    <h3>등락률 TOP5</h3>
                                </div>
                                <ul className="popular-panel-list">
                                    {popularData.topGainers.map((entry, index) => (
                                        <li
                                            key={`${entry.stockCode}-${index}`}
                                            className="popular-panel-item"
                                            onClick={() => handlePopularClick(entry)}
                                        >
                                            <div>
                                                <div className="popular-company-name">{entry.companyName}</div>
                                                <div className="popular-company-code">{entry.stockCode}</div>
                                            </div>
                                            <span
                                                className={`popular-metric ${
                                                    entry.differenceRate && entry.differenceRate > 0
                                                        ? "up"
                                                        : entry.differenceRate && entry.differenceRate < 0
                                                        ? "down"
                                                        : ""
                                                }`}
                                            >
                                                {formatRate(entry.differenceRate)}
                                            </span>
                                        </li>
                                    ))}
                                </ul>
                            </div>
                            <div className="popular-panel">
                                <div className="popular-panel-header">
                                    <h3>거래량 TOP5</h3>
                                </div>
                                <ul className="popular-panel-list">
                                    {popularData.topVolumes.map((entry, index) => (
                                        <li
                                            key={`${entry.stockCode}-${index}`}
                                            className="popular-panel-item"
                                            onClick={() => handlePopularClick(entry)}
                                        >
                                            <div>
                                                <div className="popular-company-name">{entry.companyName}</div>
                                                <div className="popular-company-code">{entry.stockCode}</div>
                                            </div>
                                            <span className="popular-metric volume">
                                                {formatKoreanUnit(entry.transactionCnt)}
                                            </span>
                                        </li>
                                    ))}
                                </ul>
                            </div>
                        </div>
                    ) : (
                        <div className="popular-loading">표시할 데이터가 없습니다.</div>
                    )}
                </section>

                {/* ======================= */}
                {/* Information Sections (Apple Style) */}
                {/* ======================= */}

                <section className="info-section">
                    <div className="info-text">
                        <h2 className="info-title">기업 관계 네트워크</h2>
                        <p className="info-description">
                            협력, 경쟁, 투자 관계를 직관적으로 파악할 수 있는 <br/>기업 네트워크 뷰를 제공합니다.
                        </p>
                    </div>
                    <div className="info-visual placeholder-network"></div>
                </section>

                <section className="info-section reverse">
                    <div className="info-visual placeholder-financial"></div>

                    <div className="info-text">
                        <h2 className="info-title">재무 데이터 분석</h2>
                        <p className="info-description">
                            주요 재무 지표를 빠르게 비교 분석하고 <br/>기업의 재무 흐름을 이해하세요.
                        </p>
                    </div>
                </section>

                <section className={`info-section ${showNews ? 'news-expanded' : ''}`}>
                    <div className="info-text">
                        <h2 className="info-title">뉴스 검색</h2>
                        <p className="info-description">
                            최신 기업 뉴스와 중요한 시장 변동을 한눈에 확인할 수 있습니다.
                        </p>
                        <form onSubmit={handleNewsSearch} className="news-search-form">
                            <input
                                type="text"
                                placeholder="뉴스 키워드를 입력하세요"
                                value={newsKeyword}
                                onChange={(e) => setNewsKeyword(e.target.value)}
                                className="news-search-input"
                            />
                            <button type="submit" className="news-search-button" disabled={newsLoading}>
                                {newsLoading ? "검색 중..." : "검색"}
                            </button>
                        </form>
                    </div>
                    {!showNews && <div className="info-visual placeholder-news"></div>}
                    {showNews && (
                        <div className="news-results-container-full">
                            {newsResults.length > 0 ? (
                                <ul className="news-results-list">
                                    {newsResults.slice(0, 5).map((news, index) => (
                                        <li key={index} className="news-result-item">
                                            <a
                                                href={news.link}
                                                target="_blank"
                                                rel="noopener noreferrer"
                                                className="news-result-link"
                                            >
                                                <h3 className="news-result-title">
                                                    {sanitizeNewsText(news.title)}
                                                </h3>
                                                {news.description && (
                                                    <p className="news-result-description">
                                                        {sanitizeNewsText(news.description)}
                                                    </p>
                                                )}
                                                <span className="news-result-date">
                                                    {new Date(news.pubDate).toLocaleDateString('ko-KR')}
                                                </span>
                                            </a>
                                        </li>
                                    ))}
                                </ul>
                            ) : (
                                <p className="news-no-results">검색 결과가 없습니다.</p>
                            )}
                        </div>
                    )}
                </section>

            </main>
        </div>
    );
};

export default MainPage;
