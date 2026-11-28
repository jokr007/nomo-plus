import React, { useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip
} from 'recharts';

const rootsMap = new WeakMap();

function formatCompact(value) {
  const n = Number(value || 0);
  if (n >= 1_000_000) return `${(n / 1_000_000).toFixed(1)}M`;
  if (n >= 1_000) return `${(n / 1_000).toFixed(1)}K`;
  return n.toLocaleString('en-US');
}

function CustomTooltip({ active, payload, label, isDark }) {
  if (!active || !payload || payload.length === 0) return null;

  const bg = isDark ? 'rgba(19, 28, 49, 0.96)' : 'rgba(255, 255, 255, 0.98)';
  const border = isDark ? 'rgba(148, 163, 184, 0.28)' : 'rgba(15, 23, 42, 0.14)';
  const text = isDark ? '#F8FAFC' : '#0F172A';
  const muted = isDark ? '#94A3B8' : '#475569';

  return (
    <div
      style={{
        background: bg,
        border: `1px solid ${border}`,
        borderRadius: 14,
        padding: '10px 14px',
        boxShadow: '0 12px 28px rgba(2, 6, 23, 0.35)',
        direction: 'rtl',
        textAlign: 'right',
        minWidth: 165
      }}
    >
      <div style={{ fontWeight: 800, color: text, marginBottom: 6, fontSize: 13 }}>{label}</div>
      {payload.map((entry) => (
        <div
          key={entry.dataKey}
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            gap: 14,
            fontSize: 12,
            marginTop: 3
          }}
        >
          <span style={{ display: 'inline-flex', alignItems: 'center', gap: 6, color: muted }}>
            <span
              style={{
                width: 8,
                height: 8,
                borderRadius: '50%',
                background: entry.color,
                display: 'inline-block'
              }}
            />
            {entry.name}
          </span>
          <strong style={{ color: text }}>{Number(entry.value || 0).toLocaleString('en-US')}</strong>
        </div>
      ))}
    </div>
  );
}

