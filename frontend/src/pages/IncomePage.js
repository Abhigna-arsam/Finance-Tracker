import React, { useState, useEffect, useCallback } from 'react';
import { Plus, Trash2, Download } from 'lucide-react';
import toast from 'react-hot-toast';
import { incomeService } from '../services/financeService';
import { formatCurrency, formatDate, todayISO, INCOME_SOURCES } from '../utils/formatters';
import { LoadingSpinner, EmptyState } from '../components/common/StateComponents';
import Modal from '../components/common/Modal';

const INITIAL_FORM = { amount: '', source: '', date: todayISO(), description: '' };

const IncomePage = () => {
  const [incomes, setIncomes]   = useState([]);
  const [loading, setLoading]   = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm]         = useState(INITIAL_FORM);
  const [errors, setErrors]     = useState({});
  const [saving, setSaving]     = useState(false);
  const [deleting, setDeleting] = useState(null);

  const fetchIncomes = useCallback(async () => {
    try {
      const res = await incomeService.getAll();
      setIncomes(res.data || []);
    } catch {
      toast.error('Failed to load incomes');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchIncomes(); }, [fetchIncomes]);

  const validate = () => {
    const e = {};
    if (!form.amount || isNaN(form.amount) || Number(form.amount) <= 0) e.amount = 'Enter a valid positive amount';
    if (!form.source) e.source = 'Source is required';
    if (!form.date) e.date = 'Date is required';
    setErrors(e);
    return !Object.keys(e).length;
  };

  const handleAdd = async (e) => {
    e.preventDefault();
    if (!validate()) return;
    setSaving(true);
    try {
      const res = await incomeService.add({ ...form, amount: Number(form.amount) });
      setIncomes((prev) => [res.data, ...prev]);
      toast.success('Income added!');
      setShowModal(false);
      setForm(INITIAL_FORM);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to add income');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id) => {
    setDeleting(id);
    try {
      await incomeService.delete(id);
      setIncomes((prev) => prev.filter((i) => i.id !== id));
      toast.success('Income deleted');
    } catch {
      toast.error('Failed to delete income');
    } finally {
      setDeleting(null);
    }
  };

  const totalIncome = incomes.reduce((sum, i) => sum + Number(i.amount), 0);

  return (
    <div className="page-container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Income</h1>
          <p className="page-subtitle">
            {incomes.length} record{incomes.length !== 1 ? 's' : ''} · Total: {' '}
            <span className="amount-income">{formatCurrency(totalIncome)}</span>
          </p>
        </div>
        <div style={{ display: 'flex', gap: 10 }}>
          <button className="btn btn-ghost btn-sm" onClick={() => incomeService.exportExcel()}>
            <Download size={15} /> Export Excel
          </button>
          <button className="btn btn-primary" onClick={() => { setForm(INITIAL_FORM); setErrors({}); setShowModal(true); }}>
            <Plus size={16} /> Add Income
          </button>
        </div>
      </div>

      {loading ? (
        <LoadingSpinner text="Loading incomes…" />
      ) : incomes.length === 0 ? (
        <div className="card">
          <EmptyState icon="💵" title="No incomes recorded" subtitle="Click 'Add Income' to log your first entry" />
        </div>
      ) : (
        <div className="card" style={{ padding: 0 }}>
          <div className="table-wrapper" style={{ border: 'none', borderRadius: 'var(--radius-lg)' }}>
            <table>
              <thead>
                <tr>
                  <th>Source</th>
                  <th>Amount</th>
                  <th>Date</th>
                  <th>Description</th>
                  <th className="delete-btn-cell"></th>
                </tr>
              </thead>
              <tbody>
                {incomes.map((income) => (
                  <tr key={income.id}>
                    <td>
                      <span className="badge badge-green">{income.source}</span>
                    </td>
                    <td className="amount-income">{formatCurrency(income.amount)}</td>
                    <td style={{ color: 'var(--text-secondary)', fontSize: '0.85rem' }}>
                      {formatDate(income.date)}
                    </td>
                    <td style={{ color: 'var(--text-secondary)', fontSize: '0.85rem' }}>
                      {income.description || '—'}
                    </td>
                    <td className="delete-btn-cell">
                      <button
                        className="delete-btn"
                        onClick={() => handleDelete(income.id)}
                        disabled={deleting === income.id}
                        title="Delete"
                      >
                        {deleting === income.id
                          ? <div className="spinner" style={{ width: 14, height: 14, borderWidth: 2 }} />
                          : <Trash2 size={14} />
                        }
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Modal */}
      {showModal && (
        <Modal onClose={() => setShowModal(false)}>
          <div className="modal-header">
            <h3 className="modal-title">Add Income</h3>
            <button className="modal-close" onClick={() => setShowModal(false)}>✕</button>
          </div>
          <form onSubmit={handleAdd} noValidate>
            <div className="form-group">
              <label className="form-label">Amount (₹)</label>
              <input
                type="number"
                className="form-control"
                placeholder="0.00"
                step="0.01"
                min="0"
                value={form.amount}
                onChange={(e) => setForm({ ...form, amount: e.target.value })}
              />
              {errors.amount && <p className="form-error">{errors.amount}</p>}
            </div>
            <div className="form-group">
              <label className="form-label">Source</label>
              <select
                className="form-control"
                value={form.source}
                onChange={(e) => setForm({ ...form, source: e.target.value })}
              >
                <option value="">Select source</option>
                {INCOME_SOURCES.map((s) => <option key={s} value={s}>{s}</option>)}
              </select>
              {errors.source && <p className="form-error">{errors.source}</p>}
            </div>
            <div className="form-group">
              <label className="form-label">Date</label>
              <input
                type="date"
                className="form-control"
                value={form.date}
                onChange={(e) => setForm({ ...form, date: e.target.value })}
              />
              {errors.date && <p className="form-error">{errors.date}</p>}
            </div>
            <div className="form-group">
              <label className="form-label">Description (optional)</label>
              <input
                type="text"
                className="form-control"
                placeholder="e.g. Monthly salary"
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
              />
            </div>
            <div style={{ display: 'flex', gap: 10, marginTop: 8 }}>
              <button type="button" className="btn btn-ghost" style={{ flex: 1 }} onClick={() => setShowModal(false)}>
                Cancel
              </button>
              <button type="submit" className="btn btn-primary" style={{ flex: 1, justifyContent: 'center' }} disabled={saving}>
                {saving ? <><div className="spinner" style={{ width: 15, height: 15, borderWidth: 2 }} /> Saving…</> : 'Add Income'}
              </button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
};

export default IncomePage;
