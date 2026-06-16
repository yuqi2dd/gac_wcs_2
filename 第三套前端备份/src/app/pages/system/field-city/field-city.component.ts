import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, ChangeDetectorRef, Component, DestroyRef, OnInit, TemplateRef, inject, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { I18nService } from '@core/services/common/i18n.service';
import { AntTableConfig } from '@shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { FormModalService } from '@shared/components/form-modal/form-modal.service';
import { QueryFormComponent } from '@shared/components/query-form/query-form.component';
import { QueryFieldType, QueryFormConfig } from '@shared/components/query-form/query-form.types';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzInputNumberModule } from 'ng-zorro-antd/input-number';
import { NzMessageService } from 'ng-zorro-antd/message';
import { NzModalService } from 'ng-zorro-antd/modal';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzTableQueryParams } from 'ng-zorro-antd/table';

import { getFieldCityEditFormConfig } from './field-city-form.config';
import {
  FieldCityCityOption,
  FieldCityCreateRequest,
  FieldCityItem,
  FieldCityMappingType,
  FieldCityPositionOption,
  FieldCityService,
  FieldCityStateOption
} from './field-city.service';

type QueryParams = {
  stateCode?: string;
  cityCode?: string;
};

type FieldCityTableItem = FieldCityItem & {
  id: string;
  stateCode: string;
  stateName: string;
};

@Component({
  selector: 'app-field-city',
  standalone: true,
  templateUrl: './field-city.component.html',
  styleUrl: './field-city.component.less',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [CommonModule, FormsModule, NzButtonModule, NzInputNumberModule, NzSelectModule, QueryFormComponent, DataListComponent, TranslatePipe]
})
export class FieldCityComponent implements OnInit {
  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');
  readonly queryStateTpl = viewChild.required<TemplateRef<NzSafeAny>>('queryStateTpl');
  readonly queryCityTpl = viewChild.required<TemplateRef<NzSafeAny>>('queryCityTpl');
  readonly addModalTpl = viewChild.required<TemplateRef<NzSafeAny>>('addModalTpl');

  readonly route = inject(ActivatedRoute);
  readonly destroyRef = inject(DestroyRef);
  readonly cdr = inject(ChangeDetectorRef);
  readonly service = inject(FieldCityService);
  readonly modal = inject(NzModalService);
  readonly message = inject(NzMessageService);
  readonly i18n = inject(I18nService);
  readonly formModalService = inject(FormModalService);

  mappingType: FieldCityMappingType = 'FIELD';
  tableTitle = '实地工作区域列表';

  queryFormConfig!: QueryFormConfig;
  tableConfig!: AntTableConfig;
  tableData: FieldCityTableItem[] = [];
  searchParam: QueryParams = {};

  stateOptions: FieldCityStateOption[] = [];
  cityOptions: FieldCityCityOption[] = [];
  queryCityOptions: FieldCityCityOption[] = [];
  stateNameMap = new Map<string, string>();
  cityMetaMap = new Map<string, FieldCityCityOption>();

  addStateCode: string | null = null;
  addCityCode: string | null = null;
  addPositionId: string | null = null;
  addPower: number | null = null;
  addCityOptions: FieldCityCityOption[] = [];
  addPositionOptions: FieldCityPositionOption[] = [];

  ngOnInit(): void {
    this.applyRouteData();
    this.initQueryForm();
    this.initTable();
    this.loadInitData();
  }

  handleParamsChange(params: QueryParams): void {
    this.searchParam = { ...params };
    this.cdr.detectChanges();
  }

