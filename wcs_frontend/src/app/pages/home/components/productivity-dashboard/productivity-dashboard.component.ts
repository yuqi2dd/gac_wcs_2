import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';
import { DecimalPipe, PercentPipe } from '@angular/common';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzTableModule } from 'ng-zorro-antd/table';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzGridModule } from 'ng-zorro-antd/grid';

import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { ProductivityDashboardRsp } from '../../dashboard.service';

@Component({
  selector: 'app-productivity-dashboard',
  templateUrl: './productivity-dashboard.component.html',
  styleUrls: ['./productivity-dashboard.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    NzCardModule,
    NzTableModule,
    NzButtonModule,
    NzGridModule,
    TranslatePipe,
    DecimalPipe,
    PercentPipe
  ]
})
export class ProductivityDashboardComponent {
  data = input<ProductivityDashboardRsp | null>(null);
  exporting = input<boolean>(false);

  kpi = computed(() => this.data()?.kpi ?? null);
  collectors = computed(() => this.data()?.collectors ?? []);
  asOfDate = computed(() => this.data()?.asOfDate ?? '');
}
