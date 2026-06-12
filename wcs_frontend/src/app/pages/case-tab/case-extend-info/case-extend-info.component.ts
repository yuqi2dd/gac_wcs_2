import { Component, input, signal, effect, inject, ChangeDetectionStrategy } from '@angular/core';

import { DataTableComponent } from '@shared/components/data-table/data-table.component';

import { caseExtendInfoTableConfig } from './case-extend-info-table.config';
import { CaseExtendInfoService, CaseInfoExtendRsp } from './case-extend-info.service';

@Component({
  selector: 'app-case-extend-info',
  templateUrl: './case-extend-info.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DataTableComponent]
})
export class CaseExtendInfoComponent {
  private service = inject(CaseExtendInfoService);

  caseId = input<string>('');

  readonly tableConfig = caseExtendInfoTableConfig;
  data = signal<CaseInfoExtendRsp | Record<string, never>>({});

  constructor() {
    effect(() => {
      const id = this.caseId();
      if (id) {
        this.service.getCaseExtendInfo(id).subscribe({
          next: rsp => this.data.set(rsp),
          error: err => console.error('Failed to load case extend info:', err)
        });
      }
    });
  }
}
