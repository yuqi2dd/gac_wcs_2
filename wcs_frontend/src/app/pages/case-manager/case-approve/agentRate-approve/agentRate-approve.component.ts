import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, input, effect, signal, computed, AfterViewInit, DestroyRef } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { ApprovalActionsComponent } from '@app/pages/common/approval-actions/approval-actions.component';
import { ApprovalTraceListComponent } from '@app/pages/common/trace-list/trace-list.component';
import { DataTableComponent, DataTableField } from '@app/shared/components/data-table/data-table.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { UserInfoStoreService } from '@store/common-store/userInfo-store.service';

import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';

import { applicationAgentRateConfig, approveTableConfig, originalAgentRateConfig } from './agentRate-approve-table.config';
import { AgentRateApproveData, ApprovalPayload, agentRate, agentRateApproveService, traceList, userList } from './agentRate-approve.service';

@Component({
  selector: 'app-agentRate-approve',
  templateUrl: './agentRate-approve.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    TranslatePipe,
    DataListComponent,
    DataTableComponent,
    NzFormModule,
    NzInputModule,
    NzSelectModule,
    NzDatePickerModule,
    ReactiveFormsModule,
    ApprovalActionsComponent,
    ApprovalTraceListComponent
  ]
})
export class AgentRateApproveComponent implements AfterViewInit {
  private agentRateApproveService = inject(agentRateApproveService);
  private userInfoService = inject(UserInfoStoreService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);
  private modal = inject(NzModalService);
  private cdr = inject(ChangeDetectorRef);
  private fb = inject(FormBuilder);
  private destroyRef = inject(DestroyRef);
  readonly objectName = 'AgentRate';

  procInstId = input<string>('');
  caseId = input<string>('');
  private lastLoadedProcInstId = '';

  // --- 状态管理 ---
  loading = signal<boolean>(false);
  approvalForm!: FormGroup;
  submitting = signal<boolean>(false);
  approveData = signal<AgentRateApproveData | null>(null);
  agent_rate = signal<agentRate[]>([]);
  agent_rate_app = signal<agentRate[]>([]);
  traceList = signal<traceList[]>([]);
  lastApprove = signal<userList[]>([]);
  displayData = signal<any>({});

  // --- 表格配置 ---
  originalRateConfig = originalAgentRateConfig;
  applicationRateConfig = applicationAgentRateConfig;
  approveTableConfig = approveTableConfig;

  readonly approverControlTpl = viewChild<TemplateRef<NzSafeAny>>('approverControlTpl');
  readonly commentsControlTpl = viewChild<TemplateRef<NzSafeAny>>('commentsControlTpl');
  readonly memoTpl = viewChild<TemplateRef<NzSafeAny>>('memoTpl');

  userInfo = computed(() => {
    return this.userInfoService.$userInfo();
  });

  approverOptions = computed(() => {
    const users = this.lastApprove();
    return users.map(user => ({
      label: user.userNameI18N!,
      value: user.userId!
    }));
  });

  approvalTraceList = computed<traceList[]>(() => {
    return this.traceList().map(item => ({
      nodeDefName: item.nodeDefName,
      userNameCn: item.userNameCn,
      handleTime: item.handleTime,
      comments: item.comments
    }));
  });

  // 【新增】为表单控件创建 Getter
  get approverControl(): FormControl {
    return this.approvalForm.get('approver') as FormControl;
  }

  get commentsControl(): FormControl {
    return this.approvalForm.get('comments') as FormControl;
  }

  get applyManControl(): FormControl {
    return this.approvalForm.get('applyMan') as FormControl;
  }

  get memoControl(): FormControl {
    return this.approvalForm.get('memo') as FormControl;
  }

  constructor() {
    this.initForm();

    effect(() => {
      const currentProcInstId = this.procInstId();
      if (currentProcInstId && currentProcInstId !== this.lastLoadedProcInstId) {
        this.lastLoadedProcInstId = currentProcInstId;
        this.getDataList(currentProcInstId);
      } else if (!currentProcInstId) {
        this.lastLoadedProcInstId = '';
        this.approveData.set(null);
      }
    });
  }

  private initForm(): void {
    this.approvalForm = this.fb.group({
      approver: [null, [Validators.required]],
      comments: [null, [Validators.required]]
    });
  }

  ngAfterViewInit(): void {
    const findAndSet = (fieldName: string, tpl: TemplateRef<any> | undefined) => {
      const field = this.approveTableConfig.fields.find((f: DataTableField) => f.field === fieldName);
      if (field && tpl) {
        field.template = tpl;
      }
    };
    findAndSet('_approver_control', this.approverControlTpl());
    findAndSet('_comments_control', this.commentsControlTpl());

    this.cdr.detectChanges();
  }

  getDataList(procInstId: string): void {
    this.loading.set(true);
    this.agentRateApproveService
      .getAgentRateApproveList(procInstId)
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.agent_rate.set(response.agent_rate ?? []);
          this.agent_rate_app.set(response.agent_rate_app ?? []);
          this.approveData.set(response);
          this.traceList.set(response.traceList ?? []);
          this.lastApprove.set(response.lastApprove ?? []);

          const applyMan = response.procInst?.applyMan || '';
          const memo = response.procInst?.memo || '';
          this.displayData.set({
            applyMan,
            memo
          });
        },
        error: () => {
          this.message.error(this.i18nService.translate('获取审批详情失败'));
          this.approveData.set(null);
        }
      });
  }

  submitApproval(): void {
    this.approvalForm.markAllAsTouched();
    this.approvalForm.updateValueAndValidity();

    if (this.approvalForm.invalid) {
      this.message.error(this.i18nService.translate('请填写所有必填项！'));
      return;
    }
    this.submitting.set(true);
    const payload: ApprovalPayload = {
      procInstId: this.procInstId(),
      approver: this.approverControl.value,
      parentPositionId: this.userInfo().positionId,
      Reason: this.commentsControl.value
    };
    this.agentRateApproveService
      .submitApproval(payload)
      .pipe(
        finalize(() => this.submitting.set(false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: () => {
          this.message.success(this.i18nService.translate('审批操作已提交成功。'));
          this.approveData.set(null);
          this.cdr.detectChanges();
        },
        error: err => {
          this.modal.error({
            nzTitle: this.i18nService.translate('操作失败'),
            nzContent: err.message || this.i18nService.translate('提交时发生错误，请稍后重试。')
          });
        }
      });
  }

  submitReject(): void {
    this.approvalForm.markAllAsTouched();
    this.approvalForm.updateValueAndValidity();

    // if (this.approvalForm.invalid) {
    //   this.message.error(this.i18nService.translate('请填写所有必填项！'));
    //   return;
    // }
    this.submitting.set(true);
    this.agentRateApproveService
      .submitReject(this.procInstId())
      .pipe(
        finalize(() => this.submitting.set(false)),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe({
        next: () => {
          this.message.success(this.i18nService.translate('驳回操作已提交成功。'));
          this.approveData.set(null);
          this.cdr.detectChanges();
        },
        error: err => {
          this.modal.error({
            nzTitle: this.i18nService.translate('操作失败'),
            nzContent: err.message || this.i18nService.translate('提交时发生错误，请稍后重试。')
          });
        }
      });
  }
}
