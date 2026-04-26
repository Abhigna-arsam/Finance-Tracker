import React, { useState, useEffect, useCallback } from 'react';
import { Wallet, TrendingUp, TrendingDown, ArrowUpRight, ArrowDownRight } from 'lucide-react';
import { dashboardService } from '../services/financeService';
import StatCard from '../components/common/StatCard';
import IncomeExpenseBarChart from '../components/charts/IncomeExpenseBarChart';
import ExpensePieChart from '../components/charts/ExpensePieChart';
import MonthlyTrendChart from '../components/charts/MonthlyTrendChart';
import { LoadingSpinner } from '../components/common/StateComponents';
import { formatCurrency, formatDate } from '../utils/formatters';
import FinanceQueryBox from '../components/ai/FinanceQueryBox';
import InsightsPanel from '../components/insights/InsightsPanel';
import AnomalyList from '../components/anomalies/AnomalyList';
import toast from 'react-hot-toast';

const DashboardPage = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  const fetchDashboard = useCallback(async () => {
    try {
      const res = await dashboardService.getDashboard();
      setData(res.data);
    } catch {
      toast.error('Failed to load dashboard data');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchDashboard(); }, [fetchDashboard]);

  if (loading) return <LoadingSpinner text="Loading dashboard…" />;

  const recentAll = [
    ...(data?.recentIncomes || []).map((i) => ({ ...i, type: 'income' })),
    ...(data?.recentExpenses || []).map((e) => ({ ...e, type: 'expense' })),
  ].sort((a, b) => new Date(b.date) - new Date(a.date)).slice(0, 8);

  return (
    <div className="page-container">
      <div className="page-header">
        <div>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Your financial overview at a glance</p>
        </div>
      </div>

      {/* Stat Cards */}
      <div className="stats-grid">
        <StatCard
          label="Total Balance"
          value={data?.totalBalance}
          colorClass="blue"
          icon={<Wallet size={20} />}
          subtitle="Net position"
        />
        <StatCard
          label="Total Income"
          value={data?.totalIncome}
          colorClass="green"
          icon={<TrendingUp size={20} />}
          subtitle="All time earnings"
        />
        <StatCard
          label="Total Expenses"
          value={data?.totalExpense}
          colorClass="red"
          icon={<TrendingDown size={20} />}
          subtitle="All time spending"
        />
      </div>

      {/* Charts row 1 */}
      <div className="charts-grid">
        <IncomeExpenseBarChart data={data?.monthlyData || []} />
        <ExpensePieChart data={data?.expenseByCategory || {}} />
      </div>

      {/* Charts row 2 */}
      <div style={{ marginBottom: 28 }}>
        <MonthlyTrendChart data={data?.monthlyData || []} />
      </div>

      {/* AI Query Box */}
      <FinanceQueryBox />

      {/* Smart Insights */}
      <InsightsPanel />

      {/* Recent Transactions */}
      <div className="card">
        <div className="section-header">
          <p className="section-title">Recent Transactions</p>
        </div>
        {recentAll.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '40px 0', color: 'var(--text-muted)', fontSize: '0.88rem' }}>
            No transactions yet. Add income or expenses to get started.
          </div>
        ) : (
          <div className="table-wrapper" style={{ border: 'none' }}>
            <table>
              <thead>
                <tr>
                  <th>Type</th>
                  <th>Description</th>
                  <th>Date</th>
                  <th style={{ textAlign: 'right' }}>Amount</th>
                </tr>
              </thead>
              <tbody>
                {recentAll.map((tx, i) => (
                  <tr key={i}>
                    <td>
                      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                        <div style={{
                          width: 30, height: 30, borderRadius: 8,
                          background: tx.type === 'income' ? 'var(--accent-green-dim)' : 'var(--accent-red-dim)',
                          display: 'flex', alignItems: 'center', justifyContent: 'center',
                        }}>
                          {tx.type === 'income'
                            ? <ArrowUpRight size={14} color="var(--accent-green)" />
                            : <ArrowDownRight size={14} color="var(--accent-red)" />
                          }
                        </div>
                        <span className={`badge ${tx.type === 'income' ? 'badge-green' : 'badge-red'}`}>
                          {tx.type === 'income' ? tx.source : tx.category}
                        </span>
                      </div>
                    </td>
                    <td style={{ color: 'var(--text-secondary)', fontSize: '0.85rem' }}>
                      {tx.description || '—'}
                    </td>
                    <td style={{ color: 'var(--text-secondary)', fontSize: '0.85rem' }}>
                      {formatDate(tx.date)}
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <span className={tx.type === 'income' ? 'amount-income' : 'amount-expense'}>
                        {tx.type === 'income' ? '+' : '-'}{formatCurrency(tx.amount)}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Recent Anomalies */}
      <AnomalyList />
    </div>
  );
};

export default DashboardPage;
