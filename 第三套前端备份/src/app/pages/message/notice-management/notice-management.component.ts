import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';

import { getNoticeAddFormConfig, getNoticeEditFormConfig, getNoticeViewFormConfig } from '@app/pages/message/notice-management/notice-management-form.config';
import { NoticeDetail, NoticeListItem, NoticeManagementService, NoticeRoleOption } from '@app/pages/message/notice-management/notice-management.service';
import { UserIdKey } from '@config/constant';
import { I18nService } from '@core/services/common/i18n.service';
import { WindowService } from '@core/services/common/window.service';
import { SearchCommonVO } from '@core/services/types';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { formatDate, formatDateTime } from '@utils/date';
import { formatEllipsis } from '@utils/format';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

@Component({
  selector: 'app-notice-management',
  templateUrl: './notice-management.component.html',
  styleUrls: ['./notice-management.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class NoticeManagementComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  tableConfig!: AntTableConfig;
  queryFormConfig!: QueryFormConfig;
  dataList: Array<NoticeListItem & { id: string }> = [];
  searchParam: Partial<Pick<NoticeListItem, 'title'>> = {};

  roleOptions: NoticeRoleOption[] = [];
  currentUserId = '';

  private service = inject(NoticeManagementService);
  private destroyRef = inject(DestroyRef);
  private cdr = inject(ChangeDetectorRef);
  private message = inject(NzMessageService);
  private i18n = inject(I18nService);
  private formModalService = inject(FormModalService);
  private modalSrv = inject(NzModalService);
  private windowService = inject(WindowService);

  ngOnInit(): void {
    this.currentUserId = this.windowService.getSessionStorage(UserIdKey) ?? '';
    this.initQueryForm();
    this.initTable();
    this.loadOptions();
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '公告标题', field: 'title' },
        { title: '内容', field: 'body', formatter: value => formatEllipsis(value, 40) },
        { title: '创建人', field: 'createUser' },
        { title: '创建时间', field: 'createDatetime', formatter: value => formatDateTime(value) },
        { title: '修改人', field: 'modifyUser' },
        { title: '修改时间', field: 'modifyDatetime', formatter: value => formatDateTime(value) },
        { title: '失效日期', field: 'invalidDate', formatter: value => formatDate(value) },
        { title: '操作', tdTemplate: this.operationTpl() }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [{ field: 'title', label: '公告标题', type: QueryFieldType.INPUT, placeholder: '请输入' }]
    };
  }

  public getDataList(query?: NzTableQueryParams): void {
    this.tableConfig = { ...this.tableConfig, loading: true };
    const req: SearchCommonVO<NzSafeAny> = {
      pageSize: this.tableConfig.pageSize,
      pageIndex: query?.pageIndex || this.tableConfig.pageIndex,
      filters: this.searchParam
    };

    this.service
      .query(req)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(page => {
        this.dataList = (page.list || []).map(item => ({ ...item, id: item.noticeId }));
        this.tableConfig = { ...this.tableConfig, total: page.total, pageIndex: page.pageIndex };
        this.cdr.detectChanges();
      });
  }

  changePageSize(size: number): void {
    this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
    this.getDataList({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
  }

  reloadTable(): void {
    this.message.info(this.i18n.translate('刷新成功'));
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleParamsChange(params: Partial<Pick<NoticeListItem, 'title'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: Partial<Pick<NoticeListItem, 'title'>>): void {
    this.searchParam = { ...this.searchParam, ...params };
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  add(): void {
    const config = getNoticeAddFormConfig(this.roleOptions);
    this.formModalService
      .openAdd(config)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(formValue => {
        if (!formValue) {
          return;
        }
        this.service
          .create(formValue)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      });
  }

  view(noticeId: string): void {
    this.service
      .detail(noticeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getNoticeViewFormConfig();
        const roleNames = this.resolveRoleNames(detail.roleIds);
        config.initialData = this.buildViewData(detail, roleNames);
        this.formModalService.open(config).subscribe();
      });
  }

  edit(noticeId: string): void {
    this.service
      .detail(noticeId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getNoticeEditFormConfig(this.roleOptions);
        const initialData: Record<string, NzSafeAny> = {
          ...detail,
          invalidDate: detail.invalidDate ? new Date(detail.invalidDate) : null
        };
        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(formValue => {
            if (!formValue) {
              return;
            }
            this.service
              .update(noticeId, formValue)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
          });
      });
  }

  delete(noticeId: string, title: string): void {
    this.modalSrv.confirm({
      nzTitle: this.i18n.translate('确认删除公告？'),
      nzContent: this.i18n.translate('公告标题：{title}', { title }),
      nzOkText: this.i18n.translate('确认'),
      nzOkType: 'primary',
      nzOkDanger: true,
      nzCancelText: this.i18n.translate('取消'),
      nzOnOk: () => {
        this.service
          .delete(noticeId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
      }
    });
  }

  private loadOptions(): void {
    this.service
      .options()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.roleOptions = res.roles || [];
        this.cdr.detectChanges();
      });
  }

  private resolveRoleNames(roleIds: string[]): string {
    if (!roleIds || roleIds.length === 0) {
      return '-';
    }
    const map = new Map(this.roleOptions.map(option => [option.value, option.label]));
    return roleIds.map(roleId => map.get(roleId) || roleId).join(', ');
  }

  private buildViewData(detail: NoticeDetail, roleNames: string): Record<string, NzSafeAny> {
    return {
      title: detail.title,
      body: detail.body,
      roleNames,
      invalidDate: formatDate(detail.invalidDate),
      createUser: detail.createUser,
      createDatetime: formatDateTime(detail.createDatetime),
      modifyUser: detail.modifyUser || '-',
      modifyDatetime: formatDateTime(detail.modifyDatetime)
    };
  }
}
