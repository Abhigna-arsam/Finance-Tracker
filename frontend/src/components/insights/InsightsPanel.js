import React, { useState, useEffect } from 'react';
import { TrendingUp, TrendingDown, Award } from 'lucide-react';
import api from '../../services/api';

const InsightsPanel = () => {
  const [insights, setInsights] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const fetchInsights = async () => {
      setLoading(true);
      try {
        const res = await api.get('/insights');
        setInsights(res.data?.data || []);
      } catch (error) {
        console.error('Failed to fetch insights:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchInsights();
  }, []);

  const getInsightIcon = (insight) => {
    if (insight.type === 'increase') return <TrendingUp size={20} color="var(--accent-red)" />;
    if (insight.type === 'decrease') return <TrendingDown size={20} color="var(--accent-green)" />;
    return <Award size={20} color="var(--accent-blue)" />;
  };

  const getInsightBackground = (insight) => {
    if (insight.type === 'increase') return 'rgba(255, 92, 124, 0.08)';
    if (insight.type === 'decrease') return 'rgba(0, 217, 126, 0.08)';
    return 'rgba(79, 142, 247, 0.08)';
  };

  const getInsightBorder = (insight) => {
    if (insight.type === 'increase') return '1px solid rgba(255, 92, 124, 0.18)';
    if (insight.type === 'decrease') return '1px solid rgba(0, 217, 126, 0.18)';
    return '1px solid rgba(79, 142, 247, 0.18)';
  };

  if (loading) {
    return (
      <div className="card" style={{ marginBottom: 28 }}>
        <div className="section-header">
          <p className="section-title">💡 Smart Insights</p>
        </div>
        <div style={{ textAlign: 'center', padding: '20px', color: 'var(--text-muted)' }}>
          Loading insights…
        </div>
      </div>
    );
  }

  if (insights.length === 0) {
    return (
      <div className="card" style={{ marginBottom: 28 }}>
        <div className="section-header">
          <p className="section-title">💡 Smart Insights</p>
        </div>
        <div style={{ textAlign: 'center', padding: '20px', color: 'var(--text-muted)', fontSize: '0.9rem' }}>
          Add more transactions to receive personalized insights.
        </div>
      </div>
    );
  }

  return (
    <div className="card" style={{ marginBottom: 28 }}>
      <div className="section-header">
        <p className="section-title">💡 Smart Insights</p>
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: 16 }}>
        {insights.map((insight, idx) => (
          <div
            key={idx}
            style={{
              padding: 16,
              borderRadius: 14,
              background: getInsightBackground(insight),
              border: getInsightBorder(insight),
              display: 'flex',
              gap: 12,
            }}
          >
            <div style={{ flexShrink: 0, marginTop: 2 }}>
              {getInsightIcon(insight)}
            </div>
            <div style={{ flex: 1 }}>
              <p style={{ fontWeight: 600, color: 'var(--text-primary)', marginBottom: 4 }}>
                {insight.title}
              </p>
              <p style={{ fontSize: '0.9rem', color: 'var(--text-secondary)', lineHeight: 1.5 }}>
                {insight.detail}
              </p>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};

export default InsightsPanel;
