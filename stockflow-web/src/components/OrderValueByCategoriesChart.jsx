import * as React from 'react';
import Card from '@mui/material/Card';
import CardContent from '@mui/material/CardContent';
import Typography from '@mui/material/Typography';
import Stack from '@mui/material/Stack';
import { BarChart } from '@mui/x-charts/BarChart';
import { useTheme } from '@mui/material/styles';
import dayjs from 'dayjs';
import { fetchOrderValues } from '../data/dashboard_server';

export default function OrderValueByCategoriesChart() {
  const theme = useTheme();
  const [months, setMonths] = React.useState([]);
  const [series, setSeries] = React.useState([]);
  const [total, setTotal] = React.useState(0);

  const refYearMonth = React.useRef({ y: dayjs().year(), m: dayjs().month() + 1 });

  const colorPalette = React.useMemo(() => [
    theme.palette.primary.light,
    theme.palette.primary.main,
    theme.palette.primary.dark,
  ], [theme.palette.primary.light, theme.palette.primary.main, theme.palette.primary.dark]);

  const rebuildSeries = React.useCallback((resp) => {
    const monthList = resp?.months || [];
    const byCat = resp?.seriesByCategory || {};
    
    // Format months for display (e.g., "2025-05" -> "May 2025")
    const formattedMonths = monthList.map(month => {
      const [year, monthNum] = month.split('-');
      const date = new Date(parseInt(year), parseInt(monthNum) - 1);
      return date.toLocaleDateString('en-US', { month: 'short', year: 'numeric' });
    });
    setMonths(formattedMonths);
    
    // Build series for each category
    const sers = Object.entries(byCat).map(([cat, values], index) => ({
      id: cat,
      label: cat,
      data: values,
      stack: 'A',
      color: colorPalette[index % colorPalette.length],
    }));
    setSeries(sers);
    
    // Calculate total value across all categories and months
    const t = Object.values(byCat).reduce((sum, arr) => 
      sum + arr.reduce((a, b) => a + b, 0), 0
    );
    setTotal(t);
  }, [colorPalette]);

  const fetchData = React.useCallback(async () => {
    const y = refYearMonth.current.y;
    const m = refYearMonth.current.m;
    const tenantId = sessionStorage.getItem('stockflow_tenant_id');
    console.log('[OrderValueChart] Fetching data for:', { year: y, month: m, tenantId });
    
    if (!tenantId) {
      setSeries([]);
      setTotal(0);
      return;
    }
    
    try {
      const resp = await fetchOrderValues({ year: y, month: m });
      console.log('[OrderValueChart] Received response:', resp);
      rebuildSeries(resp);
    } catch (error) {
      console.error('Failed to fetch order values:', error);
      setSeries([]);
      setTotal(0);
    }
  }, [rebuildSeries]);

  React.useEffect(() => {
    fetchData();
  }, [fetchData]);

  React.useEffect(() => {
    const onMonthChange = (e) => {
      const y = Number(e.detail?.year);
      const m = Number(e.detail?.month);
      if (!y || !m) return;
      refYearMonth.current = { y, m };
      fetchData();
    };
    window.addEventListener('dashboard:month-change', onMonthChange);
    return () => window.removeEventListener('dashboard:month-change', onMonthChange);
  }, [fetchData]);

  // Clear and refetch on user/tenant change
  React.useEffect(() => {
    const onAuthChange = () => {
      const t = sessionStorage.getItem('stockflow_tenant_id');
      if (!t) { setSeries([]); setTotal(0); return; }
      fetchData();
    };
    window.addEventListener('tenant:change', onAuthChange);
    window.addEventListener('auth:change', onAuthChange);
    return () => {
      window.removeEventListener('tenant:change', onAuthChange);
      window.removeEventListener('auth:change', onAuthChange);
    };
  }, [fetchData]);

  // Fetch when tenant is selected the first time (initial page entry)
  React.useEffect(() => {
    const onTenantChange = () => {
      const y = refYearMonth.current.y;
      const m = refYearMonth.current.m;
      const tenantId = sessionStorage.getItem('stockflow_tenant_id');
      if (!tenantId) return;
      fetchData();
    };
    window.addEventListener('tenant:change', onTenantChange);
    return () => window.removeEventListener('tenant:change', onTenantChange);
  }, [fetchData]);

  return (
    <Card variant="outlined" sx={{ width: '100%' }}>
      <CardContent>
        <Typography component="h2" variant="subtitle2" gutterBottom>
          Order Value By Categories
        </Typography>
        <Stack sx={{ justifyContent: 'space-between' }}>
          <Stack direction="row" sx={{ alignContent: { xs: 'center', sm: 'flex-start' }, alignItems: 'center', gap: 1 }}>
            <Typography variant="h4" component="p">
              ${total.toLocaleString(undefined, { minimumFractionDigits: 0, maximumFractionDigits: 0 })}
            </Typography>
          </Stack>
          <Typography variant="caption" sx={{ color: 'text.secondary' }}>
            Order value for the last 6 months
          </Typography>
        </Stack>
        <BarChart
          borderRadius={8}
          colors={colorPalette}
          xAxis={[{
            scaleType: 'band',
            categoryGapRatio: 0.5,
            data: months,
            height: 24,
          }]}
          yAxis={[{ width: 50 }]}
          series={series}
          height={250}
          margin={{ left: 0, right: 0, top: 20, bottom: 0 }}
          grid={{ horizontal: true }}
          hideLegend
        />
      </CardContent>
    </Card>
  );
}