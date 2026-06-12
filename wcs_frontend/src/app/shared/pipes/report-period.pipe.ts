import { Pipe, PipeTransform } from '@angular/core';

// 定義此 Pipe 專用的類型
interface ReportPeriodMapping {
  reportPeriod: string;
  reportPeriodName: string;
}

@Pipe({
  name: 'reportPeriod',
  standalone: true,
})
export class ReportPeriodPipe implements PipeTransform {
  /**
   * 根據 reportPeriod 和一個對照表，轉換為 reportPeriodName
   * @param periodId 要轉換的 ID (例如 '0', '1')
   * @param mappingArray 包含所有週期對應關係的陣列
   * @returns 對應的 reportPeriodName (如 'dailyReport')，如果找不到則返回原始 ID
   */
  transform(periodId: string | null | undefined, mappingArray: ReportPeriodMapping[] | null | undefined): string {
    if (!periodId || !mappingArray) {
      return periodId || '';
    }

    const foundPeriod = mappingArray.find(item => item.reportPeriod === periodId);

    return foundPeriod ? foundPeriod.reportPeriodName : periodId;
  }
}
