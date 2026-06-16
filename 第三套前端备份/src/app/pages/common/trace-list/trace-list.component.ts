import { CommonModule } from '@angular/common';
import { Component, input } from '@angular/core';

import { AntTableConfig } from '@app/shared/components/ant-table/ant-table.component';
import { DataListComponent } from '@app/shared/components/data-list/data-list.component';
import { TranslatePipe } from '@app/shared/pipes/translate.pipe';

import { approveTraceListConfig } from './trace-list.config';
import { traceList } from './trace-list.service';

@Component({
  selector: 'app-trace-list',
  standalone: true,
  imports: [CommonModule, TranslatePipe, DataListComponent],
  templateUrl: './trace-list.component.html',
  styleUrls: ['./trace-list.component.less']
})
export class ApprovalTraceListComponent {
  config = input<AntTableConfig>(approveTraceListConfig);

  // 输入属性，接收审批节点数据
  data = input.required<traceList[]>();
}
