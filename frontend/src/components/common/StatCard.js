import React from 'react';
import { formatCurrency } from '../../utils/formatters';

const StatCard = ({ label, value, colorClass, icon, subtitle }) => {
  return (
    <div className={`stat-card ${colorClass}`}>
      {icon && <div className={`stat-icon ${colorClass}`}>{icon}</div>}
      <div className="stat-label">{label}</div>
      <div className={`stat-value ${colorClass}`}>{formatCurrency(value)}</div>
      {subtitle && (
        <div style={{ fontSize: '0.78rem', color: 'var(--text-muted)', marginTop: 6 }}>
          {subtitle}
        </div>
      )}
    </div>
  );
};

export default StatCard;
