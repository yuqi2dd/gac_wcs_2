import { Pipe, PipeTransform } from '@angular/core';

// 定義對照表單個物件的類型，增加程式碼健壯性
interface ReportTypeMapping {
  reportTypeId: string;
  reportTypeName: string;
}

@Pipe({
  name: 'reportType',
  standalone: true,
})
export class ReportTypePipe implements PipeTransform {
  /**
   * 根據 reportTypeId 和一個對照表，轉換為 reportTypeName
   * @param typeId 要轉換的 ID (例如 '1001')
   * @param mappingArray 包含所有類型對應關係的陣列
   * @returns 對應的 reportTypeName，如果找不到則返回原始 ID
   */
  transform(typeId: string | null | undefined, mappingArray: ReportTypeMapping[] | null | undefined): string {
    // 處理無效輸入的邊界情況
    if (!typeId || !mappingArray || mappingArray.length === 0) {
      return typeId || ''; // 如果 typeId 是 null/undefined，返回空字串
    }

    // 使用 find 方法在對照表中尋找匹配項
    const foundType = mappingArray.find(item => item.reportTypeId === typeId);

    // 如果找到了，返回其名稱；否則，返回原始 ID 作為備用顯示
    return foundType ? foundType.reportTypeName : typeId;
  }
}
