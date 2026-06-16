import { Component, input, signal, effect, inject, ChangeDetectionStrategy, TemplateRef, viewChild, ChangeDetectorRef, AfterViewInit } from '@angular/core';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzCheckboxModule } from 'ng-zorro-antd/checkbox';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableModule } from 'ng-zorro-antd/table';

import { feeResultsTableConfig, waiveoffHistoryTableConfig } from './fee-waive-off-table.config';
import { FeeWaiveOffService, FeeResultItem, FeeWaiveOffDetailItem, PreWaiveOffCancelResponse, WaiveoffHistoryItem } from './fee-waive-off.service';
import { WaiveOffApplyComponent } from './waive-off-apply/waive-off-apply.component';
import { WaiveOffApplyService } from './waive-off-apply/waive-off-apply.service';
import { WaiveOffAttachmentComponent, WaiveOffAttachmentModalData } from './waive-off-apply/waive-off-attachment/waive-off-attachment.component';
import { WaiveOffDetailComponent, WaiveOffDetailModalData } from './waive-off-apply/waive-off-detail/waive-off-detail.component';

@Component({
  selector: 'app-fee-waive-off',
  templateUrl: './fee-waive-off.component.html',
  styleUrls: ['./fee-waive-off.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, NzTableModule, NzButtonModule, NzCheckboxModule, TranslatePipe, DataListComponent]
})
export class FeeWaiveOffComponent implements AfterViewInit {
  private feeWaiveOffService = inject(FeeWaiveOffService);
  private waiveOffApplyService = inject(WaiveOffApplyService);
  private modal = inject(NzModalService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private cdr = inject(ChangeDetectorRef);

  caseId = input.required<string>();
  taskId = input.required<string>();

  // 表格配置
  feeResultsConfig = feeResultsTableConfig;
  waiveoffHistoryConfig = {
    ...waiveoffHistoryTableConfig,
    headers: [...waiveoffHistoryTableConfig.headers] // 深拷贝 headers 数组
  };

  // 自定义模板引用
  applyButtonTpl = viewChild<TemplateRef<unknown>>('applyButtonTpl');
  statusTpl = viewChild<TemplateRef<unknown>>('statusTpl');
  fileIdTpl = viewChild<TemplateRef<unknown>>('fileIdTpl');
  checkDetailsTpl = viewChild<TemplateRef<unknown>>('checkDetailsTpl');
  operationTpl = viewChild<TemplateRef<unknown>>('operationTpl');

  // 费用减免列表
  feeResults = signal<FeeResultItem[]>([]);
  // 减免汇总信息
  waiveoffHistoryList = signal<WaiveoffHistoryItem[]>([]);

  // 选中的项目
  selectedItems = signal<FeeResultItem[]>([]);

  // 加载状态
  loading = signal<boolean>(false);
  submitting = signal<boolean>(false);

  constructor() {
    effect(() => {
      this.fetchData(this.caseId(), this.taskId());
    });
  }

  ngAfterViewInit(): void {
    // 添加文件ID列
    const fileIdTemplate = this.fileIdTpl();
    if (fileIdTemplate) {
      this.waiveoffHistoryConfig.headers.push({
        title: '减免凭证',
        tdTemplate: fileIdTemplate
      });
    }

    // 添加查看详情列
    const checkDetailsTemplate = this.checkDetailsTpl();
    if (checkDetailsTemplate) {
      this.waiveoffHistoryConfig.headers.push({
        title: '查看明细',
        tdTemplate: checkDetailsTemplate
      });
    }

    // 添加操作列
    const operationTemplate = this.operationTpl();
    if (operationTemplate) {
      this.waiveoffHistoryConfig.headers.push({
        title: '撤销申请',
        tdTemplate: operationTemplate
      });
    }

    this.cdr.detectChanges();
  }

  /**
   * 获取数据并更新信号
   * @param caseId 案件ID
   * @param taskId 任务ID
   */
  private fetchData(caseId: string, taskId: string): void {
    this.loading.set(true);
    this.feeWaiveOffService
      .getFeeWaiveOffList(caseId, taskId)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: response => {
          if (response) {
            this.feeResults.set(
              response.feeResult.map(item => ({
                ...item,
                id: item.account_id
              })) || []
            );
            this.waiveoffHistoryList.set(
              (response.waiveOffList || []).map(item => ({
                ...item,
                procInstId: item.procInstId ?? item.proc_inst_id ?? null
              }))
            );
          }
        },
        error: err => {
          console.error('获取数据失败:', err);
          this.message.error(this.i18nService.translate('减免审批信息加载失败'));
        }
      });
  }

  /**
   * 打开减免申请对话框
   */
  onWaiveOffClick(): void {
    const currentSelections = this.selectedItems();

    if (currentSelections.length === 0) {
      this.message.warning(this.i18nService.translate('请至少选择一条记录'));
      return;
    }

    const accountId = currentSelections.map(item => item.account_id).filter(id => id != null) as string[];

    if (accountId.length === 0) {
      this.message.error(this.i18nService.translate('未找到有效账户ID'));
      return;
    }

    this.submitting.set(true);

    this.waiveOffApplyService
      .getPreFeeWaiveOff(accountId.join(','), this.caseId(), this.taskId())
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: data => {
          this.modal
            .create({
              nzTitle: this.i18nService.translate('费用减免'),
              nzContent: WaiveOffApplyComponent,
              nzData: {
                apiData: data,
                originalSelections: currentSelections
              },
              nzWidth: '50%',
              nzFooter: null
            })
            .afterClose.subscribe(result => {
              if (result === 'success') {
                this.message.success(this.i18nService.translate('减免申请提交成功'));
                this.selectedItems.set([]);
                this.fetchData(this.caseId(), this.taskId());
              }
            });
        },
        error: err => {
          console.error('获取预减免信息失败:', err);
          this.message.error(this.i18nService.translate('加载数据失败'));
        }
      });
  }

  /**
   * 处理选中项变化
   * @param selected 选中的项目数组
   */
  onSelectionChange(selected: FeeResultItem[]): void {
    this.selectedItems.set(selected);
  }

  /**
   * 获取合同附件
   * @param fileId 文件ID
   */
  getAttachment(fileId?: string | null): void {
    if (!fileId) {
      this.message.warning(this.i18nService.translate('缺少文件ID'));
      return;
    }
    this.modal.create<WaiveOffAttachmentComponent, WaiveOffAttachmentModalData>({
      nzTitle: this.i18nService.translate('附件信息'),
      nzContent: WaiveOffAttachmentComponent,
      nzData: {
        caseId: this.caseId(),
        taskId: this.taskId(),
        fileId,
        waiveOff: 'Y'
      },
      nzBodyStyle: {
        padding: '10px 10px'
      },
      nzWidth: '60%',
      nzFooter: null
    });
  }

  /**
   * 显示减免流程详情
   * @param procInstId 从减免汇总信息中获取
   */
  showDetailTab(procInstId?: string | null): void {
    if (!procInstId) {
      this.message.warning(this.i18nService.translate('缺少流程实例ID'));
      return;
    }

    this.loading.set(true);
    this.feeWaiveOffService
      .getFeeListDetail(procInstId)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: data => {
          const detailList = this.extractDetailList(data);
          this.modal.create<WaiveOffDetailComponent, WaiveOffDetailModalData>({
            nzTitle: this.i18nService.translate('减免明细'),
            nzContent: WaiveOffDetailComponent,
            nzData: {
              details: detailList
            },
            nzWidth: '70%',
            nzFooter: null
          });
        },
        error: err => {
          console.error('获取减免明细失败:', err);
          this.message.error(this.i18nService.translate('减免明细加载失败'));
        }
      });
  }

  /**
   * 撤销减免申请
   * @param procInstId 从减免汇总信息中获取
   */
  waiveOffCancel(procInstId?: string | null): void {
    if (!procInstId) {
      this.message.warning(this.i18nService.translate('缺少流程实例ID'));
      return;
    }

    const caseId = this.caseId();
    const taskId = this.taskId();

    this.submitting.set(true);
    this.feeWaiveOffService
      .preWaiveOffCancel(caseId, taskId, procInstId)
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: preCheck => {
          const canCancel = this.resolveCanCancel(preCheck);
          if (!canCancel) {
            this.message.warning(this.resolveFailReason(preCheck));
            return;
          }

          this.modal.confirm({
            nzTitle: this.i18nService.translate('确认撤销'),
            nzContent: this.i18nService.translate('确认撤销该减免申请吗？'),
            nzOkText: this.i18nService.translate('确认'),
            nzCancelText: this.i18nService.translate('取消'),
            nzOnOk: () => {
              this.submitting.set(true);
              this.feeWaiveOffService
                .waiveOffCancel(caseId, taskId, procInstId)
                .pipe(finalize(() => this.submitting.set(false)))
                .subscribe({
                  next: () => {
                    this.message.success(this.i18nService.translate('撤销成功'));
                    this.fetchData(caseId, taskId);
                  },
                  error: err => {
                    console.error('撤销减免申请失败:', err);
                    this.message.error(this.i18nService.translate('撤销失败'));
                  }
                });
            }
          });
        },
        error: err => {
          console.error('撤销预校验失败:', err);
          this.message.error(this.i18nService.translate('撤销前校验失败'));
        }
      });
  }

  private extractDetailList(data: FeeWaiveOffDetailItem[] | { chargeFee?: FeeWaiveOffDetailItem[] }): FeeWaiveOffDetailItem[] {
    if (Array.isArray(data)) {
      return data;
    }
    if (Array.isArray(data?.chargeFee)) {
      return data.chargeFee;
    }
    return [];
  }

  private resolveCanCancel(response: PreWaiveOffCancelResponse): boolean {
    if (typeof response.canCancel === 'boolean') {
      return response.canCancel;
    }
    if (typeof response.pass === 'boolean') {
      return response.pass;
    }
    if (response.isCancel === 'Y') {
      return false;
    }
    if (response.isCancel === 'N') {
      return true;
    }
    return true;
  }

  private resolveFailReason(response: PreWaiveOffCancelResponse): string {
    return response.failReason || response.reason || response.message || this.i18nService.translate('操作失败');
  }

  /**
   * 获取状态显示文本
   * @param status 状态码
   */
  getStatusText(status?: string | null): string {
    switch (status) {
      case '0':
        return this.i18nService.translate('审批中');
      case '1':
        return this.i18nService.translate('已批准');
      case '2':
        return this.i18nService.translate('已拒绝');
      case '3':
        return this.i18nService.translate('已取消');
      default:
        return '-';
    }
  }
}
