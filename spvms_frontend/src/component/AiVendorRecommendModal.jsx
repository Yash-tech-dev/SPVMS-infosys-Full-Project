import { useState } from 'react';
import axios from 'axios';
import AuthService from '../services/authService';

const AiVendorRecommendModal = ({
    isOpen,
    onClose,
    onSelectVendor,
    selectedVendorId = null,
    contextLabel = 'PR & Procurement'
}) => {
    const [loading, setLoading] = useState(false);
    const [errorMsg, setErrorMsg] = useState('');
    const [hasFetched, setHasFetched] = useState(false);
    const [vendors, setVendors] = useState([]);

    const fetchTop10Vendors = async () => {
        const currentUser = AuthService.getCurrentUser();
        if (!currentUser?.token) {
            setErrorMsg('Session expired or token missing. Please log in again.');
            setHasFetched(true);
            return;
        }

        setLoading(true);
        setErrorMsg('');
        setHasFetched(true);

        try {
            const config = {
                headers: {
                    Authorization: `Bearer ${currentUser.token}`
                }
            };
            const res = await axios.get((process.env.REACT_APP_API_URL || "http://localhost:8082") + "/api/ai/recommend-vendor", config);
            const list = Array.isArray(res.data?.topVendors) ? res.data.topVendors : [];
            setVendors(list.slice(0, 10));
        } catch (err) {
            const backendMessage =
                err?.response?.data?.message ||
                (typeof err?.response?.data === 'string' ? err.response.data : '') ||
                'Unable to load AI vendor recommendations right now. Please ensure backend and Ollama are running.';
            setErrorMsg(backendMessage);
            setVendors([]);
        } finally {
            setLoading(false);
        }
    };

    const getRiskBadgeStyle = (riskText = '') => {
        const normalized = String(riskText).toLowerCase();
        if (normalized.includes('low')) {
            return { backgroundColor: '#dcfce7', color: '#166534', border: '1px solid #86efac' };
        }
        if (normalized.includes('high')) {
            return { backgroundColor: '#fee2e2', color: '#991b1b', border: '1px solid #fca5a5' };
        }
        return { backgroundColor: '#fef3c7', color: '#92400e', border: '1px solid #fcd34d' };
    };

    const handlePickVendor = (vendorItem) => {
        if (typeof onSelectVendor === 'function') {
            onSelectVendor(vendorItem);
        }
        onClose();
    };

    if (!isOpen) return null;

    return (
        <div style={backdropStyle}>
            <div style={modalStyle}>
                <div style={headerStyle}>
                    <div>
                        <h3 style={{ margin: 0, color: '#0f172a' }}>
                            AI Assisted Top 10 Vendor Recommendations
                        </h3>
                        <small style={{ color: '#64748b' }}>
                            Context: {contextLabel} • Ranked on Partial/Fully Delivered POs &amp; Delivery Records
                        </small>
                    </div>
                    <button
                        type="button"
                        onClick={onClose}
                        style={closeBtnStyle}
                        aria-label="Close modal"
                    >
                        ✕
                    </button>
                </div>

                <div style={actionBarStyle}>
                    <button
                        type="button"
                        onClick={fetchTop10Vendors}
                        disabled={loading}
                        style={{
                            ...primaryBtnStyle,
                            opacity: loading ? 0.65 : 1,
                            cursor: loading ? 'not-allowed' : 'pointer'
                        }}
                    >
                        {loading ? 'Analyzing Delivery History (AI)...' : 'Generate Top 10 Recommendations'}
                    </button>

                    {!hasFetched && !loading && (
                        <span style={{ fontSize: '13px', color: '#475569' }}>
                            Click &quot;Generate Top 10 Recommendations&quot; to rank vendors using AI.
                        </span>
                    )}
                </div>

                {loading && (
                    <div style={stateBoxStyle}>
                        <div style={{ fontWeight: 'bold', color: '#1d4ed8', marginBottom: '6px' }}>
                            Evaluating vendor delivery performance...
                        </div>
                        <div style={{ fontSize: '13px', color: '#64748b' }}>
                            Aggregating eligible POs and delivery records for AI ranking. Please wait.
                        </div>
                    </div>
                )}

                {!loading && errorMsg && (
                    <div style={{ ...stateBoxStyle, backgroundColor: '#fef2f2', borderColor: '#fecaca' }}>
                        <div style={{ fontWeight: 'bold', color: '#991b1b', marginBottom: '6px' }}>
                            Could Not Fetch Recommendations
                        </div>
                        <div style={{ fontSize: '13px', color: '#7f1d1d', marginBottom: '12px' }}>
                            {errorMsg}
                        </div>
                        <button
                            type="button"
                            onClick={fetchTop10Vendors}
                            style={retryBtnStyle}
                        >
                            Retry
                        </button>
                    </div>
                )}

                {!loading && !errorMsg && hasFetched && vendors.length === 0 && (
                    <div style={{ ...stateBoxStyle, backgroundColor: '#f8fafc', borderColor: '#cbd5e1' }}>
                        <div style={{ fontWeight: 'bold', color: '#334155', marginBottom: '6px' }}>
                            No Vendor Recommendations Found
                        </div>
                        <div style={{ fontSize: '13px', color: '#64748b' }}>
                            No eligible vendor delivery records were returned for ranking.
                        </div>
                    </div>
                )}

                {!loading && !errorMsg && vendors.length > 0 && (
                    <div style={listContainerStyle}>
                        {vendors.map((item, idx) => {
                            const rankNum = item.rank || idx + 1;
                            const isAlreadySelected =
                                selectedVendorId != null &&
                                item.userId != null &&
                                String(selectedVendorId) === String(item.userId);

                            return (
                                <div
                                    key={`${item.userId ?? item.vendorName}-${rankNum}`}
                                    style={{
                                        ...cardStyle,
                                        borderColor: isAlreadySelected ? '#16a34a' : '#e2e8f0'
                                    }}
                                >
                                    <div style={cardTopRowStyle}>
                                        <div style={{ display: 'flex', alignItems: 'center', gap: '10px', flexWrap: 'wrap' }}>
                                            <span style={rankBadgeStyle}>#{rankNum}</span>
                                            <strong style={{ fontSize: '15px', color: '#0f172a' }}>
                                                {item.vendorName || 'Unknown Vendor'}
                                            </strong>
                                            {item.userId != null && (
                                                <span style={{ fontSize: '12px', color: '#64748b' }}>
                                                    (User ID: {item.userId})
                                                </span>
                                            )}
                                        </div>

                                        <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                                            <span style={{ ...riskPillStyle, ...getRiskBadgeStyle(item.riskAssessment) }}>
                                                Risk: {item.riskAssessment || 'Moderate Risk'}
                                            </span>
                                            {typeof onSelectVendor === 'function' && (
                                                <button
                                                    type="button"
                                                    onClick={() => handlePickVendor(item)}
                                                    style={selectBtnStyle}
                                                >
                                                    {isAlreadySelected ? 'Selected' : 'Select Vendor'}
                                                </button>
                                            )}
                                        </div>
                                    </div>

                                    <p style={summaryTextStyle}>
                                        {item.performanceSummary || 'Performance summary not available.'}
                                    </p>
                                </div>
                            );
                        })}
                    </div>
                )}
            </div>
        </div>
    );
};

