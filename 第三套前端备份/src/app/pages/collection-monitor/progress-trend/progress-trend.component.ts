import { AfterViewInit, ChangeDetectionStrategy, ChangeDetectorRef, Component, ElementRef, OnDestroy, OnInit, ViewChild, computed, effect, inject } from '@angular/core';
import { finalize } from 'rxjs/operators';
import * as echarts from 'echarts';

import { CollectionMonitorService, ProgressTrendMetric, ProgressTrendResponse } from '@app/pages/collection-monitor/collection-monitor.service';
import { I18nService } from '@core/services/common/i18n.service';
import { CardTableWrapComponent } from '@shared/components/card-table-wrap/card-table-wrap.component';
import { PageHeaderType } from '@shared/components/page-header/page-header.component';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzEmptyModule } from 'ng-zorro-antd/empty';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzSpinModule } from 'ng-zorro-antd/spin';

@Component({
  selector: 'app-progress-trend',
  templateUrl: './progress-trend.component.html',
  styleUrl: './progress-trend.component.less',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, NzGridModule, NzEmptyModule, NzSpinModule, CardTableWrapComponent]
})
export class ProgressTrendComponent implements OnInit, AfterViewInit, OnDestroy {
  private i18nService = inject(I18nService);
  private cdr = inject(ChangeDetectorRef);
  private dataService = inject(CollectionMonitorService);
  private messageService = inject(NzMessageService);

  private ptpChartRef?: ElementRef<HTMLDivElement>;
  private paymentChartRef?: ElementRef<HTMLDivElement>;

  @ViewChild('ptpChartRef')
  private set ptpChartContainer(value: ElementRef<HTMLDivElement> | undefined) {
    this.ptpChartRef = value;
    if (value) {
      this.scheduleRenderCharts();
    }
  }

  @ViewChild('paymentChartRef')
  private set paymentChartContainer(value: ElementRef<HTMLDivElement> | undefined) {
    this.paymentChartRef = value;
    if (value) {
      this.scheduleRenderCharts();
    }
  }

  pageHeaderInfo = computed<Partial<PageHeaderType>>(() => ({
    title: this.i18nService.translate('实时催收趋势'),
    breadcrumb: [this.i18nService.translate('催收监控'), this.i18nService.translate('实时催收趋势')]
  }));

  ptpChartTitle = computed(() => this.i18nService.translate('承诺还款金额趋势'));
  paymentChartTitle = computed(() => this.i18nService.translate('实收金额趋势'));
  emptyText = computed(() => this.i18nService.translate('暂无趋势数据'));

  loading = false;
  trendData: ProgressTrendResponse | null = null;

  private viewReady = false;
  private ptpChart?: echarts.ECharts;
  private paymentChart?: echarts.ECharts;
  private renderFrameId: number | null = null;
  private resizeHandler = () => {
    this.ptpChart?.resize();
    this.paymentChart?.resize();
  };

  constructor() {
    effect(() => {
      this.i18nService.locale();
      if (this.viewReady && this.trendData) {
        this.scheduleRenderCharts();
      }
    });
  }

  ngOnInit(): void {
    this.loadTrend();
  }

  ngAfterViewInit(): void {
    this.viewReady = true;
    this.initCharts();
    this.renderCharts();
    window.addEventListener('resize', this.resizeHandler);
  }

  ngOnDestroy(): void {
    window.removeEventListener('resize', this.resizeHandler);
    if (this.renderFrameId !== null) {
      cancelAnimationFrame(this.renderFrameId);
    }
    this.ptpChart?.dispose();
    this.paymentChart?.dispose();
  }

  hasChartData(metric: ProgressTrendMetric | null | undefined): boolean {
    if (!metric) {
      return false;
    }

    return [...metric.current, ...metric.previous].some(value => Number(value ?? 0) !== 0);
  }

  private loadTrend(): void {
    this.loading = true;
    this.cdr.markForCheck();

    this.dataService
      .getProgressTrend()
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.markForCheck();
          this.scheduleRenderCharts();
        })
      )
      .subscribe({
        next: response => {
          this.trendData = response;
          this.cdr.detectChanges();
          this.scheduleRenderCharts();
        },
        error: error => {
          this.trendData = null;
          this.messageService.error(this.i18nService.translate('加载实时催收趋势失败'));
          console.error('Load progress trend error:', error);
        }
      });
  }

  private initCharts(): void {
    if (this.ptpChartRef && !this.ptpChart) {
      this.ptpChart = echarts.init(this.ptpChartRef.nativeElement);
    }

    if (this.paymentChartRef && !this.paymentChart) {
      this.paymentChart = echarts.init(this.paymentChartRef.nativeElement);
    }
  }

  private scheduleRenderCharts(): void {
    if (this.renderFrameId !== null) {
      cancelAnimationFrame(this.renderFrameId);
    }

    this.renderFrameId = requestAnimationFrame(() => {
      this.renderFrameId = null;
      this.renderCharts();
    });
  }

  private renderCharts(): void {
    if (!this.viewReady) {
      return;
    }

    this.initCharts();

    if (!this.trendData) {
      return;
    }

    if (this.ptpChart && this.hasChartData(this.trendData.ptpAmountTrend)) {
      this.ptpChart.setOption(this.createLineChartOption(this.trendData.ptpAmountTrend, this.ptpChartTitle()), true);
      this.ptpChart.resize();
    }

    if (this.paymentChart && this.hasChartData(this.trendData.paymentAmountTrend)) {
      this.paymentChart.setOption(this.createLineChartOption(this.trendData.paymentAmountTrend, this.paymentChartTitle()), true);
      this.paymentChart.resize();
    }
  }

  private createLineChartOption(metric: ProgressTrendMetric, chartTitle: string): echarts.EChartsOption {
    const currentLegend = `${this.i18nService.translate('当日')} (${this.trendData?.bizDate ?? ''})`;
    const previousLegend = `${this.i18nService.translate('前一营业日')} (${this.trendData?.previousBizDate ?? ''})`;

    return {
      color: ['#0f766e', '#f59e0b'],
      title: {
        text: chartTitle,
        left: 16,
        top: 12,
        textStyle: {
          fontSize: 14,
          fontWeight: 600,
          color: '#1f2937'
        }
      },
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        top: 12,
        right: 16,
        data: [currentLegend, previousLegend]
      },
      grid: {
        left: 24,
        right: 24,
        top: 72,
        bottom: 24,
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: this.trendData?.timeAxis ?? []
      },
      yAxis: {
        type: 'value',
        splitLine: {
          lineStyle: {
            color: '#e5e7eb'
          }
        }
      },
      series: [
        {
          name: currentLegend,
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          data: metric.current
        },
        {
          name: previousLegend,
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 6,
          lineStyle: {
            type: 'dashed'
          },
          data: metric.previous
        }
      ]
    };
  }
}