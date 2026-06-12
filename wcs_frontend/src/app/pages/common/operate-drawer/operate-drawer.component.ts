import { CdkDrag } from '@angular/cdk/drag-drop';
import { ChangeDetectionStrategy, Component, inject, signal, input, computed, effect } from '@angular/core';

import { TaskManagerQueryStore } from '@app/pages/case-manager/task-manager-query/task-manager-query.store';
import { ActionCollectionApiService, OperateItem } from '@app/pages/common/action-drawer/action-collection-api.service';
import { I18nService } from '@core/services/common/i18n.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzDrawerModule } from 'ng-zorro-antd/drawer';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzListModule } from 'ng-zorro-antd/list';
import { NzMessageService } from 'ng-zorro-antd/message';

import { CaseTagService } from './case-tag/case-tag.service';
import { CustomerInfoService } from './customer-info/customer-info.service';
import { EtApplyService } from './et-apply/et-apply.service';
import { FieldVisitService } from './field-visit/field-visit.service';
import { ParallelApplyService } from './parallel-apply/parallel-apply.service';
import { SmsSendService } from './sms-send/sms-send.service';
import { StageTransferService } from './stage-transfer/stage-transfer.service';
import { TaskQueueTransferService } from './task-queue-transfer/task-queue-transfer.service';

interface OperateButton {
  key: string;
  icon: string;
  label: string;
  handler: () => void;
}

interface OperateButtonPreset {
  key: string;
  icon: string;
  defaultLabelKey: string;
  handler: () => void;
}