const backdropStyle = {
    position: 'fixed',
    inset: 0,
    backgroundColor: 'rgba(15, 23, 42, 0.55)',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    zIndex: 1000,
    padding: '16px'
};

const modalStyle = {
    backgroundColor: '#ffffff',
    borderRadius: '10px',
    width: '100%',
    maxWidth: '780px',
    maxHeight: '86vh',
    overflowY: 'auto',
    padding: '20px',
    boxShadow: '0 20px 45px rgba(0, 0, 0, 0.25)',
    fontFamily: 'Arial, sans-serif'
};

const headerStyle = {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'flex-start',
    borderBottom: '1px solid #e2e8f0',
    paddingBottom: '12px'
};

const closeBtnStyle = {
    background: 'transparent',
    border: '1px solid #cbd5e1',
    borderRadius: '6px',
    padding: '4px 10px',
    cursor: 'pointer',
    fontSize: '14px',
    color: '#334155'
};

const actionBarStyle = {
    display: 'flex',
    alignItems: 'center',
    gap: '12px',
    marginTop: '14px',
    marginBottom: '14px',
    flexWrap: 'wrap'
};

const primaryBtnStyle = {
    backgroundColor: '#2563eb',
    color: '#ffffff',
    border: 'none',
    borderRadius: '6px',
    padding: '9px 16px',
    fontWeight: 'bold',
    fontSize: '13px'
};

const retryBtnStyle = {
    backgroundColor: '#dc2626',
    color: '#ffffff',
    border: 'none',
    borderRadius: '5px',
    padding: '6px 12px',
    fontSize: '12px',
    cursor: 'pointer'
};

const stateBoxStyle = {
    border: '1px solid #bfdbfe',
    backgroundColor: '#eff6ff',
    borderRadius: '8px',
    padding: '16px',
    marginTop: '8px'
};

const listContainerStyle = {
    display: 'flex',
    flexDirection: 'column',
    gap: '10px',
    marginTop: '8px'
};

const cardStyle = {
    border: '1px solid #e2e8f0',
    borderRadius: '8px',
    padding: '12px 14px',
    backgroundColor: '#ffffff'
};

const cardTopRowStyle = {
    display: 'flex',
    justifyContent: 'space-between',
    alignItems: 'center',
    gap: '10px',
    flexWrap: 'wrap'
};

const rankBadgeStyle = {
    backgroundColor: '#0f172a',
    color: '#ffffff',
    borderRadius: '999px',
    padding: '2px 9px',
    fontSize: '12px',
    fontWeight: 'bold'
};

const riskPillStyle = {
    borderRadius: '999px',
    padding: '3px 10px',
    fontSize: '12px',
    fontWeight: 'bold'
};

const selectBtnStyle = {
    backgroundColor: '#16a34a',
    color: '#ffffff',
    border: 'none',
    borderRadius: '6px',
    padding: '6px 12px',
    fontSize: '12px',
    fontWeight: 'bold',
    cursor: 'pointer'
};

const summaryTextStyle = {
    margin: '8px 0 0 0',
    fontSize: '13px',
    color: '#334155',
    lineHeight: 1.45
};

export default AiVendorRecommendModal;