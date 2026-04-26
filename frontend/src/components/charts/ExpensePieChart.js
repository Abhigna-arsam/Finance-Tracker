import React from 'react';
import {
  PieChart, Pie, Cell, Tooltip, Legend, ResponsiveContainer,
} from 'recharts';
import { CATEGORY_COLORS } from '../../utils/formatters';

const CustomTooltip = ({ active, payload }) => {
  if (!active || !payload?.length) return null;
  const { name, value } = payload[0];
  return (
    <div style={{
      background: 'var(--bg-card)',
      border: '1px solid var(--border-light)',
      borderRadius: 10,
      padding: '10px 14px',
      fontSize: '0.82rem',
    }}>
      <p style={{ color: 'var(--text-secondary)', marginBottom: 4, fontWeight: 600 }}>{name}</p>
      <p style={{ color: 'var(--accent-red)' }}>
        ₹{Number(value).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
      </p>
    </div>
  );
};

const ExpensePieChart = ({ data = {} }) => {
  const chartData = Object.entries(data).map(([name, value]) => ({
    name,
    value: Number(value),
  }));

  if (!chartData.length) {
    return (
      <div className="card">
        <p className="chart-title">Expenses by Category</p>
        <div style={{ textAlign: 'center', padding: '50px 0', color: 'var(--text-muted)', fontSize: '0.88rem' }}>
          No expense data yet
        </div>
      </div>
    );
  }

  return (
    <div className="card">
      <p className="chart-title">Expenses by Category</p>
      <ResponsiveContainer width="100%" height={260}>
        <PieChart>
          <Pie
            data={chartData}
            cx="50%"
            cy="45%"
            innerRadius={60}
            outerRadius={95}
            paddingAngle={3}
            dataKey="value"
          >
            {chartData.map((entry) => (
              <Cell
                key={entry.name}
                fill={CATEGORY_COLORS[entry.name] || '#94a3b8'}
                stroke="transparent"
              />
            ))}
          </Pie>
          <Tooltip content={<CustomTooltip />} />
          <Legend
            iconType="circle"
            iconSize={8}
            wrapperStyle={{ fontSize: '0.75rem', paddingTop: 8 }}
            formatter={(value) => (
              <span style={{ color: 'var(--text-secondary)' }}>{value}</span>
            )}
          />
        </PieChart>
      </ResponsiveContainer>
    </div>
  );
};

export default ExpensePieChart;
