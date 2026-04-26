import React, { useState, useEffect } from 'react';
import { AlertCircle } from 'lucide-react';
import api from '../../services/api';
import { formatCurrency, formatDate } from '../../utils/formatters';
import toast from 'react-hot-toast';

const AnomalyList = () => {
  const [anomalies, setAnomalies] = useState([]);
  const [loading, setLoading] = useState(false);
  const [feedbackLoading, setFeedbackLoading] = useState(null);

  const fetchAnomalies = async () => {
    setLoading(true);
    try {
      const res = await api.get('/anomalies');
      setAnomalies(res.data?.data || []);
    } catch (error) {
      console.error('Failed to fetch anomalies:', error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAnomalies();
  }, []);

  const handleMarkNormal = async (anomalyId) => {
    setFeedbackLoading(anomalyId);
    try {
      await api.post(`/anomalies/${anomalyId}/feedback`);
      setAnomalies((prev) => prev.filter((a) => a.id !== anomalyId));
      toast.success('Feedback recorded. Threshold updated.');
    } catch (error) {
      toast.error('Failed to mark as normal');
    } finally {
      setFeedbackLoading(null);
    }
  };

  if (loading) {
    return (
      <div className="card">
        <div className="section-header">
          <p className="section-title">Recent Anomalies</p>
        </div>
        <div style={{ textAlign: 'center', padding: '20px', color: 'var(--text-muted)' }}>
          Loading anomalies…
        </div>
      </div>
    );
  }

  if (anomalies.length === 0) {
    return (
      <div className="card">
        <div className="section-header">
          <p className="section-title">Recent Anomalies</p>
        </div>
        <div style={{ textAlign: 'center', padding: '20px', color: 'var(--text-muted)', fontSize: '0.9rem' }}>
          ✓ No unusual expenses detected. Keep up the great spending habits!
        </div>
      </div>
    );
  }

  return (
    <div className="card">
      <div className="section-header">
        <p className="section-title">⚠ Recent Anomalies</p>
      </div>
      <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        {anomalies.map((anomaly) => (
          <div
            key={anomaly.id}
            style={{
              padding: 16,
              borderRadius: 14,
              background: 'rgba(255, 92, 124, 0.08)',
              border: '1px solid rgba(255, 92, 124, 0.18)',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'flex-start', gap: 12, marginBottom: 8 }}>
              <AlertCircle size={18} color="var(--accent-red)" style={{ marginTop: 2, flexShrink: 0 }} />
              <div style={{ flex: 1 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 4 }}>
                  <span style={{ fontWeight: 600, color: 'var(--text-primary)' }}>
                    {anomaly.category}
                  </span>
                  <span style={{ fontWeight: 700, color: 'var(--accent-red)' }}>
                    {formatCurrency(anomaly.amount)}
                  </span>
                </div>
                <div style={{ fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
                  {formatDate(anomaly.date)}
                </div>
                {anomaly.reason && (
                  <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)', marginTop: 6 }}>
                    {anomaly.reason}
                  </div>
                )}
              </div>
            </div>
            <button
              className="btn btn-sm btn-ghost"
              onClick={() => handleMarkNormal(anomaly.id)}
              disabled={feedbackLoading === anomaly.id}
              style={{ alignSelf: 'flex-end', marginTop: 8 }}
            >
              {feedbackLoading === anomaly.id ? 'Saving…' : 'This is normal'}
            </button>
          </div>
        ))}
      </div>
    </div>
  );
};

export default AnomalyList;
