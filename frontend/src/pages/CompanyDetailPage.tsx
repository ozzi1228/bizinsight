import { useEffect, useState, useRef, useMemo } from "react";
import { useParams, useNavigate } from "react-router-dom";
import axios from "axios";
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from "recharts";
// @ts-ignore
import CytoscapeComponent from "react-cytoscapejs";
import cytoscape from "cytoscape";
import "./CompanyDetailPage.css";

interface CompanyDetails {
    id: number;
    corpName: string;
    corpNameEng: string;
    corpCode: string;
    stockName: string;
    stockCode: string;
    ceoName: string;
    corporationClass: string;
    address: string;
    homeUrl: string;
    industryCode: string;
    establishDate: string;
    accountMonth: string;
}

interface NewsItem {
    title: string;
    link: string;
    pubDate: string;
}

interface CompanyData {
    companyInfo: CompanyDetails;
    news: NewsItem[];
}

interface StockPriceResponse {
    date: string;
    stockValues: Record<string, number>;
}

type PeriodType = "1m" | "3m" | "6m" | "1y";

interface CompareCompany {
    id: number;
    companyName: string;
    stockCode: string;
}

const RELATED_FILTER_OPTIONS = [
    { key: "subsidiary", label: "계열", color: "#6366F1" },
    { key: "cooperation", label: "협력", color: "#F59E0B" },
    { key: "competition", label: "경쟁", color: "#EF4444" },
    { key: "other", label: "기타", color: "#0F172A" }
] as const;

type RelationFilterKey = (typeof RELATED_FILTER_OPTIONS)[number]["key"];

const relationTypeLabelMap: Record<RelationFilterKey, string> = {
    subsidiary: "계열",
    cooperation: "협력",
    competition: "경쟁",
    other: "기타"
};

const normalizeRelationType = (value?: string | null): RelationFilterKey => {
    if (!value) return "other";
    const normalized = value.toString().trim().toLowerCase();
    if (["subsidiary", "subsidiaries", "계열", "계열사", "자회사"].some((key) => normalized.includes(key))) {
        return "subsidiary";
    }
    if (["cooperation", "cooperate", "협력", "파트너십", "협업", "공동"].some((key) => normalized.includes(key))) {
        return "cooperation";
    }
    if (["competition", "competitor", "경쟁"].some((key) => normalized.includes(key))) {
        return "competition";
    }
    return "other";
};

