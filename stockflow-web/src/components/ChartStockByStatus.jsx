import * as React from 'react';
import PropTypes from 'prop-types';
import { PieChart } from '@mui/x-charts/PieChart';
import { useDrawingArea } from '@mui/x-charts/hooks';
import { styled } from '@mui/material/styles';
import Typography from '@mui/material/Typography';
import Card from '@mui/material/Card';
import CardContent from '@mui/material/CardContent';
import Box from '@mui/material/Box';
import Stack from '@mui/material/Stack';
import LinearProgress, { linearProgressClasses } from '@mui/material/LinearProgress';
import { fetchStockStatus } from '../data/dashboard_server';


// Default data - will be replaced by real data
const defaultData = [
  { label: 'Adequate', value: 0 },
  { label: 'Normal', value: 0 },
  { label: 'Shortage', value: 0 },
];

const defaultStatus = [
  {
    name: 'Adequate',
    value: 0,
    color: 'hsl(146 45% 38%)'
  },
  {
    name: 'Normal',
    value: 0,
    color: 'hsl(38 90% 52%)'
  },
  {
    name: 'Shortage',
    value: 0,
    color: 'hsl(4 70% 48%)'
  }
];

const StyledText = styled('text', {
  shouldForwardProp: (prop) => prop !== 'variant',
})(({ theme }) => ({
  textAnchor: 'middle',
  dominantBaseline: 'central',
  fill: (theme.vars || theme).palette.text.secondary,
  variants: [
    {
      props: {
        variant: 'primary',
      },
      style: {
        fontSize: theme.typography.h5.fontSize,
      },
    },
    {
      props: ({ variant }) => variant !== 'primary',
      style: {
        fontSize: theme.typography.body2.fontSize,
      },
    },
    {
      props: {
        variant: 'primary',
      },
      style: {
        fontWeight: theme.typography.h5.fontWeight,
      },
    },
    {
      props: ({ variant }) => variant !== 'primary',
      style: {
        fontWeight: theme.typography.body2.fontWeight,
      },
    },
  ],
}));

function PieCenterLabel({ primaryText, secondaryText }) {
  const { width, height, left, top } = useDrawingArea();
  const primaryY = top + height / 2 - 10;
  const secondaryY = primaryY + 24;

  return (
    <React.Fragment>
      <StyledText variant="primary" x={left + width / 2} y={primaryY}>
        {primaryText}
      </StyledText>
      <StyledText variant="secondary" x={left + width / 2} y={secondaryY}>
        {secondaryText}
      </StyledText>
    </React.Fragment>
  );
}

PieCenterLabel.propTypes = {
  primaryText: PropTypes.string.isRequired,
  secondaryText: PropTypes.string.isRequired,
};

const colors = [
  'hsl(146 45% 38%)',
  'hsl(38 90% 52%)',
  'hsl(4 70% 48%)',
];

export default function ChartStockByStatus() {
  const [data, setData] = React.useState(defaultData);
  const [status, setStatus] = React.useState(defaultStatus);
  const [total, setTotal] = React.useState(0);

  const fetchData = React.useCallback(async () => {
    const tenantId = sessionStorage.getItem('stockflow_tenant_id');
    if (!tenantId) {
      setData(defaultData);
      setStatus(defaultStatus);
      setTotal(0);
      return;
    }
    
    try {
      const resp = await fetchStockStatus();
      console.log('[ChartStockByStatus] Received response:', resp);
      
      const statusCounts = resp?.statusCounts || {};
      const totalCount = Object.values(statusCounts).reduce((sum, count) => sum + count, 0);
      
      // Update pie chart data
      const pieData = [
        { label: 'Adequate', value: statusCounts.adequate || 0 },
        { label: 'Normal', value: statusCounts.normal || 0 },
        { label: 'Shortage', value: statusCounts.shortage || 0 },
      ];
      setData(pieData);
      
      // Update status bars
      const statusData = [
        {
          name: 'Adequate',
          value: totalCount > 0 ? Math.round(((statusCounts.adequate || 0) / totalCount) * 100) : 0,
          color: 'hsl(146 45% 38%)'
        },
        {
          name: 'Normal',
          value: totalCount > 0 ? Math.round(((statusCounts.normal || 0) / totalCount) * 100) : 0,
          color: 'hsl(38 90% 52%)'
        },
        {
          name: 'Shortage',
          value: totalCount > 0 ? Math.round(((statusCounts.shortage || 0) / totalCount) * 100) : 0,
          color: 'hsl(4 70% 48%)'
        }
      ];
      setStatus(statusData);
      setTotal(totalCount);
    } catch (error) {
      console.error('Failed to fetch stock status:', error);
      setData(defaultData);
      setStatus(defaultStatus);
      setTotal(0);
    }
  }, []);

  React.useEffect(() => {
    fetchData();
  }, [fetchData]);

  React.useEffect(() => {
    const onAuthChange = () => {
      fetchData();
    };
    window.addEventListener('tenant:change', onAuthChange);
    window.addEventListener('auth:change', onAuthChange);
    return () => {
      window.removeEventListener('tenant:change', onAuthChange);
      window.removeEventListener('auth:change', onAuthChange);
    };
  }, [fetchData]);

  return (
    <Card
      variant="outlined"
      sx={{ display: 'flex', flexDirection: 'column', gap: '8px', flexGrow: 1 }}
    >
      <CardContent>
        <Typography component="h2" variant="subtitle2">
          Stock by status
        </Typography>
        <Box sx={{ display: 'flex', alignItems: 'center' }}>
          <PieChart
            colors={colors}
            margin={{
              left: 80,
              right: 80,
              top: 80,
              bottom: 80,
            }}
            series={[
              {
                data,
                innerRadius: 75,
                outerRadius: 100,
                paddingAngle: 0,
                highlightScope: { fade: 'global', highlight: 'item' },
              },
            ]}
            height={260}
            width={260}
            hideLegend
          >
            <PieCenterLabel primaryText={total.toString()} secondaryText="Total" />
          </PieChart>
        </Box>
        {status.map((statusItem, index) => (
          <Stack
            key={index}
            direction="row"
            sx={{ alignItems: 'center', gap: 2, pb: 2 }}
          >
            <Stack sx={{ gap: 1, flexGrow: 1 }}>
              <Stack
                direction="row"
                sx={{
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  gap: 2,
                }}
              >
                <Typography variant="body2" sx={{ fontWeight: '500' }}>
                  {statusItem.name}
                </Typography>
                <Typography variant="body2" sx={{ color: 'text.secondary' }}>
                  {statusItem.value}%
                </Typography>
              </Stack>
              <LinearProgress
                variant="determinate"
                aria-label="Stock status distribution"
                value={statusItem.value}
                sx={{
                  [`& .${linearProgressClasses.bar}`]: {
                    backgroundColor: statusItem.color,
                  },
                }}
              />
            </Stack>
          </Stack>
        ))}
      </CardContent>
    </Card>
  );
}
