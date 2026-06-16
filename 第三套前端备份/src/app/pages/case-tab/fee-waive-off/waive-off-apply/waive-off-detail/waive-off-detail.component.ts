import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';

import { DataListComponent } from '@shared/components/data-list/data-list.component';

import { NZ_MODAL_DATA, NzModalRef } from 'ng-zorro-antd/modal';

import { waiveOffDetailTableConfig } from './waive-off-detail.config';
import { FeeWaiveOffDetailItem } from '../../fee-waive-off.service';

export interface WaiveOffDetailModalData {
  details: FeeWaiveOffDetailItem[];
}

@Component({
  selector: 'app-waive-off-detail',
  templateUrl: './waive-off-detail.component.html',
  styleUrls: ['./waive-off-detail.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [DataListComponent]
})
export class WaiveOffDetailComponent implements OnInit {
  private modalRef = inject(NzModalRef);
  public modalData: WaiveOffDetailModalData = inject(NZ_MODAL_DATA);

  public detailConfig = { ...waiveOffDetailTableConfig };
  public detailList = signal<FeeWaiveOffDetailItem[]>([]);

  ngOnInit(): void {
    const details = this.modalData?.details ?? [];
    this.detailList.set(details);
    this.detailConfig.total = details.length;
    this.detailConfig.loading = false;
  }

  public closeModal(): void {
    this.modalRef.close();
  }
}
