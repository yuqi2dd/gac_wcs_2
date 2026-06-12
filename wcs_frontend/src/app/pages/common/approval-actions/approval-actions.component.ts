import { ChangeDetectionStrategy, Component, EventEmitter, Input, Output, inject } from '@angular/core';
import { firstValueFrom } from 'rxjs';

import { I18nService } from '@app/core/services/common/i18n.service';
import { WorkflowService } from '@app/core/services/common/workflow.service';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzMessageService } from 'ng-zorro-antd/message';

@Component({
  selector: 'app-approval-actions',
  standalone: true,
  imports: [NzButtonModule, TranslatePipe],
  templateUrl: './approval-actions.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ApprovalActionsComponent {
  private workflowService = inject(WorkflowService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);

  /**
   * 输入：流程实例ID (必需)
   */
  @Input({ required: true }) procInstId!: string;

  /**
   * 输入：业务对象名称 (必需)
   */
  @Input({ required: true }) objectName!: string;
  /**
   * 输入：控制按钮是否显示。
   * 通常是流程实例的状态，例如 '0' 代表待处理。
   */
  @Input() status: string | null | undefined;

  get isPending(): boolean {
    return String(this.status ?? '').trim() === '0';
  }

  /**
   * 输入：控制按钮的加载状态。
   */
  @Input() loading: boolean = false;

  /**
   * 输出：当点击“审批”按钮时触发。
   */
  @Output() readonly approve = new EventEmitter<void>();

  /**
   * 输出：当点击“拒绝”按钮时触发。
   */
  @Output() readonly reject = new EventEmitter<void>();

  onApproveClick(): void {
    void this.performCheckAndEmit('approve');
  }

  onRejectClick(): void {
    void this.performCheckAndEmit('reject');
  }

  private toCanceledFlag(result: unknown): string {
    if (typeof result === 'string') {
      return result;
    }
    const objectResult = result as { ajaxString?: string } | null;
    return objectResult?.ajaxString ?? '';
  }

  private async performCheckAndEmit(action: 'approve' | 'reject'): Promise<void> {
    if (!this.procInstId || !this.objectName) {
      console.error('ApprovalActionsComponent requires procInstId and objectName.');
      return;
    }

    const isCanceledResult = await firstValueFrom(this.workflowService.checkIsCanceled(this.procInstId, this.objectName));
    const canceledFlag = this.toCanceledFlag(isCanceledResult as unknown).trim();

    if (canceledFlag === 'Y') {
      this.message.warning(this.i18nService.translate('该申请已被取消，无法处理！'));
    } else if (action === 'approve') {
      this.approve.emit();
    } else {
      this.reject.emit();
    }
  }
}
