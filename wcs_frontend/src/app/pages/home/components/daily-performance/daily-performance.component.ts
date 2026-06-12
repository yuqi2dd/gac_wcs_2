import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { NzGridModule } from 'ng-zorro-antd/grid';
import { NgxEchartsDirective, provideEchartsCore } from 'ngx-echarts';

import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { DailyPerformanceRsp } from '../../dashboard.service';
import { echarts, buildPerformanceBarOptions, buildContactRateOptions } from '../../dashboard-charts.util';

@Component({
  selector: 'app-daily-performance',
  templateUrl: './daily-performance.component.html',
  styleUrls: ['./daily-performance.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [provideEchartsCore({ echarts })],
  imports: [NzGridModule, NgxEchartsDirective, TranslatePipe]
})
export class DailyPerformanceComponent {
  data = input<DailyPerformanceRsp | null>(null);

  asOfDate = computed(() => this.data()?.asOfDate ?? '');

  /** Chart 1: Total Calls (MTD) per collector */
  totalCallsChartOptions = computed(() => {
    const d = this.data();
    if (!d || !d.collectors.length) return null;
    const names = d.collectors.map(c => c.collectorName);
    const values = d.collectors.map(c => c.totalCalls);
    const ids = d.collectors.map(c => c.collectorId);
    return buildPerformanceBarOptions(names, values, '', ids);
  });

  /** Chart 2: Daily Calls per collector */
  dailyCallsChartOptions = computed(() => {
    const d = this.data();
    if (!d || !d.collectors.length) return null;
    const names = d.collectors.map(c => c.collectorName);
    const values = d.collectors.map(c => c.dailyCalls);
    const ids = d.collectors.map(c => c.collectorId);
    return buildPerformanceBarOptions(names, values, '', ids);
  });

  /** Chart 3: Contacted per collector */
  contactedChartOptions = computed(() => {
    const d = this.data();
    if (!d || !d.collectors.length) return null;
    const names = d.collectors.map(c => c.collectorName);
    const values = d.collectors.map(c => c.contacted);
    const ids = d.collectors.map(c => c.collectorId);
    return buildPerformanceBarOptions(names, values, '', ids);
  });

  /** Chart 4: Contact Rate (bar + line) */
  contactRateChartOptions = computed(() => {
    const d = this.data();
    if (!d || !d.collectors.length) return null;
    const names = d.collectors.map(c => c.collectorName);
    const contacted = d.collectors.map(c => c.contacted);
    const rates = d.collectors.map(c => c.contactRate);
    const ids = d.collectors.map(c => c.collectorId);
    return buildContactRateOptions(names, contacted, rates, 'Contacted', 'Contact Rate', '', ids);
  });
}
