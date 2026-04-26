import React, { useState } from 'react';
import { Send } from 'lucide-react';
import api from '../../services/api';
import toast from 'react-hot-toast';

const FinanceQueryBox = () => {
  const [query, setQuery] = useState('');
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!query.trim()) {
      toast.error('Please enter a question');
      return;
    }

    setLoading(true);
    try {
      const res = await api.post('/query', { query });
      setResult({
        question: query,
        answer: res.data?.data?.answer || 'Unable to process query',
      });
      setQuery('');
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to process query');
      setResult(null);
    } finally {
      setLoading(false);
    }
  };

  const handleKeyDown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSubmit(e);
    }
  };

  return (
    <div style={{ marginBottom: 28 }}>
      {/* Query Input Box */}
      <div className="card">
        <form onSubmit={handleSubmit}>
          <div style={{ display: 'flex', gap: 10, alignItems: 'stretch' }}>
            <input
              type="text"
              className="form-control"
              placeholder="Ask your finances... (e.g., How much did I spend on food last month?)"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              onKeyDown={handleKeyDown}
              disabled={loading}
              style={{ flex: 1, minHeight: 48 }}
            />
            <button
              type="submit"
              className="btn btn-primary"
              disabled={loading || !query.trim()}
              style={{ padding: '10px 20px' }}
            >
              {loading ? (
                <div className="spinner" style={{ width: 16, height: 16, borderWidth: 2 }} />
              ) : (
                <Send size={16} />
              )}
            </button>
          </div>
        </form>
      </div>

      {/* Query Result */}
      {result && (
        <div className="card" style={{ marginTop: 16, borderLeft: '4px solid var(--accent-blue)' }}>
          <div style={{ marginBottom: 12 }}>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.05em', fontWeight: 500 }}>
              Question
            </p>
            <p style={{ fontSize: '1rem', color: 'var(--text-primary)', fontWeight: 600, marginTop: 4 }}>
              {result.question}
            </p>
          </div>

          <div style={{ borderTop: '1px solid var(--border)', paddingTop: 16 }}>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', letterSpacing: '0.05em', fontWeight: 500 }}>
              Answer
            </p>
            <p style={{ fontSize: '1.2rem', color: 'var(--accent-blue)', fontWeight: 700, marginTop: 8 }}>
              {result.answer}
            </p>
          </div>
        </div>
      )}
    </div>
  );
};

export default FinanceQueryBox;
