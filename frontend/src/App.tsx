// src/App.tsx
import { BrowserRouter, Routes, Route } from "react-router-dom";
import MainPage from "./pages/MainPage";
import CompanyDetailPage from "./pages/CompanyDetailPage";
import CompanyComparePage from "./pages/CompanyComparePage";

function App() {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<MainPage />} />
                <Route path="/company-detail/:companyId" element={<CompanyDetailPage />} />
                <Route path="/company-compare" element={<CompanyComparePage />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;
