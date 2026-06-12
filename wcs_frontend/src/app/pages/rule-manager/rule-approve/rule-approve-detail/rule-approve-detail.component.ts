import { Component, ChangeDetectionStrategy, TemplateRef, ChangeDetectorRef, inject, viewChild, AfterViewInit, input, signal, effect, computed } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs/operators';

import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { DataTableComponent } from '@app/shared/components/data-table/data-table.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';
import { I18nService } from '@core/services/common/i18n.service';

import { NzBadgeModule } from 'ng-zorro-antd/badge';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzCardModule } from 'ng-zorro-antd/card';
import { NzSafeAny } from 'ng-zorro-antd/core/types';
import { NzWaveModule } from 'ng-zorro-antd/core/wave';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzFormModule } from 'ng-zorro-antd/form';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzInputModule } from 'ng-zorro-antd/input';
import { NzMessageService } from 'ng-zorro-antd/message';

import { AttributeTableConfig, DecisionTableConfig, ConditionColumnConfig, RuleInfoConfig } from './rule-approve-detail.config';
import { RulesApproveDetailService } from './rule-approve-detail.service';
import { RuleSetEditDetailResponse } from '../../rule-edit/rule-edit-detail/rule-edit-detail.service';
@Component({
  selector: 'app-rule-approve-detail',
  templateUrl: './rule-approve-detail.component.html',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzCardModule, FormsModule, TranslatePipe, NzFormModule, NzGridModule, NzInputModule, NzButtonModule, NzWaveModule, NzBadgeModule, NzDatePickerModule, DataTableComponent, DataListComponent]
})
export class RuleApproveDetailComponent implements AfterViewInit {
  seq = input<string>('');
  ruleType = input<string>('');

  readonly operationTpl = viewChild.required<TemplateRef<NzSafeAny>>('operationTpl');

  RuleInfoConfig = RuleInfoConfig;
  ConditionColumnConfig = ConditionColumnConfig;
  AttributeTableConfig = AttributeTableConfig;
  DecisionTableConfig = DecisionTableConfig;

  loading = signal<boolean>(false);
  private apiResponse = signal<RuleSetEditDetailResponse | null>(null);
  ruleInfo = computed(() => this.apiResponse() ?? ({} as RuleSetEditDetailResponse));

  attributeTableData = computed(() => {
    const info = this.ruleInfo();
    if (!info || !info.entities) return [];

    return info.entities.flatMap((entity: any) =>
      entity.attrList.map((attr: any, attrIndex: number) => ({
        displaySeq: attrIndex + 1,
        Entity: entity.note ?? '',
        Attribute: attr.note ?? '',
        Type: attr.paramType?.note ?? '',
        Unit: attr.unit
      }))
    );
  });

  conditionColumnData = computed(() => {
    const info = this.ruleInfo();
    if (!info || !info.results) return [];

    return info.results.map((res: any, codindex: number) => ({
      displaySeq: codindex + 1,
      RuleResult: res.note ?? '',
      Script: res.script ?? '',
      ConditionUnit: res.unit ?? ''
    }));
  });

  decTableData = computed(() => {
    const info = this.ruleInfo();
    if (!info || !info.tables) return [];

    return info.tables.map(table => ({
      ...table,
      DecisionName: table.name,
      DecisionStatus: table.status,
      ruleKey: info.ruleKey,
      ruleType: info.ruleType
    }));
  });

  private message = inject(NzMessageService);
  private cdr = inject(ChangeDetectorRef);
  private router = inject(Router);
  private RulesApproveDetailService = inject(RulesApproveDetailService);
  private i18nService = inject(I18nService);

  constructor() {
    effect(() => {
      const type = this.ruleType() || this.seq();
      if (type) {
        this.getDataList(type);
      } else {
        this.apiResponse.set(null);
      }
    });
  }

  ngAfterViewInit(): void {
    const operationColumn = this.DecisionTableConfig.headers.find(f => f.field === 'operation');
    if (operationColumn) {
      operationColumn.tdTemplate = this.operationTpl();
      this.cdr.detectChanges();
    }
  }

  getDataList(ruleType: string): void {
    this.loading.set(true);
    this.RulesApproveDetailService.getRuleApproveDetailList(ruleType)
      .pipe(
        finalize(() => {
          this.loading.set(false);
        })
      )
      .subscribe({
        next: response => {
          this.apiResponse.set(response);
        },
        error: error => {
          console.error('API error:', error);
          this.message.error(this.i18nService.translate('获取审批详情失败'));
          this.apiResponse.set(null);
        }
      });
  }
  view(): void {}
}
