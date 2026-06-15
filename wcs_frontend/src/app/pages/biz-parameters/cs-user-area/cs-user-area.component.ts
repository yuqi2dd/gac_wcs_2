import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { FormsModule, FormGroup } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { FormModalConfig, FormSelectOption } from '@shared/components/form-modal/form-modal.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { buildCsUserAreaAddFormConfig, buildCsUserAreaEditFormConfig, CsUserAreaFormOptions } from './cs-user-area-form.config';
import {
  CsUserAreaDetail,
  CsUserAreaOption,
  CsUserAreaPreAddResponse,
  CsUserAreaPreUpdateParams,
  CsUserAreaSaveRequest,
  CsUserAreaService,
  CsUserAreaUpdateRequest
} from './cs-user-area.service';

@Component({
  selector: 'app-cs-user-area',
  templateUrl: './cs-user-area.component.html',
  styleUrls: ['./cs-user-area.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, FormsModule, NzButtonModule, NzSelectModule, DataListComponent, TranslatePipe]
})
export class CsUserAreaComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig: AntTableConfig = {
    headers: [],
    total: 0,
    pageIndex: 1,
    pageSize: 10,
    showCheckbox: false,
    loading: false
  };
  dataList: CsUserAreaDetail[] = [];
  queryUserId?: string;
  userOptions: CsUserAreaOption[] = [];

  private readonly dataService = inject(CsUserAreaService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly cdr = inject(ChangeDetectorRef);
  private readonly formModalService = inject(FormModalService);
  private readonly modalSrv = inject(NzModalService);
  private readonly i18n = inject(I18nService);

  private preAddOptions?: CsUserAreaPreAddResponse;

  ngOnInit(): void {
    this.initTable();
    this.loadPreAddOptions();
    this.getDataList({ pageIndex: 1, pageSize: 10, sort: [], filter: [] });
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '用户', field: 'userNameI18N' },
        { title: '区域', field: 'areaNameI18N' },
        { title: '专员类型', field: 'taskCategoryLabel' },
        { title: '岗位', field: 'positionNameI18N' },
        { title: '外包诉讼标识', field: 'outsourceLitigaFlagLabel' },
        { title: '类型', field: 'typeLabel' },
        { title: '逾期天数起始值', field: 'odDaysStart' },
        { title: '逾期天数结束值', field: 'odDaysEnd' },
        { title: '操作', tdTemplate: this.operationTpl(), width: 170 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  getDataList(params?: NzTableQueryParams): void {
    const pageIndex = params?.pageIndex || this.tableConfig.pageIndex || 1;
    const pageSize = params?.pageSize || this.tableConfig.pageSize || 10;
    this.tableConfig = { ...this.tableConfig, loading: true, pageIndex, pageSize };

    this.dataService
      .query(pageIndex, pageSize, this.queryUserId)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        this.dataList = res.items || [];
        this.userOptions = res.userOptions || [];
        this.tableConfig = { ...this.tableConfig, total: res.total, pageIndex: res.page, pageSize: res.size };
        this.cdr.detectChanges();
      });
  }

  changePageSize(size: number): void {
    this.getDataList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  search(): void {
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  resetSearch(): void {
    this.queryUserId = undefined;
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  add(): void {
    if (!this.preAddOptions) {
      this.loadPreAddOptions(() => this.add());
      return;
    }
    const firstPositionId = this.preAddOptions.positions[0]?.value || '';
    this.loadUsersByPosition(firstPositionId, users => {
      const formOptions = this.composeFormOptions(users);
      const config = buildCsUserAreaAddFormConfig(formOptions, (positionId, form) => this.refreshUsersByPosition(positionId, form, config));
      config.initialData = {
        positionId: firstPositionId,
        userId: users[0]?.value || ''
      };
      this.formModalService
        .openAdd(config)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(formValue => {
          if (!formValue) {
            return;
          }
          this.dataService
            .add(this.toSaveRequest(formValue))
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
        });
    });
  }

  edit(item: CsUserAreaDetail): void {
    const params: CsUserAreaPreUpdateParams = {
      userId: item.userId,
      areaCode: item.areaCode,
      taskCategory: item.taskCategory,
      positionId: item.positionId,
      type: item.type,
      outsourceLitigaFlag: item.outsourceLitigaFlag
    };
    this.dataService
      .preUpdate(params)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        const record = res.record;
        const users = [{ value: record.userId, labelI18N: record.userNameI18N }];
        const options = this.composeFormOptions(users);
        const config = buildCsUserAreaEditFormConfig(options);
        this.formModalService
          .openEdit(config, { ...record } as Record<string, NzSafeAny>)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.dataService
              .update(this.toUpdateRequest(formValue))
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.reloadTable());
          });
      });
  }

  remove(item: CsUserAreaDetail): void {
    const displayUser = item.userNameI18N || item.userId;
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: `确认删除专员区域映射 ${displayUser} / ${item.areaCode} 吗？`,
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () =>
        this.dataService
          .remove({
            userId: item.userId,
            areaCode: item.areaCode,
            taskCategory: item.taskCategory,
            positionId: item.positionId,
            type: item.type,
            outsourceLitigaFlag: item.outsourceLitigaFlag,
            odDaysStart: item.odDaysStart,
            odDaysEnd: item.odDaysEnd
          })
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }))
    });
  }

  private loadPreAddOptions(done?: () => void): void {
    this.dataService
      .preAdd()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.preAddOptions = res;
        this.cdr.detectChanges();
        done?.();
      });
  }

  private composeFormOptions(users: CsUserAreaOption[]): CsUserAreaFormOptions {
    const base = this.preAddOptions;
    return {
      positions: base?.positions || [],
      users,
      areas: base?.areas || [],
      taskCategories: base?.taskCategories || [],
      types: base?.types || [],
      outsourceLitigaFlags: base?.outsourceLitigaFlags || []
    };
  }

  private loadUsersByPosition(positionId: string, done: (users: CsUserAreaOption[]) => void): void {
    if (!positionId) {
      done([]);
      return;
    }
    this.dataService
      .usersByPosition(positionId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => done(res.users || []));
  }

  private refreshUsersByPosition(positionId: string, form: FormGroup | undefined, config: FormModalConfig): void {
    this.loadUsersByPosition(positionId, users => {
      const userField = config.fields.find(field => field.field === 'userId');
      if (userField) {
        userField.selectOptions = users.map(item => ({
          value: item.value,
          label: item.labelI18N || item.labelCn || item.labelEn || item.value
        })) as FormSelectOption[];
      }
      form?.patchValue({ userId: users[0]?.value || '' });
      this.cdr.detectChanges();
    });
  }

  private toSaveRequest(formValue: Record<string, NzSafeAny>): CsUserAreaSaveRequest {
    return {
      userId: String(formValue['userId'] || '').trim(),
      areaCode: String(formValue['areaCode'] || '').trim(),
      taskCategory: String(formValue['taskCategory'] || '').trim(),
      positionId: String(formValue['positionId'] || '').trim(),
      type: (String(formValue['type'] || '').trim().toUpperCase() || 'N') as 'Y' | 'N',
      outsourceLitigaFlag: (String(formValue['outsourceLitigaFlag'] || '').trim().toUpperCase() || 'N') as 'Y' | 'N' | 'A',
      odDaysStart: Number(formValue['odDaysStart']),
      odDaysEnd: Number(formValue['odDaysEnd'])
    };
  }

  private toUpdateRequest(formValue: Record<string, NzSafeAny>): CsUserAreaUpdateRequest {
    return this.toSaveRequest(formValue);
  }
}
