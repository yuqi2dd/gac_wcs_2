import { Component, input, signal, effect, inject, ChangeDetectionStrategy, viewChild, TemplateRef, AfterViewInit } from '@angular/core';

import { I18nService } from '@core/services/common/i18n.service';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { DataTableComponent } from '@shared/components/data-table/data-table.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzDescriptionsModule } from 'ng-zorro-antd/descriptions';
import { NzTableModule } from 'ng-zorro-antd/table';

import { writeoffTableConfig, repaymentRecordTableConfig, interestCalculaViewTableConfig } from './write-off-table.config';
import { WriteoffInfoService, writeoffs as WriteoffsModel, repayList as RepayListModel } from './write-off.service';

type WriteoffsViewModel = Partial<WriteoffsModel> & {
  totalWriteOffAmt?: number;
  currSettlementAmt?: number;
};

type RepayListViewModel = RepayListModel & {
  gobackUser: string;
  gobackTime: string;
  gobackStatus: string;
};

@Component({
  selector: 'app-write-off',
  templateUrl: './write-off.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, NzDescriptionsModule, NzTableModule, DataTableComponent, TranslatePipe, DataListComponent]
})
export class writeoffInfoComponent implements AfterViewInit {
  private i18nService = inject(I18nService);
  private writeoffInfoService = inject(WriteoffInfoService);

  caseId = input<string>('');
  taskId = input<string>('');
  accountId = input<string>('');
  taskTypeId = input<string>('');

  // 表格配置
  writeoffTableConfig = writeoffTableConfig;
  repaymentRecordTableConfig = repaymentRecordTableConfig;
  readonly interestCalculaViewTableConfig = interestCalculaViewTableConfig;

  statusTpl = viewChild.required<TemplateRef<unknown>>('statusTpl');
  flagTpl = viewChild.required<TemplateRef<unknown>>('flagTpl');

  // 各部分信息
  writeoffs = signal<WriteoffsViewModel>({});
  repayList = signal<RepayListViewModel[]>([]);

  constructor() {
    // 使用 effect 监听输入参数变化，自动加载数据
    effect(() => {
      const currentCaseId = this.caseId();
      if (!currentCaseId) {
        this.writeoffs.set({});
        this.repayList.set([]);
        return;
      }
      this.getwriteoffInfo(currentCaseId);
    });
  }

  ngAfterViewInit(): void {
    this.writeoffTableConfig = {
      ...writeoffTableConfig,
      fields: [...writeoffTableConfig.fields] // 创建字段数组的副本
    };

    this.repaymentRecordTableConfig = {
      ...repaymentRecordTableConfig,
      headers: [...repaymentRecordTableConfig.headers] // 创建头数组的副本
    };
    // 添加status列
    const statusField = this.writeoffTableConfig.fields.find(f => f.field === 'status');
    if (statusField) {
      statusField.template = this.statusTpl();
    }
    //'entryFlag' 列
    const flagHeader = this.repaymentRecordTableConfig.headers.find(h => h.field === 'entryFlag');
    if (flagHeader) {
      flagHeader.tdTemplate = this.flagTpl();
    }
  }

  // 加载核销后信息
  private getwriteoffInfo(caseId: string): void {
    if (!caseId) {
      this.writeoffs.set({});
      this.repayList.set([]);
      return;
    }

    this.writeoffInfoService.getWriteoffInfo(caseId).subscribe({
      next: data => {
        if (data && data.writeoffs) {
          const originalWriteoffs = data.writeoffs;
          const principal = originalWriteoffs.packagePrincipal || 0;
          const interest = originalWriteoffs.packageInterest || 0;
          const charge = originalWriteoffs.packageCharge || 0;
          const wcsInterest = originalWriteoffs.wcsInterest || 0;
          const wcsCharge = originalWriteoffs.wcsCharge || 0;

          const extendedWriteoffs = {
            ...originalWriteoffs,
            totalWriteOffAmt: principal + interest + charge,
            currSettlementAmt: principal + interest + charge + wcsInterest + wcsCharge
          };

          this.writeoffs.set(extendedWriteoffs);
        } else {
          this.writeoffs.set({});
        }

        const writeoffsHisMap = data?.writeoffsHisMap;
        const originalRepayList = data?.repayList;

        if (Array.isArray(originalRepayList) && writeoffsHisMap) {
          const processedRepayList = originalRepayList.map(row => {
            const history = writeoffsHisMap[row.entryId];
            let gobackUser = '';
            let gobackTime = '';
            let gobackStatus = '';

            if (history === 'N') {
              gobackStatus = 'N';
            } else if (history) {
              gobackUser = history.gobackUser || '';
              gobackTime = history.gobackTime || '';
              gobackStatus = history.status || '';
            }
            return {
              ...row,
              gobackUser: gobackUser,
              gobackTime: gobackTime,
              gobackStatus: gobackStatus
            };
          });
          this.repayList.set(processedRepayList);
        } else {
          this.repayList.set([]);
        }
      },
      error: (error: unknown) => {
        console.error('加载核销后信息失败:', error);
      }
    });
  }

  // 添加按钮点击事件
  private addClick(): void {}

  /**
   * 获取状态显示文本
   * @param status 状态码
   */
  getStatusText(status?: string | null): string {
    switch (status) {
      case '1':
        return this.i18nService.translate('诉讼类-诉讼已终结执行。无论逾期时间长短');
      case '2':
        return this.i18nService.translate('诉讼类-诉讼未终结执行。逾期未满3年');
      case '3':
        return this.i18nService.translate('非诉讼类-逾期满3年，无论车辆是否处置完毕');
      case '4':
        return this.i18nService.translate('非诉讼类-逾期未满3年，且车辆处置完毕');
      default:
        return '-';
    }
  }

  /**
   * 获取Flag显示文本
   * @param entryFlag 状态码
   */
  getEntryFlagText(entryFlag?: string | null): string {
    switch (entryFlag) {
      case 'N':
        return this.i18nService.translate('未复核');
      case 'P':
        return this.i18nService.translate('已复合');
      case 'Y':
        return this.i18nService.translate('已入账');
      default:
        return '-';
    }
  }
}
