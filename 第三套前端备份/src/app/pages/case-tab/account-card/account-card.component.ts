import { Component, input, signal, effect, inject, ChangeDetectionStrategy, viewChild, TemplateRef, AfterViewInit, ChangeDetectorRef } from '@angular/core';

import { DataListComponent } from '@shared/components/data-list/data-list.component';
import { DataTableComponent } from '@shared/components/data-table/data-table.component';
import { TranslatePipe } from '@shared/pipes/translate.pipe';

import { NzButtonModule } from 'ng-zorro-antd/button';

import { accountCardDetailTableConfig, cardListTableConfig } from './account-card-table.config';
import { AccountCardService } from './account-card.service';

@Component({
  selector: 'app-account-card',
  templateUrl: './account-card.component.html',
  styleUrls: ['./account-card.component.less'],
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [NzButtonModule, TranslatePipe, DataTableComponent, DataListComponent]
})
export class AccountCardComponent implements AfterViewInit {
  private accountCardService = inject(AccountCardService);
  private cdr = inject(ChangeDetectorRef);

  accountId = input<string>('');
  caseId = input<string>('');

  // 表格配置
  readonly accountCardDetailTableConfig = accountCardDetailTableConfig;

  // 卡片列表表格配置
  readonly cardListTableConfig = cardListTableConfig;

  // 模板引用
  cardNumberTpl = viewChild<TemplateRef<any>>('cardNumberTpl');

  ngAfterViewInit(): void {
    // 在视图初始化后添加卡号列的自定义模板
    const cardNumberTemplate = this.cardNumberTpl();
    if (cardNumberTemplate && this.cardListTableConfig.headers[0]) {
      this.cardListTableConfig.headers[0].tdTemplate = cardNumberTemplate;
    }
    this.cdr.detectChanges();
  }

  // 卡片列表
  cardList = signal<any[]>([]);

  // 卡片详细信息
  cardDetail = signal<any>({});

  constructor() {
    // 使用 effect 监听输入参数变化，自动加载数据
    effect(() => {
      const accountId = this.accountId();
      const caseId = this.caseId();

      if (accountId && caseId) {
        this.loadCardList(accountId, caseId);
        this.loadCardDetail(accountId, caseId);
      }
    });
  }

  // 加载卡片列表
  private loadCardList(accountId: string, caseId: string): void {
    this.accountCardService.getAccountCardList(accountId, caseId).subscribe({
      next: data => {
        if (data?.outList) {
          this.cardList.set(data.outList);
        }
      },
      error: (error: any) => {
        console.error('加载账户卡片列表失败:', error);
      }
    });
  }

  // 加载卡片详细信息
  private loadCardDetail(accountId: string, caseId: string): void {
    this.accountCardService.getAccountCardDetail(accountId, caseId).subscribe({
      next: data => {
        if (data?.allList) {
          this.cardDetail.set({
            crdnbr: data.allList.crdnbr,
            crdacct: data.allList.crdacct,
            crdcustnm: data.allList.crdcustnm,
            crdcust: data.allList.crdcust,
            crdbank: data.allList.crdbank,
            crdembl1: data.allList.crdembl1,
            crdpinbase: data.allList.crdpinbase,
            crdnewnbr: data.allList.crdnewnbr,
            crdfirstopendt: data.allList.crdfirstopendt,
            crdexpdte: data.allList.crdexpdte,
            crddtmemb: data.allList.crddtmemb,
            crdprvblk: data.allList.crdprvblk,
            crdprvbldt: data.allList.crdprvbldt,
            crdprvbdte: data.allList.crdprvbdte,
            crdfmtid: data.allList.crdfmtid,
            cardcpgcde: data.allList.cardcpgcde,
            crdpdtnbr: data.allList.crdpdtnbr,
            cardsrccde: data.allList.cardsrccde,
            crdabuser: data.allList.crdabuser,
            crdblkdte: data.allList.crdblkdte
          });
        }
      },
      error: (error: any) => {
        console.error('加载账户卡片信息失败:', error);
      }
    });
  }

  // 点击卡号，加载该卡的详细信息
  onCardClick(cardNumber: string): void {
    const card = this.cardList().find(c => c.crdnbr === cardNumber);
    if (card) {
      this.cardDetail.set({
        crdnbr: card.crdnbr,
        crdacct: card.crdacct,
        crdcustnm: card.crdcustnm,
        crdcust: card.crdcust,
        crdbank: card.crdbank,
        crdembl1: '',
        crdpinbase: '',
        crdnewnbr: '',
        crdfirstopendt: '',
        crdexpdte: '',
        crddtmemb: '',
        crdprvblk: '',
        crdprvbldt: '',
        crdprvbdte: '',
        crdfmtid: '',
        cardcpgcde: '',
        crdpdtnbr: card.crdpdtnbr,
        cardsrccde: '',
        crdabuser: '',
        crdblkdte: ''
      });

      // 如果需要从后端加载详细信息，可以调用服务
      // 这里假设需要根据卡号获取更详细的信息
      const accountId = this.accountId();
      const caseId = this.caseId();
      if (accountId && caseId) {
        // 可以传递卡号作为参数来获取特定卡的详细信息
        this.loadCardDetailByCardNumber(accountId, caseId, cardNumber);
      }
    }
  }

  // 根据卡号加载详细信息（如果后端支持）
  private loadCardDetailByCardNumber(accountId: string, caseId: string, cardNumber: string): void {
    // 这里可以调用具体的API获取卡的详细信息
    // 暂时使用通用的详情接口
    this.accountCardService.getAccountCardDetail(accountId, caseId).subscribe({
      next: data => {
        if (data?.allList && data.allList.crdnbr === cardNumber) {
          this.cardDetail.set({
            crdnbr: data.allList.crdnbr,
            crdacct: data.allList.crdacct,
            crdcustnm: data.allList.crdcustnm,
            crdcust: data.allList.crdcust,
            crdbank: data.allList.crdbank,
            crdembl1: data.allList.crdembl1,
            crdpinbase: data.allList.crdpinbase,
            crdnewnbr: data.allList.crdnewnbr,
            crdfirstopendt: data.allList.crdfirstopendt,
            crdexpdte: data.allList.crdexpdte,
            crddtmemb: data.allList.crddtmemb,
            crdprvblk: data.allList.crdprvblk,
            crdprvbldt: data.allList.crdprvbldt,
            crdprvbdte: data.allList.crdprvbdte,
            crdfmtid: data.allList.crdfmtid,
            cardcpgcde: data.allList.cardcpgcde,
            crdpdtnbr: data.allList.crdpdtnbr,
            cardsrccde: data.allList.cardsrccde,
            crdabuser: data.allList.crdabuser,
            crdblkdte: data.allList.crdblkdte
          });
        }
      },
      error: (error: any) => {
        console.error('加载卡片详细信息失败:', error);
      }
    });
  }
}
