import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalModule, NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzSpinModule } from 'ng-zorro-antd/spin';

import { getProcessNodeAddFormConfig } from './process-definition-form';
import { ProcessDefinition, ProcessDefinitionService, ProcessNode, ProcessPositionOption, ProcessUserOption } from './process-definition.service';

@Component({
  selector: 'app-process-definition',
  templateUrl: './process-definition.component.html',
  styleUrls: ['./process-definition.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, ReactiveFormsModule, NzButtonModule, NzCardModule, NzModalModule, NzSelectModule, NzFormModule, NzSpinModule, TranslatePipe]
})
export class ProcessDefinitionComponent implements OnInit {
  private fb = inject(FormBuilder);

  processDefs: ProcessDefinition[] = [];
  loading = false;

  positionOptions: ProcessPositionOption[] = [];
  userOptions: ProcessUserOption[] = [];

  privilegeVisible = false;
  privilegeLoading = false;
  currentNode: ProcessNode | null = null;

  privilegeForm = this.fb.group({
    nodeDefKey: ['', [Validators.required]],
    apprPositionId: ['', [Validators.required]],
    apprUserId: ['']
  });

  private destroyRef = inject(DestroyRef);
  private service = inject(ProcessDefinitionService);
  private formModalService = inject(FormModalService);
  private modalSrv = inject(NzModalService);
  private cdr = inject(ChangeDetectorRef);
  private i18n = inject(I18nService);
  private message = inject(NzMessageService);

  ngOnInit(): void {
    this.loadPositionOptions();
    this.loadProcessDefinitions();
  }

  loadProcessDefinitions(): void {
    this.loading = true;
    this.service
      .query()
      .pipe(
        finalize(() => {
          this.loading = false;
          this.cdr.markForCheck();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(list => {
        this.processDefs = list || [];
        this.cdr.markForCheck();
      });
  }

  addNode(procDefKey: string): void {
    const config = getProcessNodeAddFormConfig(procDefKey);
    this.formModalService
      .openAdd(config)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }
        this.service
          .createNode(formValue)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.loadProcessDefinitions());
      });
  }

  deleteNode(node: ProcessNode): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除节点'),
      nzContent: this.i18n.translate('确认删除节点 {nodeDefKey}？', { nodeDefKey: node.nodeDefKey }),
      nzOkText: this.i18n.translate('确认'),
      nzCancelText: this.i18n.translate('取消'),
      nzOkDanger: true,
      nzOnOk: () => {
        this.service
          .deleteNode(node.nodeDefKey)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.loadProcessDefinitions());
      }
    });
  }

  openPrivilege(node: ProcessNode): void {
    if (!this.positionOptions.length) {
      this.message.warning(this.i18n.translate('暂无可用岗位'));
      return;
    }

    const preferredPositionId = node.apprPositionId || this.positionOptions[0]?.positionId || '';
    this.currentNode = node;
    this.privilegeVisible = true;
    this.userOptions = [];

    this.privilegeForm.patchValue({
      nodeDefKey: node.nodeDefKey,
      apprPositionId: preferredPositionId,
      apprUserId: node.apprUserId || ''
    });

    if (preferredPositionId) {
      this.loadUserOptions(preferredPositionId, node.apprUserId || '');
    } else {
      this.cdr.markForCheck();
    }
  }

  onPrivilegePositionChange(positionId: string): void {
    this.privilegeForm.patchValue({ apprUserId: '' });
    this.loadUserOptions(positionId, '');
  }

  closePrivilege(): void {
    this.privilegeVisible = false;
    this.currentNode = null;
    this.userOptions = [];
    this.privilegeLoading = false;
    this.privilegeForm.reset({ nodeDefKey: '', apprPositionId: '', apprUserId: '' });
    this.cdr.markForCheck();
  }

  submitPrivilege(): void {
    this.privilegeForm.markAllAsTouched();
    this.privilegeForm.updateValueAndValidity();
    if (this.privilegeForm.invalid) {
      return;
    }

    const nodeDefKey = this.privilegeForm.getRawValue().nodeDefKey || '';
    const apprPositionId = (this.privilegeForm.getRawValue().apprPositionId || '').trim();
    const apprUserId = (this.privilegeForm.getRawValue().apprUserId || '').trim();

    this.privilegeLoading = true;
    this.service
      .updateNodePrivilege(nodeDefKey, { apprPositionId, apprUserId: apprUserId || null })
      .pipe(
        finalize(() => {
          this.privilegeLoading = false;
          this.cdr.markForCheck();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(() => {
        this.closePrivilege();
        this.loadProcessDefinitions();
      });
  }

  private loadPositionOptions(): void {
    this.service
      .positionOptions()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(options => {
        this.positionOptions = options || [];
        this.cdr.markForCheck();
      });
  }

  private loadUserOptions(positionId: string, currentUserId: string): void {
    if (!positionId) {
      this.userOptions = [];
      this.cdr.markForCheck();
      return;
    }

    this.service
      .userOptions(positionId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(options => {
        this.userOptions = options || [];

        if (currentUserId && this.userOptions.some(item => item.userId === currentUserId)) {
          this.privilegeForm.patchValue({ apprUserId: currentUserId });
        } else if (!this.userOptions.length) {
          this.privilegeForm.patchValue({ apprUserId: '' });
        }

        this.cdr.markForCheck();
      });
  }
}
