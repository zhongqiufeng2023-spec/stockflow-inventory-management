import * as React from 'react';
import PropTypes from 'prop-types';
import { useTheme } from '@mui/material/styles';
import Card from '@mui/material/Card';
import CardContent from '@mui/material/CardContent';
import Typography from '@mui/material/Typography';
import Stack from '@mui/material/Stack';
import { LineChart } from '@mui/x-charts/LineChart';
import dayjs from 'dayjs';
import { fetchOrdersSeries } from '../data/dashboard_server';

function AreaGradient({ color, id }) {
  return (
    <defs>
      <linearGradient id={id} x1="50%" y1="0%" x2="50%" y2="100%">
        <stop offset="0%" stopColor={color} stopOpacity={0.5} />
        <stop offset="100%" stopColor={color} stopOpacity={0} />
      </linearGradient>
    </defs>
  );
}

AreaGradient.propTypes = {
  color: PropTypes.string.isRequired,
  id: PropTypes.string.isRequired,
};

function getDaysInMonth(month, year) {
  const date = new Date(year, month, 0);
  const monthName = date.toLocaleDateString('en-US', {
    month: 'short',
  });
  const daysInMonth = date.getDate();
  const days = [];
  let i = 1;
  while (days.length < daysInMonth) {
    days.push(`${monthName} ${i}`);
    i += 1;
  }
  return days;
}

export default function OrderAmountByCategoriesChart() {
  const theme = useTheme();
  const [xDays, setXDays] = React.useState(() => getDaysInMonth(dayjs().month() + 1, dayjs().year()));
  const [series, setSeries] = React.useState([]);
  const [total, setTotal] = React.useState(0);

  const refYearMonth = React.useRef({ y: dayjs().year(), m: dayjs().month() + 1 });

  const rebuildSeries = React.useCallback((resp) => {
    const days = resp?.days || [];
    const byCat = resp?.seriesByCategory || {};
    setXDays(days.map(d => {
      const dt = new Date(refYearMonth.current.y, refYearMonth.current.m - 1, Number(d));
      return dt.toLocaleDateString('en-US', { month: 'short', day: 'numeric' });
    }));
    const sers = Object.entries(byCat).map(([cat, arr]) => ({ id: cat, label: cat, showMark: false, curve: 'linear', stack: 'total', area: true, stackOrder: 'ascending', data: arr }));
    setSeries(sers);
    const t = Object.values(byCat).reduce((sum, arr) => sum + arr.reduce((a, b) => a + b, 0), 0);
    setTotal(t);
  }, []);

  React.useEffect(() => {
    const y = refYearMonth.current.y;
    const m = refYearMonth.current.m;
    const tenantId = sessionStorage.getItem('stockflow_tenant_id');
    if (!tenantId) return;
    setSeries([]); setTotal(0); // clear stale data on mount
    fetchOrdersSeries({ year: y, month: m }).then(rebuildSeries).catch(() => {});
  }, [rebuildSeries]);

  React.useEffect(() => {
    const onMonthChange = (e) => {
      const y = Number(e.detail?.year);
      const m = Number(e.detail?.month);
      if (!y || !m) return;
      refYearMonth.current = { y, m };
      setSeries([]); setTotal(0);
      fetchOrdersSeries({ year: y, month: m }).then(rebuildSeries).catch(() => {});
    };
    window.addEventListener('dashboard:month-change', onMonthChange);
    return () => window.removeEventListener('dashboard:month-change', onMonthChange);
  }, [rebuildSeries]);

  // Clear and refetch on user/tenant change
  React.useEffect(() => {
    const onAuthChange = () => {
      const t = sessionStorage.getItem('stockflow_tenant_id');
      if (!t) { setSeries([]); setTotal(0); return; }
      const y = refYearMonth.current.y;
      const m = refYearMonth.current.m;
      setSeries([]); setTotal(0);
      fetchOrdersSeries({ year: y, month: m }).then(rebuildSeries).catch(() => {});
    };
    window.addEventListener('tenant:change', onAuthChange);
    window.addEventListener('auth:change', onAuthChange);
    return () => {
      window.removeEventListener('tenant:change', onAuthChange);
      window.removeEventListener('auth:change', onAuthChange);
    };
  }, [rebuildSeries]);

  // Fetch when tenant is selected the first time (initial page entry)
  React.useEffect(() => {
    const onTenantChange = () => {
      const y = refYearMonth.current.y;
      const m = refYearMonth.current.m;
      const tenantId = sessionStorage.getItem('stockflow_tenant_id');
      if (!tenantId) return;
      fetchOrdersSeries({ year: y, month: m }).then(rebuildSeries).catch(() => {});
    };
    window.addEventListener('tenant:change', onTenantChange);
    return () => window.removeEventListener('tenant:change', onTenantChange);
  }, [rebuildSeries]);

  const colorPalette = [
    theme.palette.primary.light,
    theme.palette.primary.main,
    theme.palette.primary.dark,
  ];

  return (
    <Card variant="outlined" sx={{ width: '100%' }}>
      <CardContent>
        <Typography component="h2" variant="subtitle2" gutterBottom>
          Order Amount By Categories
        </Typography>
        <Stack sx={{ justifyContent: 'space-between' }}>
          <Stack direction="row" sx={{ alignContent: { xs: 'center', sm: 'flex-start' }, alignItems: 'center', gap: 1 }}>
            <Typography variant="h4" component="p">{total.toLocaleString()}</Typography>
          </Stack>
          <Typography variant="caption" sx={{ color: 'text.secondary' }}>Order amount per day in selected month</Typography>
        </Stack>
        <LineChart
          colors={colorPalette}
          xAxis={[{ scaleType: 'point', data: xDays, tickInterval: (index, i) => (i + 1) % 5 === 0, height: 24 }]}
          yAxis={[{ width: 50 }]}
          series={series}
          height={250}
          margin={{ left: 0, right: 20, top: 20, bottom: 0 }}
          grid={{ horizontal: true }}
          sx={{
            '& .MuiAreaElement-series-organic': {
              fill: "url('#organic')",
            },
            '& .MuiAreaElement-series-referral': {
              fill: "url('#referral')",
            },
            '& .MuiAreaElement-series-direct': {
              fill: "url('#direct')",
            },
          }}
          hideLegend
        >
          <AreaGradient color={theme.palette.primary.dark} id="organic" />
          <AreaGradient color={theme.palette.primary.main} id="referral" />
          <AreaGradient color={theme.palette.primary.light} id="direct" />
        </LineChart>
      </CardContent>
    </Card>
  );
}
