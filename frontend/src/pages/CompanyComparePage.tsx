import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from "recharts";
import ForceGraph2D from "react-force-graph-2d";
import "./CompanyComparePage.css";

interface Company {
    id: number;
    companyName: string;
    stockCode: string;
}

interface CompanyDetails {
    id: number;
    corpName: string;
    stockCode: string;
}

interface StockPriceResponse {
    date: string;
    stockValues: Record<string, number>;
}

interface GraphNode {
    id: string;
    label: string;
    type: string;
}

interface GraphEdge {
    source: string;
    target: string;
    label?: string;
    type?: string;
}

interface GraphData {
    nodes: GraphNode[];
    links?: any[];
    edges?: GraphEdge[];
}

type TabType = "report" | "graph" | "stock";

const CompanyComparePage = () => {
    const navigate = useNavigate();
    const [searchTerm1, setSearchTerm1] = useState("");
    const [searchTerm2, setSearchTerm2] = useState("");
    const [results1, setResults1] = useState<Company[]>([]);
    const [results2, setResults2] = useState<Company[]>([]);
    const [company1, setCompany1] = useState<CompanyDetails | null>(null);
    const [company2, setCompany2] = useState<CompanyDetails | null>(null);
    const [activeTab, setActiveTab] = useState<TabType>("report");
    const [reportText, setReportText] = useState<string>("");
    const [reportLoading, setReportLoading] = useState(false);
    const [graphData, setGraphData] = useState<GraphData | null>(null);
    const [graphLoading, setGraphLoading] = useState(false);
    const [stockData, setStockData] = useState<any[]>([]);
    const [stockLoading, setStockLoading] = useState(false);
    const [stockType, setStockType] = useState<string>("종가");

    // 회사 검색
    const searchCompanies = async (keyword: string, setResults: (results: Company[]) => void) => {
        if (keyword.trim() === "") {
            setResults([]);
            return;
        }

        // 로컬 개발 환경에서는 프록시 사용, 배포 환경에서는 환경 변수 사용
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const response = await axios.get<Company[]>(
                `${apiBaseUrl}/api/company/search?keyword=${encodeURIComponent(keyword)}`
            );
            setResults(Array.isArray(response.data) ? response.data : []);
        } catch (err) {
            console.error("검색 실패:", err);
            setResults([]);
        }
    };

    useEffect(() => {
        const timer = setTimeout(() => {
            searchCompanies(searchTerm1, setResults1);
        }, 300);
        return () => clearTimeout(timer);
    }, [searchTerm1]);

    useEffect(() => {
        const timer = setTimeout(() => {
            searchCompanies(searchTerm2, setResults2);
        }, 300);
        return () => clearTimeout(timer);
    }, [searchTerm2]);

    // 회사 상세 정보 가져오기
    const fetchCompanyDetails = async (companyId: number): Promise<CompanyDetails | null> => {
        // 로컬 개발 환경에서는 프록시 사용, 배포 환경에서는 환경 변수 사용
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const response = await axios.get<{ companyInfo: CompanyDetails }>(
                `${apiBaseUrl}/api/company/search/${companyId}`
            );
            return response.data.companyInfo;
        } catch (err) {
            console.error("회사 정보 로딩 실패:", err);
            return null;
        }
    };

    const handleCompanySelect = async (company: Company, setCompany: (c: CompanyDetails | null) => void) => {
        const details = await fetchCompanyDetails(company.id);
        if (details) {
            setCompany(details);
        }
    };

    // 관계 분석 레포트 가져오기
    const fetchReport = async () => {
        if (!company1?.id || !company2?.id) return;

        setReportLoading(true);
        // 로컬 개발 환경에서는 프록시 사용, 배포 환경에서는 환경 변수 사용
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const response = await axios.post<string>(
                `${apiBaseUrl}/api/company/${company1.id}/analysis-report?compare=${company2.id}`
            );
            setReportText(response.data);
        } catch (err) {
            console.error("레포트 로딩 실패:", err);
            setReportText("레포트를 불러오는 데 실패했습니다.");
        } finally {
            setReportLoading(false);
        }
    };

    // 관계 분석 그래프 가져오기
    const fetchGraph = async () => {
        if (!company1?.id || !company2?.id) return;

        setGraphLoading(true);
        // 로컬 개발 환경에서는 프록시 사용, 배포 환경에서는 환경 변수 사용
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const response = await axios.post<string>(
                `${apiBaseUrl}/api/company/${company1.id}/analysis-graph?compare=${company2.id}`
            );

            let parsedData;
            try {
                parsedData = JSON.parse(response.data);
            } catch {
                const jsonMatch = response.data.match(/\{[\s\S]*\}/);
                if (jsonMatch) {
                    parsedData = JSON.parse(jsonMatch[0]);
                } else {
                    console.error("JSON 파싱 실패");
                    return;
                }
            }

            if (parsedData.nodes && parsedData.edges) {
                // edges를 links로 변환
                const graphDataForForceGraph = {
                    nodes: parsedData.nodes,
                    links: parsedData.edges.map((edge: GraphEdge) => ({
                        source: edge.source,
                        target: edge.target,
                        label: edge.label,
                        type: edge.type
                    }))
                };
                setGraphData(graphDataForForceGraph as any);
            } else {
                console.error("그래프 데이터 구조 오류:", parsedData);
            }
        } catch (err) {
            console.error("그래프 데이터 로딩 실패:", err);
        } finally {
            setGraphLoading(false);
        }
    };

    // 주식 가격 데이터 가져오기
    const fetchStockData = async () => {
        if (!company1?.stockCode || !company2?.stockCode) return;

        setStockLoading(true);
        // 로컬 개발 환경에서는 프록시 사용, 배포 환경에서는 환경 변수 사용
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const endDate = new Date();
            const startDate = new Date();
            startDate.setMonth(startDate.getMonth() - 3);

            const response = await axios.post<StockPriceResponse[]>(
                `${apiBaseUrl}/api/stocks/history`,
                {
                    stockCodesToCompare: [company1.stockCode, company2.stockCode],
                    startDate: startDate.toISOString().split('T')[0],
                    endDate: endDate.toISOString().split('T')[0],
                    type: stockType,
                }
            );

            const sortedData = response.data
                .sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime())
                .map((item) => {
                    const chartData: any = { date: item.date };
                    Object.keys(item.stockValues).forEach((stockCode) => {
                        chartData[stockCode] = item.stockValues[stockCode];
                    });
                    return chartData;
                });
            setStockData(sortedData);
        } catch (err) {
            console.error("주식 데이터 로딩 실패:", err);
        } finally {
            setStockLoading(false);
        }
    };

    // 탭 변경 시 데이터 로드
    useEffect(() => {
        if (activeTab === "report" && company1?.id && company2?.id && !reportText) {
            fetchReport();
        }
        if (activeTab === "graph" && company1?.id && company2?.id && !graphData) {
            fetchGraph();
        }
        if (activeTab === "stock" && company1?.stockCode && company2?.stockCode) {
            fetchStockData();
        }
    }, [activeTab, company1?.id, company2?.id, company1?.stockCode, company2?.stockCode, stockType]);

    return (
        <div className="compare-root">
            <div className="compare-content-wrapper">
                <button
                    type="button"
                    className="back-button"
                    onClick={() => navigate("/")}
                >
                    <span className="back-arrow">←</span>
                    <span>메인으로 돌아가기</span>
                </button>

                <h1 className="compare-title">기업 비교 분석</h1>

                {/* Company Selection */}
                <div className="company-selection">
                    <div className="company-selector">
                        <label className="selector-label">첫 번째 기업</label>
                        <input
                            type="text"
                            placeholder="기업명을 입력하세요"
                            value={searchTerm1}
                            onChange={(e) => setSearchTerm1(e.target.value)}
                            className="selector-input"
                        />
                        {results1.length > 0 && (
                            <ul className="selector-results">
                                {results1.map((company) => (
                                    <li
                                        key={company.id}
                                        onClick={() => {
                                            handleCompanySelect(company, setCompany1);
                                            setSearchTerm1("");
                                            setResults1([]);
                                        }}
                                        className="selector-result-item"
                                    >
                                        <strong>{company.companyName}</strong>
                                        <span>{company.stockCode}</span>
                                    </li>
                                ))}
                            </ul>
                        )}
                        {company1 && (
                            <div className="selected-company">
                                선택: <strong>{company1.corpName}</strong> ({company1.stockCode})
                            </div>
                        )}
                    </div>

                    <div className="company-selector">
                        <label className="selector-label">두 번째 기업</label>
                        <input
                            type="text"
                            placeholder="기업명을 입력하세요"
                            value={searchTerm2}
                            onChange={(e) => setSearchTerm2(e.target.value)}
                            className="selector-input"
                        />
                        {results2.length > 0 && (
                            <ul className="selector-results">
                                {results2.map((company) => (
                                    <li
                                        key={company.id}
                                        onClick={() => {
                                            handleCompanySelect(company, setCompany2);
                                            setSearchTerm2("");
                                            setResults2([]);
                                        }}
                                        className="selector-result-item"
                                    >
                                        <strong>{company.companyName}</strong>
                                        <span>{company.stockCode}</span>
                                    </li>
                                ))}
                            </ul>
                        )}
                        {company2 && (
                            <div className="selected-company">
                                선택: <strong>{company2.corpName}</strong> ({company2.stockCode})
                            </div>
                        )}
                    </div>
                </div>

                {company1 && company2 && (
                    <>
                        {/* Tabs */}
                        <div className="tabs-container">
                            <div className="tabs-nav">
                                <button
                                    className={`tab-button ${activeTab === "report" ? "active" : ""}`}
                                    onClick={() => setActiveTab("report")}
                                >
                                    분석 레포트
                                </button>
                                <button
                                    className={`tab-button ${activeTab === "graph" ? "active" : ""}`}
                                    onClick={() => setActiveTab("graph")}
                                >
                                    관계 그래프
                                </button>
                                <button
                                    className={`tab-button ${activeTab === "stock" ? "active" : ""}`}
                                    onClick={() => setActiveTab("stock")}
                                >
                                    주가 비교
                                </button>
                            </div>
                        </div>

                        {/* Tab Content */}
                        <div className="tab-content">
                            {activeTab === "report" && (
                                <div className="info-card">
                                    <h2>기업 관계 분석 레포트</h2>
                                    {reportLoading ? (
                                        <div className="info-status">레포트를 생성하는 중...</div>
                                    ) : reportText ? (
                                        <div className="report-content">
                                            <pre>{reportText}</pre>
                                        </div>
                                    ) : (
                                        <div className="info-status">레포트를 불러오는 중...</div>
                                    )}
                                </div>
                            )}

                            {activeTab === "graph" && (
                                <div className="info-card">
                                    <h2>기업 관계 네트워크</h2>
                                    {graphLoading ? (
                                        <div className="info-status">그래프를 생성하는 중...</div>
                                    ) : graphData && graphData.nodes && graphData.nodes.length > 0 ? (
                                        <div style={{ height: "600px", border: "1px solid #e5e7eb", borderRadius: "8px" }}>
                                            <ForceGraph2D
                                                graphData={graphData as any}
                                                nodeLabel={(node: any) => node.label || ""}
                                                nodeColor={(node: any) => 
                                                    node.type === "company" ? "#3B82F6" : "#10B981"
                                                }
                                                linkLabel={(link: any) => link.label || ""}
                                                linkColor={() => "#94a3b8"}
                                                nodeVal={(node: any) => 
                                                    node.type === "company" ? 10 : 5
                                                }
                                                linkWidth={2}
                                            />
                                        </div>
                                    ) : (
                                        <div className="info-status">그래프 데이터가 없습니다.</div>
                                    )}
                                </div>
                            )}

                            {activeTab === "stock" && (
                                <div className="info-card">
                                    <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "24px" }}>
                                        <h2>주가 비교 차트</h2>
                                        <div style={{ display: "flex", gap: "8px" }}>
                                            <button
                                                className={`stock-type-button ${stockType === "종가" ? "active" : ""}`}
                                                onClick={() => {
                                                    setStockType("종가");
                                                    setStockData([]);
                                                }}
                                            >
                                                종가
                                            </button>
                                            <button
                                                className={`stock-type-button ${stockType === "시가총액" ? "active" : ""}`}
                                                onClick={() => {
                                                    setStockType("시가총액");
                                                    setStockData([]);
                                                }}
                                            >
                                                시가총액
                                            </button>
                                            <button
                                                className={`stock-type-button ${stockType === "거래량" ? "active" : ""}`}
                                                onClick={() => {
                                                    setStockType("거래량");
                                                    setStockData([]);
                                                }}
                                            >
                                                거래량
                                            </button>
                                        </div>
                                    </div>
                                    {stockLoading ? (
                                        <div className="info-status">주가 데이터를 불러오는 중...</div>
                                    ) : stockData.length > 0 ? (
                                        <ResponsiveContainer width="100%" height={400}>
                                            <LineChart data={stockData}>
                                                <CartesianGrid strokeDasharray="3 3" />
                                                <XAxis 
                                                    dataKey="date" 
                                                    tickFormatter={(value) => {
                                                        const date = new Date(value);
                                                        return `${date.getMonth() + 1}/${date.getDate()}`;
                                                    }}
                                                />
                                                <YAxis />
                                                <Tooltip 
                                                    labelFormatter={(value) => {
                                                        const date = new Date(value);
                                                        return date.toLocaleDateString('ko-KR');
                                                    }}
                                                />
                                                <Legend />
                                                {stockData.length > 0 && Object.keys(stockData[0])
                                                    .filter(key => key !== "date")
                                                    .map((stockCode, index) => {
                                                        const colors = ["#3B82F6", "#10B981", "#F59E0B", "#EF4444", "#8B5CF6"];
                                                        return (
                                                            <Line
                                                                key={stockCode}
                                                                type="monotone"
                                                                dataKey={stockCode}
                                                                name={stockCode}
                                                                stroke={colors[index % colors.length]}
                                                                strokeWidth={2}
                                                                dot={false}
                                                            />
                                                        );
                                                    })}
                                            </LineChart>
                                        </ResponsiveContainer>
                                    ) : (
                                        <div className="info-status">주가 데이터가 없습니다.</div>
                                    )}
                                </div>
                            )}
                        </div>
                    </>
                )}
            </div>
        </div>
    );
};

export default CompanyComparePage;