function PerformanceOverviewChart({
  seriesData,
  timeframe,
  onTimeframeChange,
  platformLabel,
  isDark
}) {
  const [chartType, setChartType] = useState('area');
  const [visibleSeries, setVisibleSeries] = useState({
    views: true,
    engagement: true,
    followers: true
  });

  const gridStroke = isDark ? 'rgba(148, 163, 184, 0.14)' : 'rgba(15, 23, 42, 0.09)';
  const axisTickColor = isDark ? '#94A3B8' : '#475569';
  const surfaceHigh = isDark ? '#1C2842' : '#F1F5F9';
  const borderCol = isDark ? 'rgba(148, 163, 184, 0.22)' : 'rgba(15, 23, 42, 0.12)';
  const textCol = isDark ? '#F8FAFC' : '#0F172A';

  const seriesMeta = [
    { key: 'views', name: 'المشاهدات', color: '#FF3E6C' },
    { key: 'engagement', name: 'التفاعلات واللايكات', color: '#00E5FF' },
    { key: 'followers', name: 'المتابعون الجدد', color: '#FFB703' }
  ];

  const toggleSeries = (key) => {
    setVisibleSeries((prev) => {
      const next = { ...prev, [key]: !prev[key] };
      // Ensure at least one series stays visible
      if (!next.views && !next.engagement && !next.followers) return prev;
      return next;
    });
  };

  const timeframes = [
    { id: '7D', label: '7 أيام' },
    { id: '30D', label: '30 يوماً' },
    { id: '90D', label: '3 أشهر' }
  ];

  const { points, summary } = seriesData;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
      {/* Header & Controls */}
      <div
        style={{
          display: 'flex',
          alignItems: 'flex-start',
          justifyContent: 'space-between',
          gap: 12,
          flexWrap: 'wrap'
        }}
      >
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
            <h2 style={{ margin: 0, fontSize: '1.12rem', fontWeight: 800, color: textCol }}>
              📈 نظرة عامة على الأداء ونمو التفاعل
            </h2>
            <span
              style={{
                fontSize: '0.76rem',
                fontWeight: 700,
                padding: '3px 10px',
                borderRadius: 999,
                background: 'rgba(16, 185, 129, 0.16)',
                color: '#10B981',
                border: '1px solid rgba(16, 185, 129, 0.35)'
              }}
            >
              +{summary.viewsDeltaPct}% نمو المشاهدات
            </span>
          </div>
          <p style={{ margin: '4px 0 0', fontSize: '0.82rem', color: axisTickColor }}>
            تطور المشاهدات والتفاعلات والمتابعين عبر الزمن ({platformLabel})
          </p>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
          {/* Timeframe Switcher */}
          <div
            role="group"
            aria-label="الفترة الزمنية للرسم البياني"
            style={{
              display: 'inline-flex',
              background: surfaceHigh,
              border: `1px solid ${borderCol}`,
              borderRadius: 12,
              padding: 3,
              gap: 3
            }}
          >
            {timeframes.map((tf) => {
              const active = timeframe === tf.id;
              return (
                <button
                  key={tf.id}
                  type="button"
                  onClick={() => onTimeframeChange(tf.id)}
                  aria-pressed={active}
                  style={{
                    border: 'none',
                    borderRadius: 9,
                    padding: '6px 11px',
                    fontSize: '0.8rem',
                    fontWeight: 700,
                    cursor: 'pointer',
                    background: active ? '#FF3E6C' : 'transparent',
                    color: active ? '#FFFFFF' : axisTickColor
                  }}
                >
                  {tf.label}
                </button>
              );
            })}
          </div>

          {/* Chart Type Switcher */}
          <div
            role="group"
            aria-label="نوع الرسم البياني"
            style={{
              display: 'inline-flex',
              background: surfaceHigh,
              border: `1px solid ${borderCol}`,
              borderRadius: 12,
              padding: 3,
              gap: 3
            }}
          >
            <button
              type="button"
              onClick={() => setChartType('area')}
              aria-pressed={chartType === 'area'}
              style={{
                border: 'none',
                borderRadius: 9,
                padding: '6px 10px',
                fontSize: '0.78rem',
                fontWeight: 700,
                cursor: 'pointer',
                background: chartType === 'area' ? '#00E5FF' : 'transparent',
                color: chartType === 'area' ? '#002026' : axisTickColor
              }}
            >
              مساحي
            </button>
            <button
              type="button"
              onClick={() => setChartType('bar')}
              aria-pressed={chartType === 'bar'}
              style={{
                border: 'none',
                borderRadius: 9,
                padding: '6px 10px',
                fontSize: '0.78rem',
                fontWeight: 700,
                cursor: 'pointer',
                background: chartType === 'bar' ? '#00E5FF' : 'transparent',
                color: chartType === 'bar' ? '#002026' : axisTickColor
              }}
            >
              أعمدة
            </button>
          </div>
        </div>
      </div>

      {/* Series Filter Pills & Period Totals */}
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          gap: 10,
          flexWrap: 'wrap'
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
          {seriesMeta.map((s) => {
            const on = visibleSeries[s.key];
            return (
              <button
                key={s.key}
                type="button"
                onClick={() => toggleSeries(s.key)}
                aria-pressed={on}
                style={{
                  display: 'inline-flex',
                  alignItems: 'center',
                  gap: 6,
                  padding: '5px 11px',
                  borderRadius: 999,
                  fontSize: '0.78rem',
                  fontWeight: 700,
                  cursor: 'pointer',
                  border: `1px solid ${on ? s.color : borderCol}`,
                  background: on ? `${s.color}22` : surfaceHigh,
                  color: on ? textCol : axisTickColor,
                  opacity: on ? 1 : 0.6
                }}
              >
                <span
                  style={{
                    width: 8,
                    height: 8,
                    borderRadius: '50%',
                    background: s.color,
                    display: 'inline-block'
                  }}
                />
                <span>{s.name}</span>
              </button>
            );
          })}
        </div>

        <div style={{ display: 'flex', gap: 14, fontSize: '0.8rem', color: axisTickColor, flexWrap: 'wrap' }}>
          <span>
            إجمالي الفترة:{' '}
            <strong style={{ color: '#FF3E6C' }}>{formatCompact(summary.totalViews)} مشاهدة</strong>
          </span>
          <span>
            تفاعلات:{' '}
            <strong style={{ color: '#00E5FF' }}>{formatCompact(summary.totalEngagement)}</strong>
          </span>
          <span>
            متابعون:{' '}
            <strong style={{ color: '#FFB703' }}>+{formatCompact(summary.totalFollowers)}</strong>
          </span>
        </div>
      </div>

      {/* Recharts Canvas */}
      <div style={{ width: '100%', height: 270, minWidth: 0, direction: 'ltr' }} data-testid="recharts-container">
        <ResponsiveContainer width="100%" height={270} minWidth={0}>
          {chartType === 'area' ? (
            <AreaChart data={points} margin={{ top: 10, right: 16, left: 0, bottom: 0 }}>
              <defs>
                <linearGradient id="gradViews" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#FF3E6C" stopOpacity={0.42} />
                  <stop offset="95%" stopColor="#FF3E6C" stopOpacity={0.02} />
                </linearGradient>
                <linearGradient id="gradEngagement" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#00E5FF" stopOpacity={0.36} />
                  <stop offset="95%" stopColor="#00E5FF" stopOpacity={0.02} />
                </linearGradient>
                <linearGradient id="gradFollowers" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#FFB703" stopOpacity={0.36} />
                  <stop offset="95%" stopColor="#FFB703" stopOpacity={0.02} />
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke={gridStroke} vertical={false} />
              <XAxis
                dataKey="label"
                stroke={axisTickColor}
                tick={{ fill: axisTickColor, fontSize: 12 }}
                axisLine={false}
                tickLine={false}
              />
              <YAxis
                stroke={axisTickColor}
                tick={{ fill: axisTickColor, fontSize: 11 }}
                tickFormatter={formatCompact}
                axisLine={false}
                tickLine={false}
                width={52}
              />
              <Tooltip content={<CustomTooltip isDark={isDark} />} />
              {visibleSeries.views && (
                <Area
                  type="monotone"
                  dataKey="views"
                  name="المشاهدات"
                  stroke="#FF3E6C"
                  strokeWidth={2.5}
                  fillOpacity={1}
                  fill="url(#gradViews)"
                  activeDot={{ r: 5 }}
                />
              )}
              {visibleSeries.engagement && (
                <Area
                  type="monotone"
                  dataKey="engagement"
                  name="التفاعلات واللايكات"
                  stroke="#00E5FF"
                  strokeWidth={2.2}
                  fillOpacity={1}
                  fill="url(#gradEngagement)"
                  activeDot={{ r: 5 }}
                />
              )}
              {visibleSeries.followers && (
                <Area
                  type="monotone"
                  dataKey="followers"
                  name="المتابعون الجدد"
                  stroke="#FFB703"
                  strokeWidth={2.2}
                  fillOpacity={1}
                  fill="url(#gradFollowers)"
                  activeDot={{ r: 5 }}
                />
              )}
            </AreaChart>
          ) : (
            <BarChart data={points} margin={{ top: 10, right: 16, left: 0, bottom: 0 }}>
              <CartesianGrid strokeDasharray="3 3" stroke={gridStroke} vertical={false} />
              <XAxis
                dataKey="label"
                stroke={axisTickColor}
                tick={{ fill: axisTickColor, fontSize: 12 }}
                axisLine={false}
                tickLine={false}
              />
              <YAxis
                stroke={axisTickColor}
                tick={{ fill: axisTickColor, fontSize: 11 }}
                tickFormatter={formatCompact}
                axisLine={false}
                tickLine={false}
                width={52}
              />
              <Tooltip content={<CustomTooltip isDark={isDark} />} />
              {visibleSeries.views && (
                <Bar dataKey="views" name="المشاهدات" fill="#FF3E6C" radius={[6, 6, 0, 0]} />
              )}
              {visibleSeries.engagement && (
                <Bar dataKey="engagement" name="التفاعلات واللايكات" fill="#00E5FF" radius={[6, 6, 0, 0]} />
              )}
              {visibleSeries.followers && (
                <Bar dataKey="followers" name="المتابعون الجدد" fill="#FFB703" radius={[6, 6, 0, 0]} />
              )}
            </BarChart>
          )}
        </ResponsiveContainer>
      </div>
    </div>
  );
}

window.NomoChartWidget = {
  mountPerformanceChart(container, props) {
    if (!container) return;
    let root = rootsMap.get(container);
    if (!root) {
      root = createRoot(container);
      rootsMap.set(container, root);
    }
    root.render(<PerformanceOverviewChart {...props} />);
  },
  unmountPerformanceChart(container) {
    if (!container) return;
    const root = rootsMap.get(container);
    if (root) {
      root.unmount();
      rootsMap.delete(container);
    }
  }
};
