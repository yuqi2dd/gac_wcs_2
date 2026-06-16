import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { DecimalPipe } from '@angular/common';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NgxEchartsDirective, provideEchartsCore } from 'ngx-echarts';

import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { CollectedAmountRsp } from '../../dashboard.service';
import { echarts, buildCollectedAmountBarOptions, getCollectorColor } from '../../dashboard-charts.util';

@Component({
  selector: 'app-collected-amount',
  templateUrl: './collected-amount.component.html',
  styleUrls: ['./collected-amount.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  providers: [provideEchartsCore({ echarts })],
  imports: [NzCardModule, NzGridModule, NgxEchartsDirective, TranslatePipe, DecimalPipe]
})
export class CollectedAmountComponent {
  data = input<CollectedAmountRsp | null>(null);

  asOfDate = computed(() => this.data()?.asOfDate ?? '');
  month = computed(() => this.data()?.month ?? '');

  mtdBarOptions = computed(() => {
    const d = this.data();
    if (!d || !d.collectors.length) return null;
    const names = d.collectors.map(c => c.collectorName);
    const mtdValues = d.collectors.map(c => c.mtdCollectedAmount);
    const dailyAvgValues = d.collectors.map(c => c.dailyAvgCollectedAmount);
    return buildCollectedAmountBarOptions(names, mtdValues, dailyAvgValues, 'MTD', 'Daily Avg', '');
  });
}
