import { ChangeDetectionStrategy, Component, computed, input, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';

import { NzTableModule } from 'ng-zorro-antd/table';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NgxEchartsDirective, provideEchartsCore } from 'ngx-echarts';

import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { AccountStatusDashboardRsp, AccountStatusCollectorRowRsp } from '../../dashboard.service';
import {
  echarts,
  buildAccountStatusPieOptions,
  buildPieOptions,
  STATUS_COLORS,
  PieDataItem
} from '../../dashboard-charts.util';

@Component({
  selector: 'app-account-status',
  templateUrl: './account-status.component.html',
  styleUrls: ['./account-status.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [provideEchartsCore({ echarts })],
  imports: [NzTableModule, NzGridModule, NgxEchartsDirective, TranslatePipe, DecimalPipe]
})
export class AccountStatusComponent {
  data = input<AccountStatusDashboardRsp | null>(null);

  selectedCollector = signal<AccountStatusCollectorRowRsp | null>(null);
  asOfDate = computed(() => this.data()?.asOfDate ?? '');
  collectors = computed(() => this.data()?.collectors ?? []);

  /** Pie 1: Overall Account Status */
  overallStatusPie = computed(() => {
    const d = this.data();
    if (!d) return null;
    return buildAccountStatusPieOptions([
      { name: 'Contacted', value: d.totalContacted, colorKey: 'contacted' },
      { name: 'Uncontacted', value: d.totalUncontacted, colorKey: 'uncontacted' },
      { name: 'PTP', value: d.totalPtp, colorKey: 'ptp' },
      { name: 'No Action', value: d.totalNoAction, colorKey: 'noAction' }
    ], '');
  });

  /** Pie 2: Agent-level Account Status (changes on table row click) */
  agentStatusPie = computed(() => {
    const collector = this.selectedCollector();
    const d = this.data();
    if (!d) return null;

    if (collector) {
      return buildAccountStatusPieOptions([
        { name: 'Contacted', value: collector.contacted, colorKey: 'contacted' },
        { name: 'Uncontacted', value: collector.uncontacted, colorKey: 'uncontacted' },
        { name: 'PTP', value: collector.ptpCount, colorKey: 'ptp' },
        { name: 'No Action', value: collector.noAction, colorKey: 'noAction' }
      ], collector.collectorName);
    }

    // Default: sum of all collectors
    return buildAccountStatusPieOptions([
      { name: 'Contacted', value: d.totalContacted, colorKey: 'contacted' },
      { name: 'Uncontacted', value: d.totalUncontacted, colorKey: 'uncontacted' },
      { name: 'PTP', value: d.totalPtp, colorKey: 'ptp' },
      { name: 'No Action', value: d.totalNoAction, colorKey: 'noAction' }
    ], '');
  });

  /** Pie 3: PTP Count distribution */
  ptpCountPie = computed(() => {
    const d = this.data();
    if (!d) return null;
    const items: PieDataItem[] = d.collectors.map(c => ({
      name: c.collectorName,
      value: c.ptpCount,
      id: c.collectorId
    }));
    return buildPieOptions(items, '');
  });

  /** Pie 4: PTP Amount distribution */
  ptpAmountPie = computed(() => {
    const d = this.data();
    if (!d) return null;
    const items: PieDataItem[] = d.collectors.map(c => ({
      name: c.collectorName,
      value: c.ptpAmount,
      id: c.collectorId
    }));
    return buildPieOptions(items, '');
  });

  onCollectorClick(row: AccountStatusCollectorRowRsp): void {
    // Toggle: click same row to deselect
    if (this.selectedCollector()?.collectorId === row.collectorId) {
      this.selectedCollector.set(null);
    } else {
      this.selectedCollector.set(row);
    }
  }

  isSelected(row: AccountStatusCollectorRowRsp): boolean {
    return this.selectedCollector()?.collectorId === row.collectorId;
  }
}
