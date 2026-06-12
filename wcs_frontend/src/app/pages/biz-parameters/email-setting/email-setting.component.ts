import { Component, OnInit, ChangeDetectionStrategy, inject, ChangeDetectorRef, DestroyRef, viewChild, TemplateRef, signal, computed, OnDestroy } from '@angular/core';
import { finalize } from 'rxjs/operators';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { SearchCommonVO } from '@core/services/types';
import { NzTableQueryParams } from 'ng-zorro-antd/table';
import { NzMessageService } from 'ng-zorro-antd/message';
import { I18nService } from '@app/core/services/common/i18n.service';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { QueryFormComponent } from '@app/shared/components/query-form/query-form.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { QueryFormConfig, QueryFieldType} from '@app/shared/components/query-form/query-form.types';
import { FormModalService } from '@app/shared/components/form-modal/form-modal.service';
import { NzModalService } from 'ng-zorro-antd/modal';
import { Subscription } from 'rxjs';
import { EmailSetting, EmailSettingService, PageControl } from './email-setting.service';
import { getEmailSettingAddFormConfig, getEmailSettingEditFormConfig, getEmailSettingViewFormConfig } from './email-setting-form.config';


@Component({
  selector: 'app-email-setting',
  templateUrl: './email-setting.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    FormsModule,
    NzButtonModule,
    DataListComponent,
    TranslatePipe,
  ]
})

export class EmailSettingComponent implements OnInit, OnDestroy{
    readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
    readonly dateTpl = viewChild.required<TemplateRef<any>>('dateCell');
    tableConfig!: AntTableConfig;
    dataList: Array<EmailSetting> = [];
    // searchParam: Partial<Pick<AgentPhone, 'phoneNo' | 'updateUserId'>> = {};
          // 当前语言
    currentLocale = computed(() => this.i18n.locale());
    queryFormConfig!: QueryFormConfig;
    private dataService = inject(EmailSettingService);
    private destroyRef = inject(DestroyRef);
    private cdr = inject(ChangeDetectorRef);
    private message = inject(NzMessageService);
    private i18n = inject(I18nService);
    private formModalService = inject(FormModalService);
    private modalSrv = inject(NzModalService);
    private localeSub?: Subscription;
    ngOnInit(): void {
      this.initTable();
    }
  private initTable(): void {
    this.tableConfig = {
      headers: [
        { title: '邮箱ID', field: 'mailboxId' },
        { title: '邮箱用户名称', field: 'mailboxName' },
        { title: '邮箱地址', field: 'mailboxAddress' },
        { title: '描述', field: 'description'},
        { title: '更新人', field: 'updateUserId'},
        { title: '更新时间', field: 'updateDt', tdTemplate: this.dateTpl()},
        { title: '操作', tdTemplate: this.operationTpl(), width:180 }
      ],
      total: 0,
      pageIndex: 1,
      pageSize: 10,
      showCheckbox: false,
      loading: false
    };
  }

  tableLoading(isLoading: boolean): void {
    this.tableConfig.loading = isLoading;
    this.cdr.detectChanges();
  }

  getDataList(e?: NzTableQueryParams): void {
    this.tableConfig.loading = true;
    const params: PageControl = {
      size: this.tableConfig.pageSize!,
      page: e?.pageIndex || this.tableConfig.pageIndex!,
      // filters: this.searchParam
    };

    this.dataService
      .query(params)
      .pipe(
        finalize(() => {
        this.tableConfig = { ...this.tableConfig, loading: false };
        this.cdr.detectChanges();
      }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        const { items, total, page } = res.pager;
        this.dataList = [...items];
        this.tableConfig.total = total!;
        this.tableConfig.pageIndex = page!;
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

    add(): void {
      this.dataService
            .preAdd()
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe((preAdd) => {
                const config = getEmailSettingAddFormConfig();
                this.formModalService
                  .openAdd(config)
                  .pipe(takeUntilDestroyed(this.destroyRef))
                  .subscribe(formValue => {
                    if (!formValue) {
                      return;
                    }
                    this.dataService
                      .create(formValue)
                      .pipe(takeUntilDestroyed(this.destroyRef))
                      .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
                  });
            })
    }

    view(taskCategoryId: string): void {
      this.dataService
        .getDetail(taskCategoryId)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(detail => {
          const cfg = getEmailSettingViewFormConfig();
          cfg.initialData = { ...detail } as Record<string, NzSafeAny>;
          this.formModalService.open(cfg).subscribe();
        });
    }

    edit(taskCategoryId: string): void {
      this.dataService
              .preUpdate(taskCategoryId)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(detail => {
                const assignStrategy = [{label: this.currentLocale() === 'en-US' ? 'COUNTAMOUNTBALANCE' : '数量金额均衡', value: 'COUNTAMOUNTBALANCE'}];
                const config = getEmailSettingEditFormConfig();
                const initialData: Record<string, NzSafeAny> = { ...detail.record};
                this.formModalService
                  .openEdit(config, initialData)
                  .pipe(takeUntilDestroyed(this.destroyRef))
                  .subscribe(formValue => {
                    if (!formValue) {
                      return;
                    }
                    this.dataService
                      .update(formValue)
                      .pipe(takeUntilDestroyed(this.destroyRef))
                      .subscribe(() => this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
                  });
              });
    }

    delete(taskCategoryId: string): void {
        this.modalSrv.confirm({
        nzTitle: this.i18n.translate('确认删除'),
        nzContent: this.i18n.translate('确认删除催收队列配置 {taskCategoryId}', { taskCategoryId }),
        nzOkText: this.i18n.translate('确认'),
        nzOkType: 'primary',
        nzOkDanger: true,
        nzCancelText: this.i18n.translate('取消'),
        nzOnOk: () => {
          this.dataService
            .delete(taskCategoryId)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(() => this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
        }
      });
    }
    ngOnDestroy() { this.localeSub?.unsubscribe();}
  }
