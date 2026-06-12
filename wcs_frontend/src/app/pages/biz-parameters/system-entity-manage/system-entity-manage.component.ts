import { Component, ChangeDetectionStrategy } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzCardModule } from 'ng-zorro-antd/card';
import { NzGridModule } from 'ng-zorro-antd/grid';
import { NzMenuModule } from 'ng-zorro-antd/menu';
import { CommonModule, NgFor } from '@angular/common';

@Component({
  selector: 'app-system-entity-manage',
  templateUrl: './system-entity-manage.component.html',
  styleUrls: ['./system-entity-manage.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  standalone: true,
  imports: [CommonModule, NgFor, RouterOutlet, RouterLink, RouterLinkActive, NzCardModule, NzGridModule, NzMenuModule, TranslatePipe]
})
export class SystemEntityManageComponent {
  // 定义左侧菜单链接
  entityLinks: Array<{ name: string; route: string }> = [
    { name: '附件类型', route: 'attachment-type-list' },
    { name: '区域', route: 'city-region' },
    { name: '欺诈标识', route: 'fraud-flag' },
    { name: '敏感客户群标识', route: 'client-group-code' },
    { name: '逾期原因标识', route: 'overdue-flag' }
  ];
}
