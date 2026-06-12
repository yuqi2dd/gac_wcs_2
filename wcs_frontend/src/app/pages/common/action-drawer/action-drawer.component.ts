import { CdkDrag } from '@angular/cdk/drag-drop';
import { Component, inject, signal, ChangeDetectionStrategy, input, viewChild, effect } from '@angular/core';
import { finalize } from 'rxjs/operators';

import { formatDateTime } from '@app/utils/date';
import { getLocaleOptionLabel } from '@app/utils/locale-option';
import { I18nService } from '@core/services/common/i18n.service';
import { FormModalComponent } from '@shared/components/form-modal/form-modal.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzDrawerModule } from 'ng-zorro-antd/drawer';
import { NzIconModule } from 'ng-zorro-antd/icon';
import { NzMessageService } from 'ng-zorro-antd/message';

import { ActionCollectionApiService, ActionCollectionSaveRequest, CustCollectionSkipRequest, TaskManagerQueryResponse } from './action-collection-api.service';
import { getActionFormConfig } from './action-form.config';

type LooseRecord = Record<string, unknown>;

@Component({
  selector: 'app-action-drawer',
  templateUrl: './action-drawer.component.html',
  styleUrls: ['./action-drawer.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CdkDrag, NzDrawerModule, NzButtonModule, NzIconModule, FormModalComponent, TranslatePipe]
})
export class ActionDrawerComponent {
  private actionCollectionApi = inject(ActionCollectionApiService);
  private message = inject(NzMessageService);
  private i18nService = inject(I18nService);

  private currentTaskId = signal<string>('');
  private custidnbr = signal<string>('');
  private rownum = signal<number>(1);
  private taskCategoryId = signal<string>('');
  private taskQueue = signal<string | null>(null);
  private manualTaskFlagFromQuery = signal<string>('');
  private collectionCode2Meta = new Map<string, { id: string; ptpamount?: string; appointday?: string }>();

  private readStringField(item: unknown, ...keys: string[]): string {
    if (!item || typeof item !== 'object') {
      return '';
    }

    const row = item as Record<string, unknown>;
    for (const key of keys) {
      const value = row[key];
      if (typeof value === 'string' && value.trim()) {
        return value;
      }
    }
    return '';
  }

  private toCollectionCode1Options(data: TaskManagerQueryResponse): Array<{ label: string; value: string }> {
    const source = data.collectionCodes1 ?? [];
    const seen = new Set<string>();

    return source
      .map(item => {
        const value = item.id || item.value;
        const label = item.value || item.id;
        return { label, value };
      })
      .filter(option => {
        if (!option.value || seen.has(option.value)) {
          return false;
        }
        seen.add(option.value);
        return true;
      });
  }

  private toCollectionCode2Options(data: TaskManagerQueryResponse): Array<{ label: string; value: string }> {
    const source = data.collectionCodes2 ?? [];
    const seen = new Set<string>();

    return source
      .map(item => {
        const value = this.readStringField(item, 'id', 'ID', 'value', 'VALUE');
        const label = this.readStringField(item, 'name', 'NAME', 'value', 'VALUE', 'actioncode2', 'ACTIONCODE2') || value;
        return { label, value };
      })
      .filter(option => {
        if (!option.value || seen.has(option.value)) {
          return false;
        }
        seen.add(option.value);
        return true;
      });
  }

  private toDateInput(value: unknown): string | number | Date | null | undefined {
    if (typeof value === 'string' || typeof value === 'number' || value instanceof Date || value === null || value === undefined) {
      return value;
    }

    return undefined;
  }

  // Input 参数
  caseId = input<string>('');
  accountId = input<string>('');
  taskId = input<string>('');
  manualTaskFlag = input<string>(''); // 手动任务标识，'M' 表示手动任务

  // 抽屉展开状态
  isCollapsed = signal<boolean>(false);
  // 是否正在拖动
  dragging = false;

  // 获取表单组件引用
  readonly formComponent = viewChild<FormModalComponent>('formComponent');

  constructor() {
    // 监听抽屉打开状态，在打开时初始化表单
    effect(() => {
      if (this.isCollapsed()) {
        // 打开抽屉瞬间先锁定表单，避免 300ms 延迟期间点击到上一次残留的表单状态
        const component = this.formComponent();
        component?.submitting.set(true);
        component?.form?.reset({ notifyDate: new Date() });

        // 每次打开抽屉时，以外部传入任务为准重置上下文
        this.currentTaskId.set(this.taskId());
        this.rownum.set(1);
        this.taskCategoryId.set('');
        this.taskQueue.set(null);
        this.manualTaskFlagFromQuery.set('');

        // 延迟初始化，确保 DOM 已渲染
        setTimeout(() => {
          this.initializeForm();
        }, 300);
      }
    });
  }

  // 初始化表单
  private initializeForm(): void {
    const component = this.formComponent();
    if (component) {
      component.submitting.set(true);
      this.actionCollectionApi
        .queryTaskManager({
          caseId: this.caseId(),
          taskId: this.currentTaskId() || '',
          taskCategoryId: this.taskCategoryId() || '',
          rownum: String(this.rownum()),
          portfolioType: null,
          taskQueue: this.taskQueue(),
          queryType: 'taskManagerQuery'
        })
        .pipe(finalize(() => component.submitting.set(false)))
        .subscribe(data => {
          this.custidnbr.set(data.custidnbr || '');
          this.rownum.set(typeof data.rownum === 'number' ? data.rownum : this.rownum());

          const resolvedTaskCategoryId = data.task?.taskCategoryId || data.taskCategory?.taskCategoryId || data.taskCategoryId || '';
          if (resolvedTaskCategoryId) {
            this.taskCategoryId.set(resolvedTaskCategoryId);
          }
          this.taskQueue.set(data.taskQueue ?? this.taskQueue());
          this.manualTaskFlagFromQuery.set(data.manualTaskFlag || '');

          this.collectionCode2Meta.clear();
          (data.collectionCodes2 || []).forEach(item => {
            const row = item as unknown as Record<string, unknown>;
            const id = this.readStringField(row, 'id', 'ID', 'value', 'VALUE');
            if (!id) {
              return;
            }
            this.collectionCode2Meta.set(id, {
              id,
              ptpamount: this.readStringField(row, 'ptpamount', 'PTPAMOUNT') || undefined,
              appointday: this.readStringField(row, 'appointday', 'APPOINTDAY') || undefined
            });
          });

          const collectionCode1Options = this.toCollectionCode1Options(data);
          const collectionCode2Options = this.toCollectionCode2Options(data);
          const isChinese = this.i18nService.getlocale() === 'zh-CN';

          const formConfig = getActionFormConfig(
            () => this.handleSkipAndNext(),
            () => this.handleSubmitAndNext(),
            () => this.handleSubmit(),
            this.manualTaskFlagFromQuery() || this.manualTaskFlag(),
            () => this.handleCloseMenuTask(),
            {
              collectionCode1Options,
              collectionCode2Options,
              linkManOptions: (data.linkMan || []).map(x => ({
                label: getLocaleOptionLabel(x, isChinese),
                value: x.id
              })),
              linkMethodOptions: (data.linkMethod || []).map(x => ({
                label: getLocaleOptionLabel(x, isChinese),
                value: x.id
              }))
            }
          );

          component.setConfig(formConfig, {
            accountId: this.accountId(),
            caseId: this.caseId()
          });

          // 默认时间
          component.form.patchValue({
            notifyDate: new Date()
          });
        });
    } else {
      console.warn('Action form component not ready');
    }
  }

  private buildCollectionCode2(selectedId: string, notifyDate: string): string {
    const meta = this.collectionCode2Meta.get(selectedId);
    if (!meta) {
      return selectedId;
    }
    const ptpamount = meta.ptpamount ?? 'N';
    const appointday = meta.appointday ?? '1';
    return `${meta.id};${ptpamount};${appointday};                             ${notifyDate}`;
  }

  private buildSaveRequest(formValue: LooseRecord, type?: string): ActionCollectionSaveRequest {
    const notifyDate = formatDateTime(this.toDateInput(formValue['notifyDate']));
    const collectionCode2Id = String(formValue['collectionCode2'] ?? '');

    return {
      caseId: this.caseId(),
      taskId: this.currentTaskId() || this.taskId() || undefined,
      custidnbr: this.custidnbr() || undefined,
      type,
      collectionCode1: String(formValue['collectionCode1'] ?? ''),
      collectionCode2: this.buildCollectionCode2(collectionCode2Id, notifyDate),
      linkMan: String(formValue['linkMan'] ?? ''),
      linkMethod: String(formValue['linkMethod'] ?? ''),
      notifyDate,
      memo: typeof formValue['memo'] === 'string' ? formValue['memo'] : '',
      rownum: this.rownum(),
      ptpAmount: typeof formValue['ptpAmount'] === 'number' ? formValue['ptpAmount'] : null,
      ptpDate: formValue['ptpDate'] ? formatDateTime(this.toDateInput(formValue['ptpDate'])) : null
    };
  }

  // 切换抽屉
  changeCollapsed(): void {
    if (!this.dragging) {
      this.isCollapsed.update(val => !val);
    }
  }

  // 拖动结束
  dragEnd(): void {
    setTimeout(() => {
      this.dragging = false;
    }, 500);
  }

  // 提交表单（确认按钮）
  handleSubmit(): void {
    const component = this.formComponent();
    if (component && component.form) {
      // 触发验证
      if (component.form.valid) {
        const formData = component.form.value;
        const request = this.buildSaveRequest(formData);
        component.submitting.set(true);

        this.actionCollectionApi
          .saveActionCollection(request)
          .pipe(finalize(() => component.submitting.set(false)))
          .subscribe(() => {
            // 关闭抽屉
            this.isCollapsed.set(false);
          });
      } else {
        // 标记所有字段为脏，显示错误
        Object.values(component.form.controls).forEach(control => {
          if (control.invalid) {
            control.markAsDirty();
            control.updateValueAndValidity({ onlySelf: true });
          }
        });
      }
    }
  }

  // 提交并继续下一个
  handleSubmitAndNext(): void {
    const component = this.formComponent();
    if (component && component.form) {
      // 触发验证
      if (component.form.valid) {
        const formData = component.form.value;
        const request = this.buildSaveRequest(formData, 'getNextTask');
        component.submitting.set(true);

        this.actionCollectionApi
          .saveActionCollection(request)
          .pipe(finalize(() => component.submitting.set(false)))
          .subscribe(resp => {
            if (resp?.result === 'getNextTask' && resp?.taskId) {
              this.currentTaskId.set(resp.taskId);
              if (typeof resp.rownum === 'number') {
                this.rownum.set(resp.rownum);
              }
              if (resp.taskCategoryId) {
                this.taskCategoryId.set(resp.taskCategoryId);
              }
              this.taskQueue.set(resp.taskQueue ?? null);
            }

            // 关闭抽屉（下次打开时将以更新后的 task 上下文重新初始化）
            this.isCollapsed.set(false);
          });
      } else {
        // 标记所有字段为脏，显示错误
        Object.values(component.form.controls).forEach(control => {
          if (control.invalid) {
            control.markAsDirty();
            control.updateValueAndValidity({ onlySelf: true });
          }
        });
      }
    }
  }

  // 跳过并继续下一个
  handleSkipAndNext(): void {
    const component = this.formComponent();
    if (component && component.form) {
      const taskId = this.currentTaskId() || this.taskId();
      const taskCategoryId = this.taskCategoryId();

      if (!taskId || !taskCategoryId) {
        // 缺少关键上下文时，提示错误信息
        this.message.error(this.i18nService.translate('缺少任务信息，请刷新后重试'));
        return;
      }

      const request: CustCollectionSkipRequest = {
        caseId: this.caseId(),
        taskId,
        collectionCode: null,
        notifyDate: '',
        accountId: this.accountId(),
        rownum: this.rownum(),
        redirect: null,
        type: 'getNextTask',
        taskCategoryId,
        taskQueue: this.taskQueue()
      };

      component.submitting.set(true);
      this.actionCollectionApi
        .skipAndGetNextTask(request)
        .pipe(finalize(() => component.submitting.set(false)))
        .subscribe(resp => {
          if (resp?.result === 'getNextTask' && resp?.taskId) {
            this.currentTaskId.set(resp.taskId);
            if (typeof resp.rownum === 'number') {
              this.rownum.set(resp.rownum);
            }
            if (resp.taskCategoryId) {
              this.taskCategoryId.set(resp.taskCategoryId);
            }
            this.taskQueue.set(resp.taskQueue ?? null);
          }

          // 关闭抽屉（下次打开时将以更新后的 task 上下文重新初始化）
          this.isCollapsed.set(false);
        });
    }
  }

  // 关闭手动任务
  handleCloseMenuTask(): void {
    const component = this.formComponent();
    const taskId = this.currentTaskId() || this.taskId();
    const taskCategoryId = this.taskCategoryId();

    if (!taskId || !taskCategoryId) {
      this.message.error(this.i18nService.translate('缺少任务信息，请刷新后重试'));
      return;
    }

    component?.submitting.set(true);
    this.actionCollectionApi
      .closeManualTask({ taskCategoryId, taskId })
      .pipe(finalize(() => component?.submitting.set(false)))
      .subscribe(() => {
        this.isCollapsed.set(false);
      });
  }

  // 获取提交状态
  get submitting(): boolean {
    return this.formComponent()?.submitting() || false;
  }
}
