import React, { useState, useEffect, useCallback } from 'react';
import { Plus, Trash2, Download } from 'lucide-react';
import toast from 'react-hot-toast';
import { expenseService } from '../services/financeService';
import { formatCurrency, formatDate, todayISO, EXPENSE_CATEGORIES, CATEGORY_COLORS } from '../utils/formatters';
import { LoadingSpinner, EmptyState } from '../components/common/StateComponents';
import Modal from '../components/common/Modal';

const INITIAL_FORM = { amount: '', category: '', date: todayISO(), description: '' };

const ExpensePage = () => {
  const [expenses, setExpenses]   = useState([]);
  const [loading, setLoading]     = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [form, setForm]           = useState(INITIAL_FORM);
  const [errors, setErrors]       = useState({});
  const [saving, setSaving]       = useState(false);
  const [deleting, setDeleting]   = useState(null);
  const [filterCat, setFilterCat] = useState('');

  const fetchExpenses = useCallback(async () => {
    try {
      const res = await expenseService.getAll();
      setExpenses(res.data || []);
    } catch {
      toast.error('Failed to load expenses');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchExpenses(); }, [fetchExpenses]);

  const validate = () => {
    const e = {};
    if (!form.amount || isNaN(form.amount) || Number(form.amount) <= 0) e.amount = 'Enter a valid positive amount';
    if (!form.category) e.category = 'Category is required';
    if (!form.date) e.date = 'Date is required';
    setErrors(e);
    return !Object.keys(e).length;
  };

  const handleAdd = async (e) => {
    e.preventDefault();
    if (!validate()) return;
    setSaving(true);
    try {
      const res = await expenseService.add({ ...form, amount: Number(form.amount) });
      setExpenses((prev) => [res.data, ...prev]);
      toast.success('Expense added!');
      setShowModal(false);
      setForm(INITIAL_FORM);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to add expense');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (id) => {
    setDeleting(id);
    try {
      await expenseService.delete(id);
      setExpenses((prev) => prev.filter((e) => e.id !== id));
      toast.success('Expense deleted');
    } catch {
      toast.error('Failed to delete expense');
    } finally {
      setDeleting(null);
    }
  };

  const displayedExpenses = filterCat
    ? expenses.filter((e) => e.category === filterCat)
    : expenses;

  const totalExpense = displayedExpenses.reduce((sum, e) => sum + Number(e.amount), 0);

  const categories = [...new Set(expenses.map((e) => e.category))].sort();

  return (
    <div className="page-container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Expenses</h1>
          <p className="page-subtitle">
            {displayedExpenses.length} record{displayedExpenses.length !== 1 ? 's' : ''} · Total:{' '}
            <span className="amount-expense">{formatCurrency(totalExpense)}</span>
          </p>
        </div>
        <div style={{ display: 'flex', gap: 10 }}>
          <button className="btn btn-ghost btn-sm" onClick={() => expenseService.exportExcel()}>
            <Download size={15} /> Export Excel
          </button>
          <button className="btn btn-primary" onClick={() => { setForm(INITIAL_FORM); setErrors({}); setShowModal(true); }}>
            <Plus size={16} /> Add Expense
          </button>
        </div>
      </div>

      {/* Category filter */}
      {categories.length > 0 && (
        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginBottom: 20 }}>
          <button
            className={`btn btn-sm ${filterCat === '' ? 'btn-primary' : 'btn-ghost'}`}
            onClick={() => setFilterCat('')}
          >
            All
          </button>
          {categories.map((cat) => (
            <button
              key={cat}
              className={`btn btn-sm ${filterCat === cat ? 'btn-primary' : 'btn-ghost'}`}
              onClick={() => setFilterCat(cat === filterCat ? '' : cat)}
              style={filterCat === cat ? {} : { borderColor: CATEGORY_COLORS[cat] || 'var(--border)', color: CATEGORY_COLORS[cat] || 'var(--text-secondary)' }}
            >
              {cat}
            </button>
          ))}
        </div>
      )}

      {loading ? (
        <LoadingSpinner text="Loading expenses…" />
      ) : displayedExpenses.length === 0 ? (
        <div className="card">
          <EmptyState icon="💸" title="No expenses recorded" subtitle="Click 'Add Expense' to log your first entry" />
        </div>
      ) : (
        <div className="card" style={{ padding: 0 }}>
          <div className="table-wrapper" style={{ border: 'none', borderRadius: 'var(--radius-lg)' }}>
            <table>
              <thead>
                <tr>
                  <th>Category</th>
                  <th>Amount</th>
                  <th>Date</th>
                  <th>Description</th>
                  <th className="delete-btn-cell"></th>
                </tr>
              </thead>
              <tbody>
                {displayedExpenses.map((expense) => {
                  const color = CATEGORY_COLORS[expense.category] || '#94a3b8';
                  return (
                    <tr key={expense.id}>
                      <td>
                        <span className="badge" style={{
                          background: `${color}20`,
                          color: color,
                        }}>
                          {expense.category}
                        </span>
                      </td>
                      <td className="amount-expense">{formatCurrency(expense.amount)}</td>
                      <td style={{ color: 'var(--text-secondary)', fontSize: '0.85rem' }}>
                        {formatDate(expense.date)}
                      </td>
                      <td style={{ color: 'var(--text-secondary)', fontSize: '0.85rem' }}>
                        {expense.description || '—'}
                      </td>
                      <td className="delete-btn-cell">
                        <button
                          className="delete-btn"
                          onClick={() => handleDelete(expense.id)}
                          disabled={deleting === expense.id}
                          title="Delete"
                        >
                          {deleting === expense.id
                            ? <div className="spinner" style={{ width: 14, height: 14, borderWidth: 2 }} />
                            : <Trash2 size={14} />
                          }
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Modal */}
      {showModal && (
        <Modal onClose={() => setShowModal(false)}>
          <div className="modal-header">
            <h3 className="modal-title">Add Expense</h3>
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
              <label className="form-label">Category</label>
              <select
                className="form-control"
                value={form.category}
                onChange={(e) => setForm({ ...form, category: e.target.value })}
              >
                <option value="">Select category</option>
                {EXPENSE_CATEGORIES.map((c) => <option key={c} value={c}>{c}</option>)}
              </select>
              {errors.category && <p className="form-error">{errors.category}</p>}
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
                placeholder="e.g. Lunch with team"
                value={form.description}
                onChange={(e) => setForm({ ...form, description: e.target.value })}
              />
            </div>
            <div style={{ display: 'flex', gap: 10, marginTop: 8 }}>
              <button type="button" className="btn btn-ghost" style={{ flex: 1 }} onClick={() => setShowModal(false)}>
                Cancel
              </button>
              <button type="submit" className="btn btn-primary" style={{ flex: 1, justifyContent: 'center' }} disabled={saving}>
                {saving ? <><div className="spinner" style={{ width: 15, height: 15, borderWidth: 2 }} /> Saving…</> : 'Add Expense'}
              </button>
            </div>
          </form>
        </Modal>
      )}
    </div>
  );
};

export default ExpensePage;
