import { Component, OnInit, ChangeDetectionStrategy, inject, ChangeDetectorRef, DestroyRef, viewChild, TemplateRef, signal } from '@angular/core';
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
import { AgentPhone, OutboundPhoneService, PageControl } from './outbound-phone.service';
import { getOutboundPhoneAddFormConfig, getOutboundPhoneEditFormConfig, getOutboundPhoneViewFormConfig } from './outbound-phone-form.config';


@Component({
  selector: 'app-outbound-phone',
  templateUrl: './outbound-phone.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    CommonModule,
    FormsModule,
    NzButtonModule,
    DataListComponent,
    TranslatePipe,
  ]
})

export class OutboundPhoneComponent implements OnInit {
    readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
    readonly dateTpl = viewChild.required<TemplateRef<any>>('dateCell');
    tableConfig!: AntTableConfig;
    dataList: Array<AgentPhone> = [];
    searchParam: Partial<Pick<AgentPhone, 'phoneNo' | 'updateUserId'>> = {};
    queryFormConfig!: QueryFormConfig;
    private outboundPhoneService = inject(OutboundPhoneService);
    private destroyRef = inject(DestroyRef);
    private cdr = inject(ChangeDetectorRef);
    private message = inject(NzMessageService);
    private i18n = inject(I18nService);
    private formModalService = inject(FormModalService);
    private modalSrv = inject(NzModalService);
    ngOnInit(): void {
    this.initQueryForm();
    this.initTable();
    this.getOutboundphones();
    }

    private initTable(): void {
      this.tableConfig = {
        headers: [
          { title: '外呼号码', field: 'phoneNo' },
          { title: '是否有效', field: 'isValid' },
          { title: '更新人', field: 'updateUserId' },
          { title: '更新日期', field: 'updateDt', tdTemplate: this.dateTpl() },
          { title: '操作', tdTemplate: this.operationTpl() }
        ],
        total: 0,
        pageIndex: 1,
        pageSize: 10,
        showCheckbox: false,
        loading: false
      };
    }

  public getOutboundphones(query?: NzTableQueryParams): void{
      this.tableConfig = { ...this.tableConfig, loading: true };
      const req: PageControl = {
      size: this.tableConfig.pageSize,
      page: query?.pageIndex || this.tableConfig.pageIndex,
      // filters: this.searchParam
    };
    this.outboundPhoneService.getOutboundPhone(req)
    .pipe(
          finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
      takeUntilDestroyed(this.destroyRef)
    )
    .subscribe(outboundPhone => {
        this.dataList = (outboundPhone.pager.items|| []);
        this.tableConfig = { ...this.tableConfig, total: outboundPhone.pager.total, pageIndex: outboundPhone.pager.page };
        this.cdr.detectChanges();
    })

  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: true,
      defaultCollapsed: true,
      fields: [
        { field: 'phoneNo', label: '外呼号码', type: QueryFieldType.INPUT, placeholder: '请输入' },
        { field: 'updateUserId', label: '更新人', type: QueryFieldType.INPUT, placeholder: '请输入' }
      ]
    };
  }

    changePageSize(size: number): void {
      this.tableConfig = { ...this.tableConfig, pageSize: size, pageIndex: 1 };
      this.getOutboundphones({ pageIndex: 1, pageSize: size, sort: [], filter: [] });
   }

    reloadTable(): void {
      this.message.info(this.i18n.translate('刷新成功'));
      this.getOutboundphones({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
    }

    handleParamsChange(params: Partial<Pick<AgentPhone, 'phoneNo' | 'updateUserId'>>): void {
      this.searchParam = { ...this.searchParam, ...params };
      this.cdr.detectChanges();
    }

    handleSearch(params: Partial<Pick<AgentPhone, 'phoneNo' | 'updateUserId'>>): void {
      this.searchParam = { ...this.searchParam, ...params };
      this.getOutboundphones({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
    }

    handleReset(): void {
      this.searchParam = {};
      this.getOutboundphones({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
    }

    add(): void {
      this.outboundPhoneService
            .preAdd()
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe((preAdd) => {
                const config = getOutboundPhoneAddFormConfig();
                this.formModalService
                  .openAdd(config)
                  .pipe(takeUntilDestroyed(this.destroyRef))
                  .subscribe(formValue => {
                    if (!formValue) {
                      return;
                    }
                    this.outboundPhoneService
                      .create(formValue)
                      .pipe(takeUntilDestroyed(this.destroyRef))
                      .subscribe(() => this.getOutboundphones({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
                  });
            })
    }

    view(sapId: string): void {
      this.outboundPhoneService
        .getDetail(sapId)
        .pipe(takeUntilDestroyed(this.destroyRef))
        .subscribe(detail => {
          const cfg = getOutboundPhoneViewFormConfig();
          cfg.initialData = { ...detail.agentPhone } as Record<string, NzSafeAny>;
          this.formModalService.open(cfg).subscribe();
        });
    }

    edit(sapId: string): void {
      this.outboundPhoneService
              .preUpdate(sapId)
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(detail => {
                const config = getOutboundPhoneEditFormConfig();
                const initialData: Record<string, NzSafeAny> = { ...detail.agentPhone };
                this.formModalService
                  .openEdit(config, initialData)
                  .pipe(takeUntilDestroyed(this.destroyRef))
                  .subscribe(formValue => {
                    if (!formValue) {
                      return;
                    }
                    this.outboundPhoneService
                      .update(formValue)
                      .pipe(takeUntilDestroyed(this.destroyRef))
                      .subscribe(() => this.getOutboundphones({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
                  });
              });
    }

    delete(sapId: string): void {
        this.modalSrv.confirm({
        nzTitle: this.i18n.translate('确认删除'),
        nzContent: this.i18n.translate('确认删除外呼号码配置 {sapId} 吗？', { sapId }),
        nzOkText: this.i18n.translate('确认'),
        nzOkType: 'primary',
        nzOkDanger: true,
        nzCancelText: this.i18n.translate('取消'),
        nzOnOk: () => {
          this.outboundPhoneService
            .delete(sapId)
            .pipe(takeUntilDestroyed(this.destroyRef))
            .subscribe(() => this.getOutboundphones({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] }));
        }
      });
    }


}
