import React from 'react';

export const LoadingSpinner = ({ text = 'Loading...' }) => (
  <div className="loading-spinner">
    <div className="spinner" />
    <span>{text}</span>
  </div>
);

export const EmptyState = ({ icon, title, subtitle }) => (
  <div className="empty-state">
    {icon && <div style={{ fontSize: 48, opacity: 0.3 }}>{icon}</div>}
    <p style={{ fontWeight: 600, color: 'var(--text-secondary)' }}>{title}</p>
    {subtitle && <p>{subtitle}</p>}
  </div>
);
