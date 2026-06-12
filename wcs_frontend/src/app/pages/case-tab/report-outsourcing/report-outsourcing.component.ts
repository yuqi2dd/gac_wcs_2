import { Component, input, signal, effect, inject, ChangeDetectionStrategy } from '@angular/core';

import { I18nService } from '@core/services/common/i18n.service';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzDescriptionsModule } from 'ng-zorro-antd/descriptions';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzTableModule } from 'ng-zorro-antd/table';

import { outsourceTableConfig, outsourceHistoryTableConfig } from './report-outsourcing-table.config';
import { OutsourceInfoService } from './report-outsourcing.service';

@Component({
  selector: 'app-report-outsoure',
  templateUrl: './report-outsourcing.component.html',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, NzDescriptionsModule, NzTableModule, TranslatePipe, DataListComponent]
})
export class outsourceInfoComponent {
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private outsourceInfoService = inject(OutsourceInfoService);

  caseId = input<string>('');

  // 表格配置
  readonly outsourceTableConfig = outsourceTableConfig;
  readonly outsourceHistoryTableConfig = outsourceHistoryTableConfig;

  // 各部分信息
  outsource = signal<any>({});
  outsourceHis = signal<any[]>([]);

  constructor() {
    // 使用 effect 监听输入参数变化，自动加载数据
    effect(() => {
      this.getoutsourceInfo(this.caseId());
    });
  }

  // 加载核销后信息
  private getoutsourceInfo(caseId: string): void {
    this.outsourceInfoService.getOutsourceInfo(caseId).subscribe({
      next: response => {
        if (response) {
          this.outsource.set(response.outsource || {});
          this.outsourceHis.set(response.outsourceHis || []);
        }
      },
      error: err => {
        console.error('获取数据失败:', err);
        this.message.error(this.i18nService.translate('加载委外信息失败'));
      }
    });
  }
}