const CompanyDetailPage = () => {
    const { companyId } = useParams<{ companyId: string }>();
    const navigate = useNavigate();
    const [companyData, setCompanyData] = useState<CompanyData | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [stockData, setStockData] = useState<any[]>([]);
    const [stockLoading, setStockLoading] = useState(false);
    const [stockType, setStockType] = useState<string>("종가");
    const [stockPeriod, setStockPeriod] = useState<PeriodType>("1m");
    const [relatedGraphElements, setRelatedGraphElements] = useState<any[] | null>(null);
    const [relatedGraphLoading, setRelatedGraphLoading] = useState(false);
    const [relatedRelationFilters, setRelatedRelationFilters] = useState<Record<RelationFilterKey, boolean>>({
        subsidiary: false,
        cooperation: false,
        competition: false,
        other: false
    });
    
    // 비교 기능 관련 상태 (기업 비교 분석용 - 단일 기업만)
    const [compareSearchTerm, setCompareSearchTerm] = useState("");
    const [compareResults, setCompareResults] = useState<CompareCompany[]>([]);
    const [selectedCompareCompany, setSelectedCompareCompany] = useState<CompanyDetails | null>(null);
    const [compareReportText, setCompareReportText] = useState<string>("");
    const [compareReportLoading, setCompareReportLoading] = useState(false);
    const [compareGraphData, setCompareGraphData] = useState<any>(null);
    const [compareGraphLoading, setCompareGraphLoading] = useState(false);
    const compareGraphRef = useRef<cytoscape.Core | null>(null);
    const relatedGraphRef = useRef<cytoscape.Core | null>(null);
    const relatedArrangeLockRef = useRef(false);

    const filteredRelatedGraphElements = useMemo(() => {
        if (!relatedGraphElements) return null;

        const nodes: any[] = [];
        const edges: any[] = [];

        relatedGraphElements.forEach((el) => {
            if (el.data?.source && el.data?.target) {
                edges.push(el);
            } else {
                nodes.push(el);
            }
        });

        const isEnabled = (type: string) => {
            const normalized = normalizeRelationType(type);
            return relatedRelationFilters[normalized];
        };

        const filteredEdges = edges.filter((edge) => {
            const type = normalizeRelationType(edge.data?.relationType);
            return isEnabled(type);
        });

        const connectedNodeIds = new Set<string>();
        filteredEdges.forEach((edge) => {
            connectedNodeIds.add(edge.data.source);
            connectedNodeIds.add(edge.data.target);
        });

        const filteredNodes = nodes.filter((node) => {
            if (node.data?.role === "base") return true;
            return connectedNodeIds.has(node.data?.id);
        });

        return [...filteredNodes, ...filteredEdges];
    }, [relatedGraphElements, relatedRelationFilters]);

    const relatedReasonList = useMemo(() => {
        if (!filteredRelatedGraphElements) return [];
        return filteredRelatedGraphElements
            .filter((el) => !el.data?.source && !el.data?.target && el.data?.role === "related")
            .map((node) => ({
                id: node.data.id,
                label: node.data.label,
                reason: node.data.reason || "",
                relationType: normalizeRelationType(node.data.relationType),
                score: typeof node.data.relationScore === "number" ? node.data.relationScore : null
            }))
            .filter((item) => item.reason);
    }, [filteredRelatedGraphElements]);

    const arrangeCompareGraphLayout = (cyInstance: cytoscape.Core | null) => {
        if (!cyInstance || (typeof cyInstance.destroyed === "function" && cyInstance.destroyed())) {
            return;
        }
        const nodes = cyInstance.nodes ? cyInstance.nodes() : null;
        if (!nodes || nodes.length === 0) return;

        const isNodeUsable = (node: cytoscape.NodeSingular | undefined) => {
            if (!node) return false;
            if (typeof node.removed === "function" && node.removed()) return false;
            return typeof node.position === "function";
        };

        const width = cyInstance.width();
        const height = cyInstance.height();
        if (!width || !height) return;

        const centerX = width / 2;
        const centerY = height / 2;
        const lateralOffset = 140;
        const horizontalSpread = 220;
        const verticalSpacing = 90;

        cyInstance.batch(() => {
            const baseNode = cyInstance.nodes('[role = "base"]').first();
            const compareNode = cyInstance.nodes('[role = "compare"]').first();

            if (isNodeUsable(baseNode)) {
                baseNode.position({ x: centerX - lateralOffset, y: centerY });
            }
            if (isNodeUsable(compareNode)) {
                compareNode.position({ x: centerX + lateralOffset, y: centerY });
            }

            const relationNodes = cyInstance.nodes('[role = "relation"]');
            if (relationNodes.length === 0) return;

            const leftGroup: cytoscape.NodeSingular[] = [];
            const rightGroup: cytoscape.NodeSingular[] = [];
            const topGroup: cytoscape.NodeSingular[] = [];
            const bottomGroup: cytoscape.NodeSingular[] = [];

            relationNodes.forEach((node) => {
                const neighborRoles = new Set<string>();
                node.neighborhood("node").forEach((neighbor) => {
                    const role = neighbor.data("role");
                    if (role) neighborRoles.add(role);
                });

                if (neighborRoles.has("base") && !neighborRoles.has("compare")) {
                    leftGroup.push(node);
                } else if (!neighborRoles.has("base") && neighborRoles.has("compare")) {
                    rightGroup.push(node);
                } else if (neighborRoles.has("base") && neighborRoles.has("compare")) {
                    topGroup.push(node);
                } else {
                    bottomGroup.push(node);
                }
            });

            const placeGroup = (
                group: cytoscape.NodeSingular[],
                anchorX: number,
                anchorY: number,
                direction: "vertical" | "horizontal"
            ) => {
                if (group.length === 0) return;
                const span = verticalSpacing;
                const startOffset = -((group.length - 1) / 2) * span;
                group.forEach((node, index) => {
                    if (!isNodeUsable(node)) return;
                    const offset = startOffset + index * span;
                    const position =
                        direction === "vertical"
                            ? { x: anchorX, y: anchorY + offset }
                            : { x: anchorX + offset, y: anchorY };
                    node.position(position);
                });
            };

            if (baseNode) {
                const basePos = baseNode.position();
                placeGroup(leftGroup, basePos.x - horizontalSpread, basePos.y, "vertical");
            }
            if (compareNode) {
                const comparePos = compareNode.position();
                placeGroup(rightGroup, comparePos.x + horizontalSpread, comparePos.y, "vertical");
            }
            placeGroup(topGroup, centerX, centerY - 180, "horizontal");
            placeGroup(bottomGroup, centerX, centerY + 180, "horizontal");
        });

        cyInstance.center();
        cyInstance.fit(cyInstance.nodes(), 50);
    };

    const arrangeRelatedGraphLayout = (cyInstance: cytoscape.Core | null) => {
        if (!cyInstance || (typeof cyInstance.destroyed === "function" && cyInstance.destroyed())) {
            return;
        }
        const allNodes = cyInstance.nodes ? cyInstance.nodes() : null;
        if (!allNodes || allNodes.length === 0) {
            return;
        }
        const width = cyInstance.width();
        const height = cyInstance.height();
        if (!width || !height) return;

        const centerX = width / 2;
        const centerY = height / 2;
        const verticalSpacing = 90;
        const horizontalSpacing = 120;

        const isNodeUsable = (node: cytoscape.NodeSingular | undefined) => {
            if (!node) return false;
            if (typeof node.removed === "function" && node.removed()) return false;
            return typeof node.position === "function";
        };

        cyInstance.batch(() => {
            const baseNode = cyInstance.nodes('[role = "base"]').first();
            if (isNodeUsable(baseNode)) {
                baseNode.position({ x: centerX, y: centerY });
            }

            const groupMap: Record<string, cytoscape.NodeSingular[]> = {
                subsidiary: [],
                cooperation: [],
                competition: [],
                other: []
            };

            cyInstance.nodes('[role = "related"]').forEach((node) => {
                const relationType = normalizeRelationType(node.data("relationType")) as keyof typeof groupMap;
                if (groupMap[relationType]) {
                    groupMap[relationType].push(node);
                } else {
                    groupMap.other.push(node);
                }
            });

            const placeVerticalColumn = (nodes: cytoscape.NodeSingular[], anchorX: number) => {
                if (nodes.length === 0) return;
                const startOffset = -((nodes.length - 1) / 2) * verticalSpacing;
                nodes.forEach((node, index) => {
                    if (!isNodeUsable(node)) {
                        return;
                    }
                    const offsetY = startOffset + index * verticalSpacing;
                    node.position({ x: anchorX, y: centerY + offsetY });
                });
            };

            const placeHorizontalRow = (nodes: cytoscape.NodeSingular[], anchorY: number) => {
                if (nodes.length === 0) return;
                const span = horizontalSpacing;
                const startOffset = -((nodes.length - 1) / 2) * span;
                nodes.forEach((node, index) => {
                    if (!isNodeUsable(node)) {
                        return;
                    }
                    const offsetX = startOffset + index * span;
                    node.position({ x: centerX + offsetX, y: anchorY });
                });
            };

            placeVerticalColumn(groupMap.subsidiary, centerX - 220);
            placeVerticalColumn(groupMap.competition, centerX + 220);
            placeHorizontalRow(groupMap.cooperation, centerY - 200);
            placeHorizontalRow(groupMap.other, centerY + 200);
        });

        cyInstance.center();
        cyInstance.fit(cyInstance.nodes(), 60);
    };

    const buildCompareGraphElements = (
        nodes: any[],
        edges: any[],
        baseInfo?: CompanyDetails | null,
        compareInfo?: CompanyDetails | null
    ) => {
        const baseId = baseInfo?.id ? String(baseInfo.id) : null;
        const compareId = compareInfo?.id ? String(compareInfo.id) : null;
        const baseName = baseInfo?.corpName || baseInfo?.stockName || "";
        const compareName = compareInfo?.corpName || compareInfo?.stockName || "";
        let baseAssignedFallback = false;
        let compareAssignedFallback = false;

        const nodeElements = nodes.map((node: any) => {
            const nodeId = node.id !== undefined ? String(node.id) : node.label || node.name || "";
            const nodeLabel = node.label || node.name || nodeId;
            const nodeType = (node.type || "").toString().toLowerCase();
            const isCompanyNode = nodeType.includes("company");

            let role: "base" | "compare" | "relation" = "relation";
            if (isCompanyNode) {
                if (baseId && nodeId === baseId) {
                    role = "base";
                } else if (compareId && nodeId === compareId) {
                    role = "compare";
                } else if (baseName && nodeLabel === baseName) {
                    role = "base";
                } else if (compareName && nodeLabel === compareName) {
                    role = "compare";
                } else if (!baseAssignedFallback) {
                    role = "base";
                    baseAssignedFallback = true;
                } else if (!compareAssignedFallback) {
                    role = "compare";
                    compareAssignedFallback = true;
                }
            }

            return {
                data: {
                    id: nodeId,
                    label: nodeLabel,
                    displayLabel: nodeLabel,
                    type: node.type || "company",
                    role
                }
            };
        });

        const edgeElements = edges.map((edge: any, index: number) => ({
            data: {
                id: edge.id || `${edge.source}-${edge.target}-${index}`,
                source: edge.source,
                target: edge.target,
                label: edge.label || "",
                type: edge.type || ""
            }
        }));

        const connectedIds = new Set<string>();
        edgeElements.forEach((edge) => {
            connectedIds.add(edge.data.source);
            connectedIds.add(edge.data.target);
        });

        const filteredNodes = nodeElements.filter((node) => {
            if (node.data?.role === "base") return true;
            return connectedIds.has(node.data?.id);
        });

        return [...filteredNodes, ...edgeElements];
    };

    const buildRelatedGraphElements = (parsedData: any, baseLabel?: string | null) => {
        const relationTypeMap = new Map<string, RelationFilterKey>();
        const relationReasonMap = new Map<string, string>();
        const relationScoreMap = new Map<string, number>();

        const relationGroups = parsedData?.relations?.relations;
        if (relationGroups && typeof relationGroups === "object") {
            Object.entries(relationGroups).forEach(([type, list]) => {
                if (Array.isArray(list)) {
                    list.forEach((item: any) => {
                        if (item?.company) {
                            relationTypeMap.set(item.company, normalizeRelationType(type));
                            if (item.reason) {
                                relationReasonMap.set(item.company, item.reason);
                            }
                            if (typeof item.score === "number") {
                                relationScoreMap.set(item.company, item.score);
                            }
                        }
                    });
                }
            });
        }

        const graphBlock = parsedData?.graph ?? parsedData;

        // 1) 그래프 블록이 제대로 있으면 그대로 사용
        if (graphBlock?.nodes && graphBlock?.edges) {
            const nodeIdToRelation = new Map<string, RelationFilterKey>();

            const nodeElements = graphBlock.nodes.map((node: any, index: number) => {
                const nodeId = node.id !== undefined ? String(node.id) : `node-${index}`;
                const label = node.label || node.name || nodeId;
                let role: "base" | "related" = "related";
                if (
                    nodeId === "BASE" ||
                    (baseLabel && label === baseLabel) ||
                    (node.type === "company" && index === 0)
                ) {
                    role = "base";
                }
                const relationType = relationTypeMap.get(label) || normalizeRelationType(node.type);
                nodeIdToRelation.set(nodeId, relationType);
                const score = relationScoreMap.get(label) ?? null;
                return {
                    data: {
                        id: nodeId,
                        label,
                        relationType,
                        role,
                        reason: relationReasonMap.get(label) || "",
                        relationScore: score
                    }
                };
            });

            const edgeElements = graphBlock.edges.map((edge: any, idx: number) => {
                const relationType =
                    nodeIdToRelation.get(edge.target) ||
                    normalizeRelationType(edge.type || relationTypeMap.get(edge.target));
                const score =
                    typeof edge.score === "number"
                        ? edge.score
                        : relationScoreMap.get(edge.target) ?? null;
                const scoreText = score !== null ? `${(score * 100).toFixed(0)}%` : "";
                const edgeLabel = scoreText || edge.label || relationTypeLabelMap[relationType] || "";
                return {
                    data: {
                        id: edge.id || `${edge.source}-${edge.target}-${idx}`,
                        source: edge.source,
                        target: edge.target,
                        label: edgeLabel,
                        relationType,
                        relationScore: score
                    }
                };
            });

            return [...nodeElements, ...edgeElements];
        }

        // 2) graph 노드/엣지가 없지만 relations 정보가 있으면 거기서 그래프를 생성
        if (relationTypeMap.size > 0) {
            const baseNodeLabel =
                parsedData?.relations?.base_company ||
                baseLabel ||
                "기준 기업";

            const nodeElements: any[] = [
                {
                    data: {
                        id: "BASE",
                        label: baseNodeLabel,
                        relationType: "other" as RelationFilterKey,
                        role: "base" as const,
                        reason: "",
                        relationScore: null as number | null
                    }
                }
            ];

            const edgeElements: any[] = [];
            let index = 1;

            relationTypeMap.forEach((relationType, companyName) => {
                const nodeId = `C${index++}`;
                const score = relationScoreMap.get(companyName) ?? null;
                const reason = relationReasonMap.get(companyName) || "";

                nodeElements.push({
                    data: {
                        id: nodeId,
                        label: companyName,
                        relationType,
                        role: "related",
                        reason,
                        relationScore: score
                    }
                });

                const scoreText = score !== null ? `${(score * 100).toFixed(0)}%` : "";
                const label = scoreText || relationTypeLabelMap[relationType] || "";

                edgeElements.push({
                    data: {
                        id: `BASE-${nodeId}`,
                        source: "BASE",
                        target: nodeId,
                        label,
                        relationType,
                        relationScore: score
                    }
                });
            });

            return [...nodeElements, ...edgeElements];
        }

        return null;
    };

    // 주가 차트 비교 기업 관련 상태 (여러 기업 비교 가능)
    const [stockCompareSearchTerm, setStockCompareSearchTerm] = useState("");
    const [stockCompareResults, setStockCompareResults] = useState<CompareCompany[]>([]);
    const [selectedStockCompareCompanies, setSelectedStockCompareCompanies] = useState<CompanyDetails[]>([]);

    useEffect(() => {
        // 로컬 개발 환경에서는 프록시 사용, 배포 환경에서는 환경 변수 사용
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        if (!companyId) {
            setError("유효하지 않은 기업 ID 입니다.");
            setLoading(false);
            return;
        }

        const apiUrl = `${apiBaseUrl}/api/company/search/${companyId}`;

        axios
            .get<CompanyData>(apiUrl)
            .then((response) => {
                setCompanyData(response.data);
            })
            .catch((err) => {
                setError("기업 정보를 불러오는 데 실패했습니다.");
                console.error(err);
            })
            .finally(() => {
                setLoading(false);
            });
    }, [companyId]);

    const company = companyData?.companyInfo;

    const safeHomeUrl =
        company?.homeUrl && company.homeUrl.startsWith("http")
            ? company.homeUrl
            : company?.homeUrl
            ? `http://${company.homeUrl}`
            : "";

    // 기간에 따른 시작일 계산
    const getStartDate = (period: PeriodType): Date => {
        const endDate = new Date();
        const startDate = new Date();
        
        switch (period) {
            case "1m":
                startDate.setMonth(endDate.getMonth() - 1);
                break;
            case "3m":
                startDate.setMonth(endDate.getMonth() - 3);
                break;
            case "6m":
                startDate.setMonth(endDate.getMonth() - 6);
                break;
            case "1y":
                startDate.setFullYear(endDate.getFullYear() - 1);
                break;
        }
        return startDate;
    };

    // 주식 가격 데이터 가져오기 (비교 기업 포함)
    const fetchStockData = async () => {
        if (!company?.stockCode) return;

        setStockLoading(true);
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';
        
        try {
            const endDate = new Date();
            const startDate = getStartDate(stockPeriod);
            
            // 비교 기업들의 stockCode도 포함
            const stockCodes = [
                company.stockCode,
                ...selectedStockCompareCompanies.map(c => c.stockCode).filter(Boolean)
            ];

            const response = await axios.post<StockPriceResponse[]>(
                `${apiBaseUrl}/api/stocks/history`,
                {
                    stockCodesToCompare: stockCodes,
                    startDate: startDate.toISOString().split('T')[0],
                    endDate: endDate.toISOString().split('T')[0],
                    type: stockType,
                }
            );

            // 날짜 순으로 정렬 (오름차순) 및 데이터 변환, 0인 값 제외
            const sortedData = response.data
                .sort((a, b) => new Date(a.date).getTime() - new Date(b.date).getTime())
                .map((item) => {
                    const chartData: any = { date: item.date };
                    Object.keys(item.stockValues).forEach((stockCode) => {
                        const value = item.stockValues[stockCode];
                        // 0이 아닌 값만 포함
                        if (value !== 0 && value !== null && value !== undefined) {
                            chartData[stockCode] = value;
                        }
                    });
                    return chartData;
                })
                // 모든 값이 0이거나 없는 날짜는 제외
                .filter((item) => {
                    const keys = Object.keys(item).filter(key => key !== "date");
                    return keys.length > 0 && keys.some(key => item[key] !== 0);
                });
            setStockData(sortedData);
        } catch (err) {
            console.error("주식 데이터 로딩 실패:", err);
        } finally {
            setStockLoading(false);
        }
    };

    // 주 단위로 표시할 날짜들 추출 (월요일만) - 3개월, 6개월용
    const getWeeklyTicks = (data: any[]): string[] => {
        const mondayDates: string[] = [];
        data.forEach((item) => {
            const date = new Date(item.date);
            if (date.getDay() === 1) { // 월요일
                mondayDates.push(item.date);
            }
        });
        return mondayDates;
    };

    // 월 단위로 표시할 날짜들 추출 (매월 첫 번째 데이터 포인트)
    const getMonthlyTicks = (data: any[]): string[] => {
        if (data.length === 0) return [];
        
        const monthMap = new Map<number, string>(); // year*12 + month -> date string
        
        // 각 월의 첫 번째 데이터 포인트 찾기
        data.forEach((item) => {
            const date = new Date(item.date);
            const month = date.getMonth();
            const year = date.getFullYear();
            const monthKey = year * 12 + month; // 년도와 월을 조합한 키
            
            if (!monthMap.has(monthKey)) {
                monthMap.set(monthKey, item.date);
            } else {
                // 이미 있는 경우, 더 이른 날짜로 업데이트
                const existingDate = new Date(monthMap.get(monthKey)!);
                if (date < existingDate) {
                    monthMap.set(monthKey, item.date);
                }
            }
        });
        
        // 월 순서대로 정렬
        const sortedMonths = Array.from(monthMap.entries())
            .sort((a, b) => a[0] - b[0])
            .map(entry => entry[1]);
        
        return sortedMonths;
    };

    // 날짜 포맷팅 함수 (yy.mm.dd 형식)
    const formatDate = (dateStr: string): string => {
        const date = new Date(dateStr);
        const year = date.getFullYear() % 100; // 마지막 2자리만
        const month = String(date.getMonth() + 1).padStart(2, '0');
        const day = String(date.getDate()).padStart(2, '0');
        
        return `${year}.${month}.${day}`;
    };

    // 한국어 단위 포맷팅 함수
    const formatKoreanUnit = (value: number): string => {
        if (value === 0) return "0";
        
        const absValue = Math.abs(value);
        const sign = value < 0 ? "-" : "";
        
        // 조 단위 (1조 = 1,000,000,000,000)
        if (absValue >= 1000000000000) {
            const cho = absValue / 1000000000000;
            if (cho >= 100) {
                // 100조 이상이면 조 단위만 표시 (소수점 2자리)
                return `${sign}${cho.toFixed(2)}조`;
            } else {
                // 100조 미만이면 조와 억으로 표시
                const choInt = Math.floor(cho);
                const eok = Math.floor((absValue % 1000000000000) / 100000000);
                if (eok > 0) {
                    return `${sign}${choInt}조 ${eok.toLocaleString()}억`;
                } else {
                    return `${sign}${cho.toFixed(2)}조`;
                }
            }
        }
        
        // 억 단위 (1억 = 100,000,000)
        if (absValue >= 100000000) {
            const eok = absValue / 100000000;
            if (eok >= 100) {
                // 100억 이상이면 억 단위만 표시 (소수점 2자리)
                return `${sign}${eok.toFixed(2)}억`;
            } else {
                // 100억 미만이면 억과 천만으로 표시
                const eokInt = Math.floor(eok);
                const cheonman = Math.floor((absValue % 100000000) / 10000000);
                if (cheonman > 0) {
                    return `${sign}${eokInt}억 ${cheonman.toLocaleString()}천만`;
                } else {
                    return `${sign}${eok.toFixed(2)}억`;
                }
            }
        }
        
        // 천만 단위 (1천만 = 10,000,000)
        if (absValue >= 10000000) {
            const cheonman = absValue / 10000000;
            return `${sign}${cheonman.toFixed(2)}천만`;
        }
        
        // 만 단위 (1만 = 10,000)
        if (absValue >= 10000) {
            const man = absValue / 10000;
            return `${sign}${man.toFixed(2)}만`;
        }
        
        // 만 단위 미만은 그대로 표시 (천 단위 콤마)
        return `${sign}${absValue.toLocaleString()}`;
    };

    const sanitizeHtmlContent = (value?: string | null) => {
        if (!value) return "";
        let trimmed = value.trim();
        if (trimmed.startsWith("```")) {
            const firstNewline = trimmed.indexOf("\n");
            trimmed = firstNewline >= 0 ? trimmed.substring(firstNewline + 1) : trimmed.substring(3);
        }
        if (trimmed.endsWith("```")) {
            trimmed = trimmed.substring(0, trimmed.length - 3);
        }
        trimmed = trimmed.trim();

        const fallbackSanitize = (input: string) =>
            input
                .replace(/<script[\s\S]*?>[\s\S]*?<\/script>/gi, "")
                .replace(/<style[\s\S]*?>[\s\S]*?<\/style>/gi, "")
                .replace(/<iframe[\s\S]*?>[\s\S]*?<\/iframe>/gi, "")
                .replace(/ on\w+="[^"]*"/gi, "")
                .replace(/ style="[^"]*"/gi, "");

        if (typeof window === "undefined" || typeof DOMParser === "undefined") {
            return fallbackSanitize(trimmed);
        }

        const parser = new DOMParser();
        const doc = parser.parseFromString(trimmed, "text/html");
        doc.querySelectorAll("script, style, iframe, object, embed").forEach((node) => node.remove());
        doc.querySelectorAll<HTMLElement>("*").forEach((element) => {
            [...element.attributes].forEach((attr) => {
                const name = attr.name.toLowerCase();
                if (name.startsWith("on") || name === "style") {
                    element.removeAttribute(attr.name);
                }
            });
        });
        return doc.body.innerHTML;
    };

    const createHtmlMarkup = (value: string) => ({
        __html: sanitizeHtmlContent(value)
    });

    // 관련 기업 그래프 가져오기
    const fetchRelatedGraph = async () => {
        if (!companyId) return;

        setRelatedGraphLoading(true);
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const response = await axios.get(
                `${apiBaseUrl}/api/company/${companyId}/related-graph`
            );
            const rawData =
                typeof response.data === "string"
                    ? response.data
                    : JSON.stringify(response.data);

            let parsedData;
            try {
                parsedData = JSON.parse(rawData);
            } catch {
                if (typeof rawData === "string" && rawData.includes("error")) {
                    console.error("그래프 데이터 에러:", rawData);
                    parsedData = null;
                } else {
                    const jsonMatch = rawData.match(/\{[\s\S]*\}/);
                    parsedData = jsonMatch ? JSON.parse(jsonMatch[0]) : null;
                }
            }

            if (!parsedData) {
                setRelatedGraphElements(null);
                return;
            }

            const elements = buildRelatedGraphElements(parsedData, company?.corpName);
            setRelatedGraphElements(elements);
        } catch (err) {
            console.error("그래프 데이터 로딩 실패:", err);
            setRelatedGraphElements(null);
        } finally {
            setRelatedGraphLoading(false);
        }
    };

    // 비교 기업 검색
    const searchCompareCompany = async (keyword: string) => {
        if (keyword.trim() === "") {
            setCompareResults([]);
            return;
        }

        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const response = await axios.get<CompareCompany[]>(
                `${apiBaseUrl}/api/company/search?keyword=${encodeURIComponent(keyword)}`
            );
            const results = Array.isArray(response.data) ? response.data : [];
            // 이미 선택된 기업과 현재 기준 기업은 제외
            const filteredResults = results.filter(comp => 
                comp.id !== company?.id && comp.id !== selectedCompareCompany?.id
            );
            setCompareResults(filteredResults);
        } catch (err) {
            console.error("검색 실패:", err);
            setCompareResults([]);
        }
    };

    useEffect(() => {
        const timer = setTimeout(() => {
            if (compareSearchTerm.trim() !== "") {
                searchCompareCompany(compareSearchTerm);
            } else {
                setCompareResults([]);
            }
        }, 300);
        return () => clearTimeout(timer);
    }, [compareSearchTerm, selectedCompareCompany, company]);

    // 비교 기업 상세 정보 가져오기
    const fetchCompareCompanyDetails = async (companyId: number): Promise<CompanyDetails | null> => {
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';
        const requestUrl = `${apiBaseUrl}/api/company/search/${companyId}`;

        try {
            console.log("기업 상세 정보 요청:", requestUrl);
            const response = await axios.get<{ companyInfo: CompanyDetails }>(requestUrl);
            console.log("기업 상세 정보 응답:", response.data);
            
            if (response.data && response.data.companyInfo) {
                return response.data.companyInfo;
            } else {
                console.error("응답 데이터 구조 오류:", response.data);
                return null;
            }
        } catch (err: any) {
            console.error("회사 정보 로딩 실패:", err);
            console.error("에러 상세:", {
                message: err.message,
                response: err.response?.data,
                status: err.response?.status,
                url: err.config?.url || requestUrl
            });
            return null;
        }
    };

    const handleCompareCompanySelect = async (comp: CompareCompany) => {
        console.log("handleCompareCompanySelect 호출됨:", comp);
        try {
            const details = await fetchCompareCompanyDetails(comp.id);
            console.log("기업 상세 정보 가져옴:", details);
            if (details && details.id !== selectedCompareCompany?.id) {
                setSelectedCompareCompany(details);
                setCompareSearchTerm("");
                setCompareResults([]);
                console.log("선택된 비교 기업 상태 업데이트 완료:", details.corpName);
            } else {
                console.log("기업 상세 정보를 가져올 수 없음");
            }
        } catch (error) {
            console.error("기업 선택 처리 중 오류:", error);
        }
    };

    const handleRemoveCompareCompany = () => {
        setSelectedCompareCompany(null);
        setCompareReportText("");
        setCompareGraphData(null);
    };

    const toggleRelatedRelationFilter = (key: RelationFilterKey) => {
        setRelatedRelationFilters((prev) => ({
            ...prev,
            [key]: !prev[key]
        }));
    };

    // 주가 차트 비교 기업 검색
    const searchStockCompareCompany = async (keyword: string) => {
        if (keyword.trim() === "") {
            setStockCompareResults([]);
            return;
        }

        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const response = await axios.get<CompareCompany[]>(
                `${apiBaseUrl}/api/company/search?keyword=${encodeURIComponent(keyword)}`
            );
            const results = Array.isArray(response.data) ? response.data : [];
            // 이미 선택된 기업과 현재 기준 기업은 제외
            const selectedIds = selectedStockCompareCompanies.map(c => c.id);
            const filteredResults = results.filter(comp => 
                comp.id !== company?.id && !selectedIds.includes(comp.id)
            );
            setStockCompareResults(filteredResults);
        } catch (err) {
            console.error("검색 실패:", err);
            setStockCompareResults([]);
        }
    };

    useEffect(() => {
        const timer = setTimeout(() => {
            if (stockCompareSearchTerm.trim() !== "") {
                searchStockCompareCompany(stockCompareSearchTerm);
            } else {
                setStockCompareResults([]);
            }
        }, 300);
        return () => clearTimeout(timer);
    }, [stockCompareSearchTerm, selectedStockCompareCompanies, company]);

    const handleStockCompareCompanySelect = async (comp: CompareCompany) => {
        const details = await fetchCompareCompanyDetails(comp.id);
        if (details && !selectedStockCompareCompanies.find(c => c.id === details.id)) {
            setSelectedStockCompareCompanies([...selectedStockCompareCompanies, details]);
            setStockCompareSearchTerm("");
            setStockCompareResults([]);
        }
    };

    const handleRemoveStockCompareCompany = (companyId: number) => {
        setSelectedStockCompareCompanies(selectedStockCompareCompanies.filter(c => c.id !== companyId));
    };

    // 비교 관계 분석 레포트 가져오기
    const fetchCompareReport = async () => {
        if (!company?.id || !selectedCompareCompany?.id) return;

        setCompareReportLoading(true);
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const response = await axios.post<string>(
                `${apiBaseUrl}/api/company/${company.id}/analysis-report?compare=${selectedCompareCompany.id}`
            );
            setCompareReportText(response.data);
        } catch (err) {
            console.error("레포트 로딩 실패:", err);
            setCompareReportText("레포트를 불러오는 데 실패했습니다.");
        } finally {
            setCompareReportLoading(false);
        }
    };

    // 비교 관계 분석 그래프 가져오기
    const fetchCompareGraph = async () => {
        if (!company?.id || !selectedCompareCompany?.id) return;

        setCompareGraphLoading(true);
        const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || '';

        try {
            const response = await axios.post(
                `${apiBaseUrl}/api/company/${company.id}/analysis-graph?compare=${selectedCompareCompany.id}`
            );

            const rawData =
                typeof response.data === "string"
                    ? response.data
                    : JSON.stringify(response.data);

            let parsedData;
            try {
                parsedData = JSON.parse(rawData);
            } catch {
                const jsonMatch = typeof rawData === "string" ? rawData.match(/\{[\s\S]*\}/) : null;
                if (jsonMatch) {
                    parsedData = JSON.parse(jsonMatch[0]);
                } else {
                    console.error("JSON 파싱 실패");
                    return;
                }
            }

            if (parsedData.nodes && parsedData.edges) {
                const cytoscapeElements = buildCompareGraphElements(
                    parsedData.nodes,
                    parsedData.edges,
                    company,
                    selectedCompareCompany
                );
                setCompareGraphData(cytoscapeElements);
            }
        } catch (err) {
            console.error("그래프 데이터 로딩 실패:", err);
        } finally {
            setCompareGraphLoading(false);
        }
    };

    // 비교 기업 선택 시 데이터 로드
    useEffect(() => {
        if (selectedCompareCompany) {
            fetchCompareReport();
            fetchCompareGraph();
        } else {
            setCompareReportText("");
            setCompareGraphData(null);
        }
    }, [selectedCompareCompany]);

    // 데이터 로드
    useEffect(() => {
        if (company?.stockCode) {
            fetchStockData();
        }
    }, [company?.stockCode, stockType, stockPeriod, selectedStockCompareCompanies]);

    useEffect(() => {
        if (companyId && company?.corpName) {
            fetchRelatedGraph();
        }
    }, [companyId, company?.corpName]);

    useEffect(() => {
        if (relatedGraphRef.current && filteredRelatedGraphElements) {
            setTimeout(() => arrangeRelatedGraphLayout(relatedGraphRef.current), 120);
        }
    }, [filteredRelatedGraphElements]);

    useEffect(() => {
        return () => {
            if (compareGraphRef.current) {
                try {
                    compareGraphRef.current.destroy();
                } catch (error) {
                    console.warn("compareGraph destroy failed:", error);
                }
                compareGraphRef.current = null;
            }
            if (relatedGraphRef.current) {
                try {
                    relatedGraphRef.current.destroy();
                } catch (error) {
                    console.warn("relatedGraph destroy failed:", error);
                }
                relatedGraphRef.current = null;
            }
        };
    }, []);

    if (loading) {
        return (
            <div className="detail-root">
                <div className="detail-content-wrapper">
                    <div className="info-status">로딩 중...</div>
                </div>
            </div>
        );
    }

    if (error || !company) {
        return (
            <div className="detail-root">
                <div className="detail-content-wrapper">
                    <div className="info-error">{error || "기업 정보를 찾을 수 없습니다."}</div>
                    <button onClick={() => navigate("/")} className="back-button">
                        메인으로 돌아가기
                    </button>
                </div>
            </div>
        );
    }

    return (
        <div className="detail-root">
            <div className="detail-content-wrapper">
                <button
                    type="button"
                    className="back-button"
                    onClick={() => navigate("/")}
                >
                    <span className="back-arrow">←</span>
                    <span>메인으로 돌아가기</span>
                </button>

                {/* Company Header Card */}
                <div className="company-header-card">
                    <div className="company-header-content">
                        <div className="company-header-left">
                            <p className="company-header-eyebrow">기업 상세</p>
                            <h1>{company.corpName}</h1>
                            <div className="company-header-meta">
                                <span>{company.corpNameEng}</span>
                                <span>•</span>
                                <span className="company-header-stock-code">{company.stockCode}</span>
                            </div>
                        </div>
                        <div className="company-header-right">
                            <div className="company-header-right-label">산업 코드</div>
                            <div className="company-header-right-value">{company.industryCode || "-"}</div>
                        </div>
                    </div>
                </div>

                {/* Key Metrics */}
                <div className="metrics-grid">
                    <div className="metric-card">
                        <div className="metric-label">대표자</div>
                        <div className="metric-value">{company.ceoName || "-"}</div>
                    </div>
                    <div className="metric-card">
                        <div className="metric-label">설립일</div>
                        <div className="metric-value">{company.establishDate || "-"}</div>
                    </div>
                    <div className="metric-card">
                        <div className="metric-label">법인 구분</div>
                        <div className="metric-value">{company.corporationClass || "-"}</div>
                    </div>
                    <div className="metric-card">
                        <div className="metric-label">결산월</div>
                        <div className="metric-value">{company.accountMonth || "-"}</div>
                    </div>
                </div>

                {/* Company Info */}
                <div className="info-card">
                    <h2>기업 소개</h2>
                    <div className="info-grid">
                        <div className="info-row">
                            <span className="info-label">기업 코드</span>
                            <span className="info-value">{company.corpCode || "-"}</span>
                        </div>
                        <div className="info-row">
                            <span className="info-label">주소</span>
                            <span className="info-value">{company.address || "-"}</span>
                        </div>
                        {safeHomeUrl && (
                            <div className="info-row">
                                <span className="info-label">홈페이지</span>
                                <span className="info-value">
                                    <a
                                        href={safeHomeUrl}
                                        className="info-link"
                                        target="_blank"
                                        rel="noopener noreferrer"
                                    >
                                        {company.homeUrl}
                                    </a>
                                </span>
                            </div>
                        )}
                    </div>
                </div>

                {/* Stock Chart */}
                <div className="info-card">
                    <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "24px", flexWrap: "wrap", gap: "16px" }}>
                        <h2>주가 차트</h2>
                        <div style={{ display: "flex", gap: "8px", flexWrap: "wrap" }}>
                            <div style={{ display: "flex", gap: "4px" }}>
                                <button
                                    className={`stock-period-button ${stockPeriod === "1m" ? "active" : ""}`}
                                    onClick={() => setStockPeriod("1m")}
                                >
                                    1개월
                                </button>
                                <button
                                    className={`stock-period-button ${stockPeriod === "3m" ? "active" : ""}`}
                                    onClick={() => setStockPeriod("3m")}
                                >
                                    3개월
                                </button>
                                <button
                                    className={`stock-period-button ${stockPeriod === "6m" ? "active" : ""}`}
                                    onClick={() => setStockPeriod("6m")}
                                >
                                    6개월
                                </button>
                                <button
                                    className={`stock-period-button ${stockPeriod === "1y" ? "active" : ""}`}
                                    onClick={() => setStockPeriod("1y")}
                                >
                                    1년
                                </button>
                            </div>
                            <div style={{ display: "flex", gap: "4px" }}>
                                <button
                                    className={`stock-type-button ${stockType === "종가" ? "active" : ""}`}
                                    onClick={() => setStockType("종가")}
                                >
                                    종가
                                </button>
                                <button
                                    className={`stock-type-button ${stockType === "시가총액" ? "active" : ""}`}
                                    onClick={() => setStockType("시가총액")}
                                >
                                    시가총액
                                </button>
                                <button
                                    className={`stock-type-button ${stockType === "거래량" ? "active" : ""}`}
                                    onClick={() => setStockType("거래량")}
                                >
                                    거래량
                                </button>
                            </div>
                        </div>
                    </div>
                    
                    {/* 비교 기업 추가 섹션 */}
                    <div style={{ marginBottom: "24px" }}>
                        <div style={{ marginBottom: "12px", fontSize: "14px", color: "#6b7280" }}>
                            비교할 기업 추가
                        </div>
                        <div className="compare-search-container">
                            <div style={{ position: "relative" }}>
                                <input
                                    type="text"
                                    placeholder="비교할 기업명을 입력하세요"
                                    value={stockCompareSearchTerm}
                                    onChange={(e) => setStockCompareSearchTerm(e.target.value)}
                                    className="compare-search-input"
                                    onFocus={() => {
                                        if (stockCompareSearchTerm.trim() !== "" && stockCompareResults.length === 0) {
                                            searchStockCompareCompany(stockCompareSearchTerm);
                                        }
                                    }}
                                />
                                {stockCompareSearchTerm.trim() !== "" && (
                                    <button
                                        onClick={() => {
                                            setStockCompareSearchTerm("");
                                            setStockCompareResults([]);
                                        }}
                                        style={{
                                            position: "absolute",
                                            right: "8px",
                                            top: "50%",
                                            transform: "translateY(-50%)",
                                            background: "none",
                                            border: "none",
                                            cursor: "pointer",
                                            fontSize: "18px",
                                            color: "#9ca3af",
                                            padding: "4px",
                                        }}
                                    >
                                        ×
                                    </button>
                                )}
                                {stockCompareResults.length > 0 && (
                                    <ul className="compare-results-list">
                                        {stockCompareResults.map((comp) => (
                                            <li
                                                key={comp.id}
                                                onClick={(e) => {
                                                    e.preventDefault();
                                                    e.stopPropagation();
                                                    handleStockCompareCompanySelect(comp);
                                                }}
                                                className="compare-result-item"
                                                style={{ cursor: "pointer" }}
                                            >
                                                <strong>{comp.companyName}</strong>
                                                <span>{comp.stockCode}</span>
                                            </li>
                                        ))}
                                    </ul>
                                )}
                            </div>
                        </div>
                        {selectedStockCompareCompanies.length > 0 && (
                            <div style={{ marginTop: "12px", display: "flex", flexWrap: "wrap", gap: "8px" }}>
                                {selectedStockCompareCompanies.map((comp) => (
                                    <div
                                        key={comp.id}
                                        style={{
                                            display: "inline-flex",
                                            alignItems: "center",
                                            gap: "8px",
                                            padding: "6px 12px",
                                            backgroundColor: "#EFF6FF",
                                            border: "1px solid #3B82F6",
                                            borderRadius: "20px",
                                            fontSize: "14px",
                                        }}
                                    >
                                        <span style={{ fontWeight: 500, color: "#1E40AF" }}>
                                            {comp.stockName || comp.corpName}
                                        </span>
                                        <button
                                            onClick={() => handleRemoveStockCompareCompany(comp.id)}
                                            style={{
                                                background: "none",
                                                border: "none",
                                                cursor: "pointer",
                                                fontSize: "18px",
                                                color: "#3B82F6",
                                                padding: 0,
                                                lineHeight: 1,
                                            }}
                                        >
                                            ×
                                        </button>
                                    </div>
                                ))}
                            </div>
                        )}
                    </div>
                    {stockLoading ? (
                        <div className="info-status">주가 데이터를 불러오는 중...</div>
                    ) : stockData.length > 0 ? (
                        <ResponsiveContainer width="100%" height={400}>
                            <LineChart 
                                data={stockData}
                                margin={{ top: 5, right: 30, left: 20, bottom: 60 }}
                            >
                                <CartesianGrid strokeDasharray="3 3" />
                                <XAxis 
                                    dataKey="date" 
                                    tickFormatter={(value) => formatDate(value)}
                                    ticks={
                                        stockPeriod === "1m"
                                            ? undefined  // 모든 날짜 표시
                                            : stockPeriod === "3m" || stockPeriod === "6m"
                                            ? getWeeklyTicks(stockData)
                                            : getMonthlyTicks(stockData)
                                    }
                                    angle={-45}
                                    textAnchor="end"
                                    height={80}
                                />
                                <YAxis 
                                    tickFormatter={(value) => formatKoreanUnit(value)}
                                />
                                <Tooltip 
                                    labelFormatter={(value) => {
                                        const date = new Date(value);
                                        return date.toLocaleDateString('ko-KR');
                                    }}
                                    formatter={(value: any) => formatKoreanUnit(value)}
                                />
                                <Legend />
                                {stockData.length > 0 && Object.keys(stockData[0])
                                    .filter(key => key !== "date")
                                    .map((stockCode, index) => {
                                        const colors = ["#3B82F6", "#10B981", "#F59E0B", "#EF4444", "#8B5CF6"];
                                        // 종목코드를 종목이름으로 변환
                                        let stockName = stockCode;
                                        if (stockCode === company?.stockCode) {
                                            stockName = company?.stockName || company?.corpName || stockCode;
                                        } else {
                                            // 비교 기업 중에서 찾기
                                            const selectedComp = selectedStockCompareCompanies.find(c => c.stockCode === stockCode);
                                            if (selectedComp) {
                                                stockName = selectedComp.stockName || selectedComp.corpName || stockCode;
                                            }
                                        }
                                        return (
                                            <Line
                                                key={stockCode}
                                                type="monotone"
                                                dataKey={stockCode}
                                                name={stockName}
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

                {/* Related Companies Graph */}
                <div className="info-card">
                    <h2>관련 기업 네트워크</h2>
                    <div className="relation-filter-group">
                        {RELATED_FILTER_OPTIONS.map((option) => {
                            const active = relatedRelationFilters[option.key];
                            return (
                                <button
                                    key={option.key}
                                    type="button"
                                    className={`relation-filter-button ${active ? "active" : ""}`}
                                    onClick={() => toggleRelatedRelationFilter(option.key)}
                                    style={{
                                        borderColor: option.color,
                                        color: active ? "#ffffff" : option.color,
                                        backgroundColor: active ? option.color : "#ffffff"
                                    }}
                                >
                                    {option.label}
                                </button>
                            );
                        })}
                    </div>
                    {relatedGraphLoading ? (
                        <div className="info-status">관련 기업 데이터를 불러오는 중...</div>
                    ) : filteredRelatedGraphElements && filteredRelatedGraphElements.length > 0 ? (
                        <div className="related-graph-container">
                            <CytoscapeComponent
                                elements={filteredRelatedGraphElements}
                                style={{ width: "100%", height: "100%" }}
                                cy={(cy: cytoscape.Core) => {
                                    relatedGraphRef.current = cy;
                                    cy.off("resize");

                                    const safeArrange = (skipResize?: boolean) => {
                                        if (!cy || (typeof cy.destroyed === "function" && cy.destroyed())) {
                                            return;
                                        }
                                        const nodes = cy.nodes ? cy.nodes() : null;
                                        if (!nodes || nodes.length === 0) {
                                            return;
                                        }
                                        const container = typeof cy.container === "function" ? cy.container() : null;
                                        if (!container) {
                                            return;
                                        }
                                        const rect = container.getBoundingClientRect();
                                        if (!rect.width || !rect.height) {
                                            return;
                                        }
                                        if (relatedArrangeLockRef.current) {
                                            return;
                                        }
                                        relatedArrangeLockRef.current = true;
                                        try {
                                            if (!skipResize) {
                                                cy.resize();
                                            }
                                            arrangeRelatedGraphLayout(cy);
                                        } finally {
                                            relatedArrangeLockRef.current = false;
                                        }
                                    };

                                    const handleResize = () => safeArrange(true);

                                    cy.on("resize", handleResize);

                                    window.setTimeout(() => safeArrange(), 120);
                                }}
                                stylesheet={[
                                    {
                                        selector: "node",
                                        style: {
                                            "background-color": (ele: any) => {
                                                if (ele.data("role") === "base") return "#1D4ED8";
                                                const type = ele.data("relationType");
                                                if (type === "subsidiary") return "#C7D2FE";
                                                if (type === "cooperation") return "#FEF3C7";
                                                if (type === "competition") return "#FEE2E2";
                                                return "#E2E8F0";
                                            },
                                            "border-color": (ele: any) => {
                                                if (ele.data("role") === "base") return "#93C5FD";
                                                const type = ele.data("relationType");
                                                if (type === "subsidiary") return "#6366F1";
                                                if (type === "cooperation") return "#F59E0B";
                                                if (type === "competition") return "#EF4444";
                                                return "#94a3b8";
                                            },
                                                            "border-width": (ele: any) => ele.data("role") === "base" ? 3 : 2,
                                                            "width": (ele: any) => ele.data("role") === "base" ? "110px" : "85px",
                                                            "height": (ele: any) => ele.data("role") === "base" ? "110px" : "85px",
                                            "shape": "ellipse",
                                            "label": "data(label)",
                                            "color": (ele: any) => ele.data("role") === "base" ? "#ffffff" : "#0f172a",
                                            "font-size": (ele: any) => ele.data("role") === "base" ? "14px" : "12px",
                                            "font-weight": (ele: any) => ele.data("role") === "base" ? 700 : 500,
                                            "text-valign": "center",
                                            "text-halign": "center",
                                            "text-wrap": "wrap",
                                            "text-max-width": (ele: any) => ele.data("role") === "base" ? "120px" : "90px",
                                            "text-outline-width": 0,
                                            "padding": "6px"
                                        }
                                    },
                                    {
                                        selector: "edge",
                                        style: {
                                            "width": 2,
                                            "line-color": (ele: any) => {
                                                const type = ele.data("relationType");
                                                if (type === "subsidiary") return "#818CF8";
                                                if (type === "cooperation") return "#FBBF24";
                                                if (type === "competition") return "#F87171";
                                                return "#94a3b8";
                                            },
                                            "target-arrow-color": (ele: any) => {
                                                const type = ele.data("relationType");
                                                if (type === "subsidiary") return "#818CF8";
                                                if (type === "cooperation") return "#FBBF24";
                                                if (type === "competition") return "#F87171";
                                                return "#94a3b8";
                                            },
                                            "target-arrow-shape": "triangle",
                                            "curve-style": "straight",
                                            "opacity": 0.9,
                                            "label": "data(label)",
                                            "font-size": "11px",
                                            "text-background-color": "#ffffff",
                                            "text-background-padding": 2,
                                            "text-background-opacity": 0.8,
                                            "text-rotation": "autorotate"
                                        }
                                    }
                                ]}
                            />
                        </div>
                    ) : (
                        <div className="info-status">관련 기업 데이터가 없습니다.</div>
                    )}
                    {relatedReasonList.length > 0 && (
                        <div className="relation-reason-list">
                            {relatedReasonList.map((item) => (
                                <div key={item.id} className="relation-reason-card">
                                    <div className="relation-reason-header">
                                        <span
                                            className="relation-chip"
                                            style={{
                                                background: RELATED_FILTER_OPTIONS.find((opt) => opt.key === item.relationType)?.color || "#0f172a"
                                            }}
                                        >
                                            {relationTypeLabelMap[item.relationType]}
                                        </span>
                                        {item.score !== null && (
                                            <span className="relation-score">{(item.score * 100).toFixed(0)}%</span>
                                        )}
                                    </div>
                                    <div className="relation-reason-title">{item.label}</div>
                                    <p className="relation-reason-text">{item.reason}</p>
                                </div>
                            ))}
                        </div>
                    )}
                </div>

                {/* Company Compare */}
                <div className="info-card">
                    <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "24px" }}>
                        <h2>기업 비교 분석</h2>
                    </div>

                    <div>
                        <p style={{ marginBottom: "16px", color: "#6b7280" }}>
                            다른 기업과 비교하여 관계를 분석할 수 있습니다.
                        </p>
                        <div className="compare-search-container">
                            <div style={{ position: "relative" }}>
                                <input
                                    type="text"
                                    placeholder="비교할 기업명을 입력하세요"
                                    value={compareSearchTerm}
                                    onChange={(e) => setCompareSearchTerm(e.target.value)}
                                    className="compare-search-input"
                                    onFocus={() => {
                                        if (compareSearchTerm.trim() !== "" && compareResults.length === 0) {
                                            searchCompareCompany(compareSearchTerm);
                                        }
                                    }}
                                />
                                {compareSearchTerm.trim() !== "" && (
                                    <button
                                        onClick={() => {
                                            setCompareSearchTerm("");
                                            setCompareResults([]);
                                        }}
                                        style={{
                                            position: "absolute",
                                            right: "8px",
                                            top: "50%",
                                            transform: "translateY(-50%)",
                                            background: "none",
                                            border: "none",
                                            cursor: "pointer",
                                            fontSize: "18px",
                                            color: "#9ca3af",
                                            padding: "4px",
                                            display: "flex",
                                            alignItems: "center",
                                            justifyContent: "center",
                                        }}
                                    >
                                        ×
                                    </button>
                                )}
                            </div>
                            {compareSearchTerm.trim() !== "" && (
                                <>
                                    {compareResults.length > 0 ? (
                                        <ul className="compare-results-list">
                                            {compareResults.map((comp) => (
                                                <li
                                                    key={comp.id}
                                                    onClick={(e) => {
                                                        e.preventDefault();
                                                        e.stopPropagation();
                                                        console.log("기업 선택 클릭:", comp);
                                                        handleCompareCompanySelect(comp);
                                                    }}
                                                    className="compare-result-item"
                                                    style={{ cursor: "pointer" }}
                                                >
                                                    <strong>{comp.companyName}</strong>
                                                    <span>{comp.stockCode}</span>
                                                </li>
                                            ))}
                                        </ul>
                                    ) : (
                                        <div style={{ 
                                            padding: "12px", 
                                            textAlign: "center", 
                                            color: "#6b7280", 
                                            fontSize: "0.875rem",
                                            border: "1px solid #e5e7eb",
                                            borderTop: "none",
                                            borderRadius: "0 0 8px 8px",
                                            background: "#ffffff"
                                        }}>
                                            검색 결과가 없습니다.
                                        </div>
                                    )}
                                </>
                            )}
                        </div>

                        {/* 선택된 기업 배지 */}
                        {selectedCompareCompany && (
                            <div style={{ marginTop: "16px", marginBottom: "24px" }}>
                                <div style={{ display: "flex", flexWrap: "wrap", gap: "8px", alignItems: "center" }}>
                                    <span style={{ fontSize: "0.875rem", color: "#6b7280", marginRight: "8px" }}>
                                        선택된 기업:
                                    </span>
                                    <span
                                        style={{
                                            display: "inline-flex",
                                            alignItems: "center",
                                            gap: "6px",
                                            padding: "6px 12px",
                                            background: "#3B82F6",
                                            color: "white",
                                            borderRadius: "20px",
                                            fontSize: "0.875rem",
                                            fontWeight: 500,
                                        }}
                                    >
                                        {selectedCompareCompany.corpName}
                                        <button
                                            onClick={(e) => {
                                                e.stopPropagation();
                                                handleRemoveCompareCompany();
                                            }}
                                            style={{
                                                background: "rgba(255, 255, 255, 0.3)",
                                                border: "none",
                                                borderRadius: "50%",
                                                width: "18px",
                                                height: "18px",
                                                color: "white",
                                                cursor: "pointer",
                                                display: "flex",
                                                alignItems: "center",
                                                justifyContent: "center",
                                                fontSize: "12px",
                                                lineHeight: 1,
                                            }}
                                        >
                                            ×
                                        </button>
                                    </span>
                                </div>
                            </div>
                        )}

                        {/* 분석 보고서 및 그래프 */}
                        {selectedCompareCompany && (
                            <div className="compare-analysis-row">
                                {/* 관계 그래프 (Cytoscape) */}
                                <div className="compare-analysis-card compare-graph-card">
                                    <h3>관계 그래프</h3>
                                    {compareGraphLoading ? (
                                        <div className="info-status">그래프를 생성하는 중...</div>
                                    ) : compareGraphData && Array.isArray(compareGraphData) && compareGraphData.length > 0 ? (
                                        <div className="compare-graph-container">
                                            <CytoscapeComponent
                                                elements={compareGraphData}
                                                style={{ width: "100%", height: "100%" }}
                                                cy={(cy: cytoscape.Core) => {
                                                    compareGraphRef.current = cy;
                                                    cy.off("resize");
                                                    cy.off("layoutstop");
                                                    const handleLayoutStop = () => arrangeCompareGraphLayout(cy);
                                                    const handleResize = () => arrangeCompareGraphLayout(cy);
                                                    cy.one("layoutstop", handleLayoutStop);
                                                    cy.on("resize", handleResize);
                                                    const layout = cy.layout({
                                                        name: "cose",
                                                        idealEdgeLength: 100,
                                                        nodeOverlap: 20,
                                                        refresh: 20,
                                                        fit: false,
                                                        padding: 30,
                                                        randomize: false,
                                                        componentSpacing: 100,
                                                        nodeRepulsion: 400000,
                                                        edgeElasticity: 100,
                                                        nestingFactor: 5,
                                                        gravity: 80,
                                                        numIter: 1000,
                                                        initialTemp: 200,
                                                        coolingFactor: 0.95,
                                                        minTemp: 1.0
                                                    });
                                                    layout.run();
                                                    window.setTimeout(() => arrangeCompareGraphLayout(cy), 100);
                                                }}
                                                stylesheet={[
                                                    {
                                                        selector: "node",
                                                        style: {
                                                            "background-color": (ele: any) => {
                                                                const role = ele.data("role");
                                                                if (role === "base") return "#E0E7FF";
                                                                if (role === "compare") return "#FFE4D6";
                                                                return "#DCFCE7";
                                                            },
                                                            "border-color": (ele: any) => {
                                                                const role = ele.data("role");
                                                                if (role === "base") return "#6366F1";
                                                                if (role === "compare") return "#FB923C";
                                                                return "#10B981";
                                                            },
                                                            "border-width": (ele: any) => ele.data("role") === "relation" ? 1.5 : 3,
                                                            "label": "data(label)",
                                                            "width": (ele: any) => {
                                                                const role = ele.data("role");
                                                                if (role === "base" || role === "compare") return "120px";
                                                                return "70px";
                                                            },
                                                            "height": (ele: any) => {
                                                                const role = ele.data("role");
                                                                if (role === "base" || role === "compare") return "120px";
                                                                return "70px";
                                                            },
                                                            "shape": "ellipse",
                                                            "color": (ele: any) => {
                                                                const role = ele.data("role");
                                                                if (role === "base") return "#1E1B4B";
                                                                if (role === "compare") return "#78350F";
                                                                return "#065F46";
                                                            },
                                                            "font-size": (ele: any) => ele.data("role") === "relation" ? "11px" : "14px",
                                                            "font-weight": (ele: any) => ele.data("role") === "relation" ? 500 : 700,
                                                            "text-valign": "center",
                                                            "text-halign": "center",
                                                            "text-wrap": "wrap",
                                                            "text-max-width": (ele: any) => ele.data("role") === "relation" ? "70px" : "150px",
                                                            "text-outline-color": "rgba(255,255,255,0)",
                                                            "text-outline-width": 0,
                                                            "padding": "4px"
                                                        }
                                                    },
                                                    {
                                                        selector: "edge",
                                                        style: {
                                                            "width": 1.5,
                                                            "line-color": "#cbd5f5",
                                                            "target-arrow-color": "#cbd5f5",
                                                            "target-arrow-shape": "triangle",
                                                            "curve-style": "bezier",
                                                            "opacity": 0.9
                                                        }
                                                    }
                                                ]}
                                            />
                                        </div>
                                    ) : (
                                        <div className="info-status">그래프 데이터가 없습니다.</div>
                                    )}
                                </div>

                                {/* 분석 보고서 */}
                                <section className="compare-report-shell">
                                    <div className="report-card">
                                        <header className="report-card__header">
                                            <div>
                                                <p className="report-card__eyebrow">기업 관계 분석</p>
                                                <h2>기업 관계 리포트</h2>
                                            </div>
                                        </header>
                                        <div className="report-card__body">
                                            {compareReportLoading ? (
                                                <div className="info-status">레포트를 생성하는 중...</div>
                                            ) : compareReportText ? (
                                                <div
                                                    className="report-card__content"
                                                    dangerouslySetInnerHTML={createHtmlMarkup(compareReportText)}
                                                />
                                            ) : (
                                                <div className="info-status">레포트를 불러오는 중...</div>
                                            )}
                                        </div>
                                    </div>
                                </section>
                            </div>
                        )}
                    </div>
                </div>

                {/* News */}
                <div className="news-card">
                    <h2 className="news-title">최신 뉴스</h2>
                    {companyData?.news && companyData.news.length > 0 ? (
                        <div className="news-list">
                            {companyData.news.map((item, index) => (
                                <a
                                    key={index}
                                    href={item.link}
                                    target="_blank"
                                    rel="noopener noreferrer"
                                    className="news-item-link"
                                >
                                    <p className="news-item-title">{item.title}</p>
                                    <p className="news-item-date">
                                        {new Date(item.pubDate).toLocaleDateString('ko-KR', {
                                            year: 'numeric',
                                            month: 'long',
                                            day: 'numeric',
                                        })}
                                    </p>
                                </a>
                            ))}
                        </div>
                    ) : (
                        <div className="info-status">
                            최신 뉴스가 없습니다.
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

export default CompanyDetailPage;
