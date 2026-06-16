import { Component, Input, inject } from '@angular/core';
import { Router } from '@angular/router';

import { NzButtonModule } from 'ng-zorro-antd/button';

@Component({
  selector: 'app-case-link',
  standalone: true,
  imports: [NzButtonModule],
  templateUrl: './case-view.component.html'
})
export class CaseLinkComponent {
  private router = inject(Router);

  // 接收 caseId，用于显示和导航
  @Input() caseId: string | null | undefined;

  // 接收 accountId，用于导航
  @Input() accountId: string | null | undefined;

  goToCaseView(): void {
    if (!this.caseId || !this.accountId) {
      console.warn('CaseLinkComponent: caseId or accountId is missing, cannot navigate.');
      return;
    }
    this.router.navigate(['/default/collection-query/case-view', this.accountId, this.caseId]);
  }
}
