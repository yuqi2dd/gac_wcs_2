import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'yn',
  standalone: true // CLI 會自動加上這個，表示這是一個獨立的 Pipe
})
export class YnPipe implements PipeTransform {

  /**
   * Transforms a numeric value (0 or 1) into 'Y' or 'N'.
   * @param value The number to transform (0 for 'Y', 1 for 'N').
   * @param args Optional arguments (not used here).
   * @returns 'Y', 'N', or an empty string if the input is invalid.
   */
  transform(value: number | null | undefined, ...args: unknown[]): 'Y' | 'N' | '' {
    switch (value) {
      case 0:
        return 'Y';
      case 1:
        return 'N';
      default:
        // 處理 null, undefined 或其他非預期情況
        return '';
    }
  }

}
