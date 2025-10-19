import * as React from 'react';
import dayjs from 'dayjs';
import { useForkRef } from '@mui/material/utils';
import Button from '@mui/material/Button';
import CalendarTodayRoundedIcon from '@mui/icons-material/CalendarTodayRounded';
import { AdapterDayjs } from '@mui/x-date-pickers/AdapterDayjs';
import { LocalizationProvider } from '@mui/x-date-pickers/LocalizationProvider';
import { DatePicker } from '@mui/x-date-pickers/DatePicker';
import { sendDashboardDate } from '../data/dashboard_server';
import {
  useParsedFormat,
  usePickerContext,
  useSplitFieldProps,
} from '@mui/x-date-pickers';

function ButtonField(props) {
  const { forwardedProps } = useSplitFieldProps(props, 'date');
  const pickerContext = usePickerContext();
  const handleRef = useForkRef(pickerContext.triggerRef, pickerContext.rootRef);
  const parsedFormat = useParsedFormat();
  const valueStr =
    pickerContext.value == null
      ? parsedFormat
      : pickerContext.value.format(pickerContext.fieldFormat);

  return (
    <Button
      {...forwardedProps}
      variant="outlined"
      ref={handleRef}
      size="small"
      startIcon={<CalendarTodayRoundedIcon fontSize="small" />}
      sx={{ minWidth: 'fit-content' }}
      onClick={() => pickerContext.setOpen((prev) => !prev)}
    >
      {pickerContext.label ?? valueStr}
    </Button>
  );
}

export default function CustomDatePicker() {
  const [value, setValue] = React.useState(dayjs());
  const lastSentRef = React.useRef('');

  const pushIfMember = React.useCallback(async (d) => {
    try {
      // Assume authenticated; backend enforces MEMBER+ with @PreAuthorize
      const yr = d.year();
      const mo = d.month() + 1; // dayjs month is 0-based
      const key = `${yr}-${mo}`;
      if (key === lastSentRef.current) return;
      await sendDashboardDate({ year: yr, month: mo });
      window.dispatchEvent(new CustomEvent('dashboard:month-change', { detail: { year: yr, month: mo } }));
      lastSentRef.current = key;
    } catch (e) {
      // Silently ignore unauthorized/forbidden to avoid UX interruptions
    }
  }, []);

  return (
    <LocalizationProvider dateAdapter={AdapterDayjs}>
      <DatePicker
        value={value}
        label={value == null ? null : value.format('YYYY-MM')}
        onChange={(newValue) => {
          setValue(newValue);
          if (newValue && dayjs.isDayjs(newValue)) {
            void pushIfMember(newValue);
          }
        }}
        slots={{ field: ButtonField }}
        slotProps={{
          nextIconButton: { size: 'small' },
          previousIconButton: { size: 'small' },
        }}
        views={['year', 'month']}
        openTo="month"
        format="YYYY-MM"
      />
    </LocalizationProvider>
  );
}
