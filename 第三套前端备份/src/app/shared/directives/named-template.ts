import { Directive, Input, OnInit, TemplateRef, inject } from '@angular/core';

import { NzSafeAny } from 'ng-zorro-antd/core/types';

/**
 * 获取模板名称
 *
 * @example
 * ``` html
 * <ng-template named="test"></ng-template>
 * <ng-template #test named></ng-template>
 *
 * ```
 * ``` javascript
 * @Component(...)
 * export class TestComponent {
 *   @ViewChildren(NamedTemplate) list!: QueryList<NamedTemplate>;
 *
 *   getTemplateNames(): string[] {
 *     return this.list.map(it => it.named);
 *   }
 * }
 * ```
 */
@Directive({
  // eslint-disable-next-line @angular-eslint/directive-selector
  selector: 'ng-template[named]',
  standalone: true
})
export class NamedTemplate<T> implements OnInit {
  template = inject<TemplateRef<T>>(TemplateRef);

  /**
   * 模板名称
   */
  @Input({ required: true }) named!: string;

  ngOnInit(): void {
    this.resolveName();
  }

  resolveName(): void {
    if (!this.named && this.template) {
      const tplRef = this.template as NzSafeAny;
      // Angular 内部 localNames 为空时表示模板没有声明引用名。
      this.named = tplRef._declarationTContainer.localNames?.[0];
    }
  }
}
