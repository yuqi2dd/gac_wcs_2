import { ChangeDetectionStrategy, Component, computed, DestroyRef, effect, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { forkJoin } from 'rxjs';

import { NzRadioModule } from 'ng-zorro-antd/radio';
import { NzDatePickerModule } from 'ng-zorro-antd/date-picker';
import { NzSelectModule } from 'ng-zorro-antd/select';
import { NzButtonModule } from 'ng-zorro-antd/button';
import { NzSpinModule } from 'ng-zorro-antd/spin';
import { FormsModule } from '@angular/forms';

import { TranslatePipe } from '@shared/pipes/translate.pipe';
import { UserInfoStoreService } from '@store/common-store/userInfo-store.service';

import {
  DashboardService,
  DashboardQueryRequest,
  ProductivityDashboardRsp,
  CollectedAmountRsp,
  CollectorAssignmentRsp,
  DailyPerformanceRsp,
  AccountStatusDashboardRsp
} from './dashboard.service';

import { ProductivityDashboardComponent } from './components/productivity-dashboard/productivity-dashboard.component';
import { CollectedAmountComponent } from './components/collected-amount/collected-amount.component';
import { CollectorAssignmentComponent } from './components/collector-assignment/collector-assignment.component';
import { DailyPerformanceComponent } from './components/daily-performance/daily-performance.component';
import { AccountStatusComponent } from './components/account-status/account-status.component';

import { resetCollectorColors } from './dashboard-charts.util';

@Component({
  selector: 'app-collection-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [
    FormsModule,
    NzRadioModule,
    NzDatePickerModule,
    NzSelectModule,
    NzButtonModule,
    NzSpinModule,
    TranslatePipe,
    ProductivityDashboardComponent,
    CollectedAmountComponent,
    CollectorAssignmentComponent,
    DailyPerformanceComponent,
    AccountStatusComponent
  ]
})
export class HomeComponent implements OnInit {
  private dashboardService = inject(DashboardService);
  private userInfoStore = inject(UserInfoStoreService);
  private destroyRef = inject(DestroyRef);

  userInfo = computed(() => this.userInfoStore.$userInfo());

  // ─── Filter state ───────────────────────────────────────
  viewMode = signal<'DAILY' | 'MTD' | 'CUSTOM'>('DAILY');
  selectedMonth = signal<string>(this.getCurrentMonth());
  customRange = signal<[Date, Date] | null>(null);

  // ─── Loading state ──────────────────────────────────────
  loading = signal(false);
  exporting = signal(false);

  // ─── Dashboard data ─────────────────────────────────────
  productivityData = signal<ProductivityDashboardRsp | null>(null);
  collectedAmountData = signal<CollectedAmountRsp | null>(null);
  collectorAssignmentData = signal<CollectorAssignmentRsp | null>(null);
  dailyPerformanceData = signal<DailyPerformanceRsp | null>(null);
  accountStatusData = signal<AccountStatusDashboardRsp | null>(null);

  // ─── Derived request ────────────────────────────────────
  dashboardRequest = computed<DashboardQueryRequest>(() => {
    const mode = this.viewMode();
    const req: DashboardQueryRequest = { viewMode: mode };

    if (mode === 'MTD') {
      req.month = this.selectedMonth();
    } else if (mode === 'CUSTOM') {
      const range = this.customRange();
      if (range) {
        req.startDate = this.formatDate(range[0]);
        req.endDate = this.formatDate(range[1]);
      }
    }

    return req;
  });

  // ─── Month options for MTD select ───────────────────────
  monthOptions = this.generateMonthOptions();

  ngOnInit(): void {
    this.loadDashboard();
  }

  onViewModeChange(): void {
    this.loadDashboard();
  }

  onMonthChange(): void {
    if (this.viewMode() === 'MTD') {
      this.loadDashboard();
    }
  }

  onCustomRangeChange(dates: [Date, Date] | null): void {
    this.customRange.set(dates);
    if (dates && dates[0] && dates[1]) {
      this.loadDashboard();
    }
  }

  loadDashboard(): void {
    const req = this.dashboardRequest();

    // Skip if CUSTOM mode but no valid range
    if (req.viewMode === 'CUSTOM' && (!req.startDate || !req.endDate)) {
      return;
    }

    this.loading.set(true);
    resetCollectorColors();

    forkJoin({
      productivity: this.dashboardService.getProductivity(req),
      collectedAmount: this.dashboardService.getCollectedAmount(req),
      collectorAssignment: this.dashboardService.getCollectorAssignment(req),
      dailyPerformance: this.dashboardService.getDailyPerformance(req),
      accountStatus: this.dashboardService.getAccountStatus(req)
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (result) => {
          this.productivityData.set(result.productivity);
          this.collectedAmountData.set(result.collectedAmount);
          this.collectorAssignmentData.set(result.collectorAssignment);
          this.dailyPerformanceData.set(result.dailyPerformance);
          this.accountStatusData.set(result.accountStatus);
          this.loading.set(false);
        },
        error: () => {
          this.loading.set(false);
        }
      });
  }

  exportProductivity(): void {
    const req = this.dashboardRequest();
    this.exporting.set(true);
    this.dashboardService.exportProductivity(req)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (blob) => {
          const url = URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = url;
          a.download = 'productivity_dashboard.csv';
          a.click();
          URL.revokeObjectURL(url);
          this.exporting.set(false);
        },
        error: () => {
          this.exporting.set(false);
        }
      });
  }

  // ─── Helpers ────────────────────────────────────────────
  private getCurrentMonth(): string {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`;
  }

  private formatDate(d: Date): string {
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  private generateMonthOptions(): { label: string; value: string }[] {
    const options: { label: string; value: string }[] = [];
    const now = new Date();
    for (let i = 0; i < 12; i++) {
      const d = new Date(now.getFullYear(), now.getMonth() - i, 1);
      const val = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
      options.push({ label: val, value: val });
    }
    return options;
  }
}
