import { Injectable } from '@angular/core';

import { Translation } from './i18n.service';

/**
 * XLIFF 2.0 解析器服务
 * 用于解析XLIFF格式的翻译文件
 */
@Injectable({
  providedIn: 'root'
})
export class XliffParserService {
  /**
   * 解析XLIFF 2.0格式的XML字符串
   * @param xmlString XLIFF XML字符串
   * @returns 翻译对象
   */
  parse(xmlString: string): Translation {
    const parser = new DOMParser();
    const xmlDoc = parser.parseFromString(xmlString, 'text/xml');

    // 检查是否有解析错误
    const parserError = xmlDoc.querySelector('parsererror');
    if (parserError) {
      console.error('XLIFF解析错误:', parserError.textContent);
      return {};
    }

    const translations: Translation = {};

    // 获取所有的 unit 元素
    const units = xmlDoc.querySelectorAll('unit');

    units.forEach(unit => {
      const id = unit.getAttribute('id');
      if (!id) return;

      // 获取 target 元素的文本内容，如果没有target则使用source
      const targetElement = unit.querySelector('target');
      const sourceElement = unit.querySelector('source');

      const text = targetElement?.textContent || sourceElement?.textContent || '';

      // 将点分隔的ID转换为嵌套对象
      this.setNestedValue(translations, id, text.trim());
    });

    return translations;
  }

  /**
   * 根据点分隔的键设置嵌套对象的值
   * 例如: '登 录' => { common: { button: { login: 'Login' } } }
   */
  private setNestedValue(obj: any, path: string, value: string): void {
    const keys = path.split('.');
    let current = obj;

    for (let i = 0; i < keys.length - 1; i++) {
      const key = keys[i];
      if (!current[key] || typeof current[key] !== 'object') {
        current[key] = {};
      }
      current = current[key];
    }

    current[keys[keys.length - 1]] = value;
  }

  /**
   * 从URL加载XLIFF文件
   * @param url XLIFF文件的URL
   * @returns Promise<Translation>
   */
  async loadFromUrl(url: string): Promise<Translation> {
    try {
      const response = await fetch(url);
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      const xmlString = await response.text();
      return this.parse(xmlString);
    } catch (error) {
      console.error(`加载XLIFF文件失败: ${url}`, error);
      return {};
    }
  }
}