@Component({
  selector: 'app-operate-drawer',
  templateUrl: './operate-drawer.component.html',
  styleUrls: ['./operate-drawer.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CdkDrag, NzDrawerModule, NzButtonModule, NzIconModule, NzListModule, TranslatePipe]
})
export class OperateDrawerComponent {
  private i18nService = inject(I18nService);
  private message = inject(NzMessageService);
  private smsSendService = inject(SmsSendService);
  private caseTagService = inject(CaseTagService);
  private fieldVisitService = inject(FieldVisitService);
  private stageTransferService = inject(StageTransferService);
  private taskQueueTransferService = inject(TaskQueueTransferService);
  private parallelApplyService = inject(ParallelApplyService);
  private customerInfoService = inject(CustomerInfoService);
  private etApplyService = inject(EtApplyService);
  private taskManagerQueryStore = inject(TaskManagerQueryStore);
  private actionCollectionApi = inject(ActionCollectionApiService);

  // 抽屉展开状态
  isCollapsed = signal<boolean>(false);
  // 是否正在拖动
  dragging = false;

  // 案件信息（从父组件传入）
  caseId = input<string>('');
  accountId = input<string>('');
  taskTypeId = input<string>('');
  taskId = input<string>('');
  taskCategoryId = input<string>('');

  // 功能按钮列表
  operateButtons = signal<OperateButton[]>([]);

  private readonly ALL_BUTTONS_MAP: Record<string, OperateButtonPreset> = {
    SMS: {
      key: 'sms',
      icon: 'message',
      defaultLabelKey: '短信发送',
      handler: () => this.openSmsSend()
    },
    OUTBOUND: {
      key: 'fieldVisit',
      icon: 'environment',
      defaultLabelKey: '外访记录',
      handler: () => this.openFieldVisit()
    },
    STAG_TRANS: {
      key: 'stageTransfer',
      icon: 'retweet',
      defaultLabelKey: '转阶段',
      handler: () => this.openStageTransfer()
    },
    TRANS: {
      key: 'taskQueueTransfer',
      icon: 'swap',
      defaultLabelKey: '转队列',
      handler: () => this.openTaskQueueTransfer()
    },
    ASSIST: {
      key: 'parallelApply',
      icon: 'branches',
      defaultLabelKey: '并行催收申请',
      handler: () => this.openParallelApply()
    },
    FLAG: {
      key: 'caseTag',
      icon: 'tag',
      defaultLabelKey: '案件标记',
      handler: () => this.openCaseTag()
    },
    CUST_INFO: {
      key: 'customerInfo',
      icon: 'user',
      defaultLabelKey: '客户信息补充',
      handler: () => this.openCustomerInfo()
    },
    SETTLE: {
      key: 'etApply',
      icon: 'check-circle',
      defaultLabelKey: '提前结清试算',
      handler: () => this.openEtApply()
    },
    ATTACH: {
      key: 'attach',
      icon: 'paper-clip',
      defaultLabelKey: 'caseView.operate.attach',
      handler: () => this.openComingSoonOperate('ATTACH')
    },
    LETTER: {
      key: 'letter',
      icon: 'mail',
      defaultLabelKey: 'caseView.operate.letter',
      handler: () => this.openComingSoonOperate('LETTER')
    },
    CLSLITIGA: {
      key: 'closeLitigaApply',
      icon: 'stop',
      defaultLabelKey: 'caseView.operate.closeLitigaApply',
      handler: () => this.openComingSoonOperate('CLSLITIGA')
    },
    EXPLITIGA: {
      key: 'exportLitigaDoc',
      icon: 'export',
      defaultLabelKey: 'caseView.operate.exportLitigaDoc',
      handler: () => this.openComingSoonOperate('EXPLITIGA')
    },
    DEDUCTION: {
      key: 'deduction',
      icon: 'dollar',
      defaultLabelKey: 'caseView.operate.deduction',
      handler: () => this.openComingSoonOperate('DEDUCTION')
    },
    DELAY_CASE: {
      key: 'delayCase',
      icon: 'clock-circle',
      defaultLabelKey: 'caseView.operate.delayCase',
      handler: () => this.openComingSoonOperate('DELAY_CASE')
    },
    SKIP: {
      key: 'skipApply',
      icon: 'redo',
      defaultLabelKey: 'caseView.operate.skipApply',
      handler: () => this.openComingSoonOperate('SKIP')
    }
  };

  constructor() {
    effect(() => {
      const operateList = this.taskManagerQueryStore.value()?.operateList ?? [];
      const locale = this.i18nService.locale();
      this.operateButtons.set(this.buildOperateButtons(operateList, locale));
    });
  }

  private buildOperateButtons(operateList: OperateItem[], locale: string): OperateButton[] {
    return operateList
      .map(item => {
        const preset = this.ALL_BUTTONS_MAP[item.operateCode];
        if (!preset) {
          return undefined;
        }

        const backendLabel = locale === 'en-US' ? item.operateNameEn || item.operateName : item.operateName || item.operateNameEn;

        return {
          key: preset.key,
          icon: preset.icon,
          handler: preset.handler,
          label: backendLabel || this.i18nService.translate(preset.defaultLabelKey)
        } as OperateButton;
      })
      .filter((button): button is OperateButton => !!button);
  }

  visibleOperateButtons = computed(() => {
    return this.operateButtons();
  });

  // 切换抽屉
  changeCollapsed(): void {
    if (!this.dragging) {
      const willOpen = !this.isCollapsed();
      this.isCollapsed.set(willOpen);

      if (willOpen) {
        this.refreshOperateList();
      }
    }
  }

  private refreshOperateList(): void {
    const caseId = this.caseId();
    if (!caseId) {
      return;
    }

    this.actionCollectionApi
      .queryTaskManager({
        caseId,
        taskId: this.taskId() || '',
        taskCategoryId: this.taskCategoryId() || this.taskTypeId() || '',
        rownum: '1',
        portfolioType: null,
        taskQueue: this.taskManagerQueryStore.value()?.taskQueue ?? null,
        queryType: 'taskManagerQuery'
      })
      .subscribe({
        next: resp => this.taskManagerQueryStore.set(resp),
        error: () => {
          // 兜底：请求失败时保留现有按钮状态
        }
      });
  }

  // 拖动结束
  dragEnd(): void {
    setTimeout(() => {
      this.dragging = false;
    }, 500);
  }

  // 打开短信发送弹窗
  openSmsSend(): void {
    this.smsSendService
      .open(
        {
          caseId: this.caseId(),
          accountId: this.accountId(),
          taskTypeId: this.taskTypeId()
        },
        this.i18nService.translate('发送短信处理')
      )
      .subscribe(result => {
        if (result) {
        }
      });
  }

  // 打开案件标识维护弹窗
  openCaseTag(): void {
    this.caseTagService
      .open(
        {
          caseId: this.caseId(),
          taskId: '' // 可以从父组件传入
        },
        this.i18nService.translate('案件标识')
      )
      .subscribe(result => {
        if (result) {
        }
      });
  }

  // 打开外访记录弹窗
  openFieldVisit(): void {
    this.fieldVisitService
      .open(
        {
          caseId: this.caseId(),
          taskId: this.taskId()
        },
        this.i18nService.translate('外访记录')
      )
      .subscribe(result => {
        if (result) {
        }
      });
  }

  // 打开转阶段弹窗
  openStageTransfer(): void {
    const data = {
      caseId: this.caseId(),
      taskId: this.taskId()
    };

    this.stageTransferService.open(data, this.i18nService.translate('催收阶段转移')).subscribe({
      next: result => {
        if (result) {
        }
      },
      error: err => console.error('转阶段失败', err)
    });
  }

  // 打开转队列弹窗
  openTaskQueueTransfer(): void {
    const data = {
      caseId: this.caseId(),
      taskId: this.taskId(),
      taskCategoryId: this.taskTypeId() // 使用 taskTypeId 作为当前任务分类ID
    };

    this.taskQueueTransferService.open(data).subscribe({
      next: result => {
        if (result) {
        }
      },
      error: err => console.error('转队列失败', err)
    });
  }

  // 打开并行催收申请弹窗
  openParallelApply(): void {
    const data = {
      caseId: this.caseId(),
      taskId: this.taskId()
    };

    this.parallelApplyService.open(data, this.i18nService.translate('并行催收申请')).subscribe({
      next: result => {
        if (result) {
        }
      },
      error: err => console.error('并行催收申请失败', err)
    });
  }

  // 打开客户信息弹窗
  openCustomerInfo(): void {
    this.customerInfoService
      .open(
        {
          caseId: this.caseId(),
          taskId: this.taskId()
        },
        this.i18nService.translate('客户信息')
      )
      .subscribe(result => {
        if (result) {
        }
      });
  }

  // 打开提前结清试算弹窗
  openEtApply(): void {
    this.etApplyService
      .open(
        {
          caseId: this.caseId(),
          accountId: this.accountId(),
          taskId: this.taskId()
        },
        this.i18nService.translate('提前结清试算')
      )
      .subscribe(result => {
        if (result) {
        }
      });
  }
  // 显示即将推出的功能提示
  openComingSoonOperate(featureCode: string): void {
    const tip = this.i18nService.translate('功能建设中');
    this.message.info(`${featureCode} - ${tip}`);
  }
}