  handleSearch(params: QueryParams): void {
    this.searchParam = { ...params };
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  handleReset(): void {
    this.searchParam = {};
    this.queryCityOptions = [...this.cityOptions];
    this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  getDataList(query?: NzTableQueryParams): void {
    const pageIndex = query?.pageIndex ?? this.tableConfig.pageIndex;
    const pageSize = query?.pageSize ?? this.tableConfig.pageSize;
    const cityCode = this.searchParam.cityCode || null;

    this.tableConfig = { ...this.tableConfig, loading: true };
    this.service
      .query(this.mappingType, cityCode, pageIndex, pageSize)
      .pipe(
        finalize(() => {
          this.tableConfig = { ...this.tableConfig, loading: false };
          this.cdr.detectChanges();
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe(res => {
        if (res.page) {
          const list = res.page.list.map(item => this.toTableItem(item));
          this.tableData = list;
          this.tableConfig = this.buildTableConfig(res.page.total, res.page.pageIndex, pageSize);
        } else {
          const allList = res.list.map(item => this.toTableItem(item));
          const start = (pageIndex - 1) * pageSize;
          this.tableData = allList.slice(start, start + pageSize);
          this.tableConfig = this.buildTableConfig(allList.length, pageIndex, pageSize);
        }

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

  onQueryStateChange(onChange: (field: string, value: string | undefined) => void, value: string | undefined): void {
    this.searchParam = {
      ...this.searchParam,
      stateCode: value,
      cityCode: undefined
    };
    this.queryCityOptions = this.getCitiesByState(value ?? null);
    onChange('stateCode', value);
    onChange('cityCode', undefined);
    this.cdr.detectChanges();
  }

  openAddDialog(): void {
    this.addStateCode = this.searchParam.stateCode ?? null;
    this.addCityOptions = this.getCitiesByState(this.addStateCode);
    this.addCityCode = this.searchParam.cityCode ?? this.addCityOptions[0]?.cityCode ?? null;
    this.addPositionId = null;
    this.addPower = null;
    this.addPositionOptions = [];

    if (this.addCityCode) {
      this.loadAddCandidates(this.addCityCode);
    }

    this.modal.create({
      nzTitle: this.mappingType === 'FIELD' ? '新增实地工作区域' : '新增征信员工作区域',
      nzContent: this.addModalTpl(),
      nzMaskClosable: false,
      nzWidth: 520,
      nzOnOk: () => this.submitAdd()
    });
  }

  onAddStateChange(value: string | null): void {
    this.addStateCode = value;
    this.addCityOptions = this.getCitiesByState(value);
    this.addCityCode = this.addCityOptions[0]?.cityCode ?? null;
    this.addPositionId = null;
    this.addPositionOptions = [];

    if (this.addCityCode) {
      this.loadAddCandidates(this.addCityCode);
    }
  }

  onAddCityChange(value: string | null): void {
    this.addCityCode = value;
    this.addPositionId = null;
    this.addPositionOptions = [];

    if (value) {
      this.loadAddCandidates(value);
    }
  }

  edit(item: FieldCityTableItem): void {
    this.service
      .detail(this.mappingType, item.cityCode!, item.positionId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(detail => {
        const config = getFieldCityEditFormConfig();
        const initialData: Record<string, NzSafeAny> = { ...detail };

        this.formModalService
          .openEdit(config, initialData)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe((formValue: Record<string, NzSafeAny> | undefined) => {
            if (!formValue) {
              return;
            }

            const power = Number(formValue['power']);
            if (!this.isValidPower(power)) {
              this.message.warning(this.i18n.translate('权重请输入0到999的整数'));
              return;
            }

            this.service
              .update(item.cityCode!, item.positionId, { mappingType: this.mappingType, power })
              .pipe(takeUntilDestroyed(this.destroyRef))
              .subscribe(() => {
                this.message.success(this.i18n.translate('修改成功'));
                this.afterMutation();
              });
          });
      });
  }

  remove(item: FieldCityTableItem): void {
    this.modal.confirm({
      nzTitle: this.i18n.translate('确认删除'),
      nzContent: `${item.positionName ?? item.positionId}`,
      nzOnOk: () =>
        this.service
          .delete(this.mappingType, item.cityCode!, item.positionId)
          .pipe(takeUntilDestroyed(this.destroyRef))
          .subscribe(() => {
            this.message.success(this.i18n.translate('删除成功'));
            this.afterMutation();
          })
    });
  }

  private applyRouteData(): void {
    const data = this.route.snapshot.data;
    this.mappingType = data['mappingType'] ?? 'FIELD';
    this.tableTitle = this.mappingType === 'FIELD' ? '实地工作区域列表' : '征信员工作区域列表';
  }

  private initQueryForm(): void {
    this.queryFormConfig = {
      collapsible: false,
      fields: [
        { field: 'stateCode', label: '省份', type: QueryFieldType.CUSTOM, template: this.queryStateTpl() },
        { field: 'cityCode', label: '城市', type: QueryFieldType.CUSTOM, template: this.queryCityTpl() }
      ]
    };
  }

  private initTable(): void {
    this.tableConfig = this.buildTableConfig(0, 1, 10);
  }

  private buildTableConfig(total: number, pageIndex: number, pageSize: number): AntTableConfig {
    return {
      headers: [
        { title: '省份', field: 'stateName', width: 140 },
        { title: '城市编码', field: 'cityCode', width: 140 },
        { title: '城市', field: 'cityName', width: 160 },
        { title: '岗位ID', field: 'positionId', width: 140 },
        { title: '岗位名称', field: 'positionName', width: 180 },
        { title: '权重', field: 'power', width: 100 },
        { title: '操作', tdTemplate: this.operationTpl(), width: 160, fixed: true, fixedDir: 'right' }
      ],
      total,
      pageIndex,
      pageSize,
      loading: false,
      showPagination: true,
      showCheckbox: false
    };
  }

  private loadInitData(): void {
    this.service
      .init(this.mappingType)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.stateOptions = res.stateList;
        this.cityOptions = res.cityList;
        this.queryCityOptions = [...res.cityList];
        this.stateNameMap = new Map(res.stateList.map(item => [item.stateCode, item.stateName]));
        this.cityMetaMap = new Map(res.cityList.map(item => [item.cityCode, item]));
        this.cdr.detectChanges();
        this.getDataList({ pageIndex: 1, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
      });
  }

  private loadAddCandidates(cityCode: string): void {
    this.service
      .preAdd(this.mappingType, cityCode)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(res => {
        this.addPositionOptions = res.candidates;
        this.cdr.detectChanges();
      });
  }

  private submitAdd(): boolean {
    if (!this.addCityCode) {
      this.message.warning(this.i18n.translate('请选择城市'));
      return false;
    }
    if (!this.addPositionId) {
      this.message.warning(this.i18n.translate('请选择岗位'));
      return false;
    }
    if (!this.isValidPower(this.addPower)) {
      this.message.warning(this.i18n.translate('权重请输入0到999的整数'));
      return false;
    }

    const payload: FieldCityCreateRequest = {
      mappingType: this.mappingType,
      cityCode: this.addCityCode,
      positionId: this.addPositionId,
      power: Number(this.addPower)
    };

    this.service
      .create(payload)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(() => {
        this.message.success(this.i18n.translate('新增成功'));
        this.afterMutation();
      });

    return true;
  }

  private afterMutation(): void {
    this.getDataList({ pageIndex: this.tableConfig.pageIndex, pageSize: this.tableConfig.pageSize, sort: [], filter: [] });
  }

  private getCitiesByState(stateCode: string | null): FieldCityCityOption[] {
    if (!stateCode) {
      return [...this.cityOptions];
    }
    return this.cityOptions.filter(item => item.stateCode === stateCode);
  }

  private toTableItem(item: FieldCityItem): FieldCityTableItem {
    const cityMeta = this.cityMetaMap.get(item.cityCode ?? '');
    const stateCode = cityMeta?.stateCode ?? '';
    const stateName = this.stateNameMap.get(stateCode) ?? '';

    return {
      ...item,
      id: `${item.cityCode}-${item.positionId}`,
      stateCode,
      stateName
    };
  }

  private isValidPower(power: number | null): power is number {
    return power !== null && Number.isInteger(power) && power >= 0 && power <= 999;
  }
}
