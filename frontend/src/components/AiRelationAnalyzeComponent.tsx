import {useState} from "react";

const AiRelationAnalyzeComponent = () => {
    const [responseText, setResponseText] = useState<string>("");
    const [loading, setLoading] = useState<boolean>(false);

    const handleClick = async () => {
        setLoading(true);
        setResponseText("");    // 이전 응답 초기화

        try {
            // 로컬 개발 환경에서는 Vite 프록시 사용, 프로덕션에서는 nginx 프록시 사용
            const res = await fetch("/api/chatgpt/test", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                },
            });

            if (!res.ok) {
                throw new Error("요청 실패");
            }

            const text = await res.text();
            setResponseText(text);
        } catch (err: any) {
            setResponseText("에러 발생: " + err.message);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div style={{padding: "20px", fontFamily: "sans-serif"}}>
            <h2>분석 요청 테스트</h2>
            <button
                onClick={handleClick}
                disabled={loading}
                style={{
                    padding: "10px 20px",
                    fontSize: "16px",
                    cursor: loading ? "not-allowed" : "pointer",
                    backgroundColor: "#007BFF",
                    color: "white",
                    border: "none",
                    borderRadius: "8px",
                }}
            >
                {loading ? "요청 중..." : "분석 요청하기"}
            </button>

            {responseText && (
                <div
                    style={{
                        marginTop: "20px",
                        padding: "15px",
                        border: "1px solid #ddd",
                        borderRadius: "8px",
                        background: "#f9f9f9",
                        whiteSpace: "pre-wrap",
                    }}
                >
                    {responseText}
                </div>
            )}
        </div>
    );
};


export default AiRelationAnalyzeComponent;