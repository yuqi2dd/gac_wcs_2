import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

import { NzTableModule } from 'ng-zorro-antd/table';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NgxEchartsDirective, provideEchartsCore } from 'ngx-echarts';

import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { CollectorAssignmentRsp } from '../../dashboard.service';
import { echarts, buildPieOptions, getCollectorColor, PieDataItem } from '../../dashboard-charts.util';
import { DecimalPipe, PercentPipe } from '@angular/common';

@Component({
  selector: 'app-collector-assignment',
  templateUrl: './collector-assignment.component.html',
  styleUrls: ['./collector-assignment.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [provideEchartsCore({ echarts })],
  imports: [NzTableModule, NzGridModule, NgxEchartsDirective, TranslatePipe, DecimalPipe, PercentPipe]
})
export class CollectorAssignmentComponent {
  data = input<CollectorAssignmentRsp | null>(null);

  asOfDate = computed(() => this.data()?.asOfDate ?? '');
  collectors = computed(() => this.data()?.collectors ?? []);

  customerPieOptions = computed(() => {
    const d = this.data();
    if (!d) return null;
    const items: PieDataItem[] = d.collectors.map(c => ({ name: c.collectorName, value: c.customerCount, id: c.collectorId }));
    return buildPieOptions(items, '');
  });

  accountPieOptions = computed(() => {
    const d = this.data();
    if (!d) return null;
    const items: PieDataItem[] = d.collectors.map(c => ({ name: c.collectorName, value: c.accountCount, id: c.collectorId }));
    return buildPieOptions(items, '');
  });

  amountPieOptions = computed(() => {
    const d = this.data();
    if (!d) return null;
    const items: PieDataItem[] = d.collectors.map(c => ({ name: c.collectorName, value: c.assignedAmount, id: c.collectorId }));
    return buildPieOptions(items, '');
  });
}
