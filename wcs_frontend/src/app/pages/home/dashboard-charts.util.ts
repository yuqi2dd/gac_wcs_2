import * as echarts from 'echarts/core';
import { BarChart, PieChart, LineChart } from 'echarts/charts';
import {
  GridComponent,
  TooltipComponent,
  LegendComponent,
  TitleComponent
} from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import type { EChartsOption } from 'echarts';

echarts.use([
  BarChart,
  PieChart,
  LineChart,
  GridComponent,
  TooltipComponent,
  LegendComponent,
  TitleComponent,
  CanvasRenderer
]);

export { echarts };

// ─── Color palette (consistent across all charts) ───────────
const PALETTE = [
  '#5470c6', '#91cc75', '#fac858', '#ee6666', '#73c0de',
  '#3ba272', '#fc8452', '#9a60b4', '#ea7ccc', '#6e7074'
];

const COLLECTOR_COLORS: Record<string, string> = {};
let colorIndex = 0;

export function getCollectorColor(collectorId: string): string {
  if (!COLLECTOR_COLORS[collectorId]) {
    COLLECTOR_COLORS[collectorId] = PALETTE[colorIndex % PALETTE.length];
    colorIndex++;
  }
  return COLLECTOR_COLORS[collectorId];
}

/** Reset color assignments (useful for unit tests or data refresh) */
export function resetCollectorColors(): void {
  for (const key of Object.keys(COLLECTOR_COLORS)) {
    delete COLLECTOR_COLORS[key];
  }
  colorIndex = 0;
}

// ─── Account status fixed colors ────────────────────────────
export const STATUS_COLORS = {
  contacted: '#5470c6',
  uncontacted: '#91cc75',
  ptp: '#fac858',
  noAction: '#ee6666'
};

// ─── Bar chart builders ─────────────────────────────────────

/** Build a grouped bar chart for collected amount (MTD + Daily Avg per collector) */
export function buildCollectedAmountBarOptions(
  names: string[],
  mtdValues: number[],
  dailyAvgValues: number[],
  mtdLabel: string,
  dailyAvgLabel: string,
  title: string
): EChartsOption {
  return {
    title: { text: title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
    xAxis: { type: 'category', data: names, axisLabel: { rotate: 30, fontSize: 11 } },
    yAxis: { type: 'value' },
    series: [
      {
        name: mtdLabel,
        type: 'bar',
        data: mtdValues.map((v, i) => ({ value: v, itemStyle: { color: getCollectorColor(names[i]) } }))
      },
      {
        name: dailyAvgLabel,
        type: 'bar',
        data: dailyAvgValues.map((v, i) => ({ value: v, itemStyle: { color: getCollectorColor(names[i]), opacity: 0.6 } }))
      }
    ]
  };
}

/** Build a bar chart for performance metrics (totalCalls / dailyCalls / contacted) */
export function buildPerformanceBarOptions(
  names: string[],
  values: number[],
  title: string,
  colorIds?: string[]
): EChartsOption {
  const colors = colorIds
    ? values.map((_, i) => getCollectorColor(colorIds[i]))
    : values.map((_, i) => getCollectorColor(names[i]));
  return {
    title: { text: title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '8%', containLabel: true },
    xAxis: { type: 'category', data: names, axisLabel: { rotate: 30, fontSize: 11 } },
    yAxis: { type: 'value' },
    series: [
      {
        type: 'bar',
        data: values.map((v, i) => ({ value: v, itemStyle: { color: colors[i] } }))
      }
    ]
  };
}

/** Build a bar+line chart for contact rate */
export function buildContactRateOptions(
  names: string[],
  contactedValues: number[],
  rateValues: number[],
  contactedLabel: string,
  rateLabel: string,
  title: string,
  colorIds?: string[]
): EChartsOption {
  const colors = colorIds
    ? contactedValues.map((_, i) => getCollectorColor(colorIds[i]))
    : contactedValues.map((_, i) => getCollectorColor(names[i]));
  return {
    title: { text: title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'axis' },
    legend: { bottom: 0 },
    grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
    xAxis: { type: 'category', data: names, axisLabel: { rotate: 30, fontSize: 11 } },
    yAxis: [
      { type: 'value', name: contactedLabel },
      { type: 'value', name: rateLabel, axisLabel: { formatter: '{value}%' }, max: 100 }
    ],
    series: [
      {
        name: contactedLabel,
        type: 'bar',
        data: contactedValues.map((v, i) => ({ value: v, itemStyle: { color: colors[i] } }))
      },
      {
        name: rateLabel,
        type: 'line',
        yAxisIndex: 1,
        data: rateValues.map(v => +(v * 100).toFixed(1)),
        lineStyle: { color: '#ee6666' },
        itemStyle: { color: '#ee6666' }
      }
    ]
  };
}

// ─── Pie chart builders ─────────────────────────────────────

export interface PieDataItem {
  name: string;
  value: number;
  id?: string; // collectorId for color lookup
}

/** Build a pie chart */
export function buildPieOptions(
  data: PieDataItem[],
  title: string,
  useCollectorColor = true
): EChartsOption {
  return {
    title: { text: title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: { bottom: 0, type: 'scroll' },
    series: [
      {
        type: 'pie',
        radius: ['35%', '60%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, formatter: '{b}\n{d}%' },
        data: data.map(d => ({
          name: d.name,
          value: d.value,
          itemStyle: useCollectorColor && d.id ? { color: getCollectorColor(d.id) } : undefined
        }))
      }
    ]
  };
}

/** Build account status pie chart with fixed status colors */
export function buildAccountStatusPieOptions(
  data: { name: string; value: number; colorKey: keyof typeof STATUS_COLORS }[],
  title: string
): EChartsOption {
  return {
    title: { text: title, left: 'center', textStyle: { fontSize: 14 } },
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['35%', '60%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, formatter: '{b}\n{d}%' },
        data: data.map(d => ({
          name: d.name,
          value: d.value,
          itemStyle: { color: STATUS_COLORS[d.colorKey] }
        }))
      }
    ]
  };
}
