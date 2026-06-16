import { Component, input, signal, effect, inject, ChangeDetectionStrategy, viewChild, TemplateRef, AfterViewInit } from '@angular/core';

import { CaseLinkComponent } from '@app/pages/common/case-view/case-view.component';
import { I18nService } from '@core/services/common/i18n.service';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzMessageService } from 'ng-zorro-antd/message';

import { relatedCustomersTableConfig } from './related-customers-table.config';
import { RelatedCustomersResponse, RelatedCustomersService } from './related-customers.service';

@Component({
  selector: 'app-related-customers',
  templateUrl: './related-customers.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, DataListComponent, CaseLinkComponent, TranslatePipe]
})
export class RelatedCustomersComponent implements AfterViewInit {
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private RelatedCustomersService = inject(RelatedCustomersService);

  caseId = input<string>('');

  // 表格数据
  tableData = signal<RelatedCustomersResponse[]>([]);

  // 表格配置
  tableConfig = {
    ...relatedCustomersTableConfig,
    headers: [...relatedCustomersTableConfig.headers]
  };
  // 自定义模板引用
  caseIdLinkTpl = viewChild.required<TemplateRef<any>>('caseIdLinkTpl');
  // 计算总数
  // total = computed(() => this.tableConfig().total);

  constructor() {
    // 使用 effect 监听输入参数变化，自动加载数据
    effect(() => {
      this.loadRelatedCustomers(this.caseId());
    });
  }

  ngAfterViewInit(): void {
    const caseIdHeader = this.tableConfig.headers.find(h => h.field === 'case_id');
    if (caseIdHeader) {
      caseIdHeader.tdTemplate = this.caseIdLinkTpl();
    }
  }

  /**
   * 加载关联客户数据
   */
  private loadRelatedCustomers(caseId: string): void {
    if (!caseId) {
      this.tableData.set([]);
      return;
    }
    this.RelatedCustomersService.getRelatedCustomersLList(caseId).subscribe({
      next: data => {
        this.tableData.set(data ?? []);
      },
      error: err => {
        console.error('获取数据失败:', err);
        // 如果 caseId 为空，这可能不是一个需要向用户报告的错误
        if (caseId) {
          this.message.error(this.i18nService.translate('加载关联客户失败'));
        }
      }
    });
  }
}
