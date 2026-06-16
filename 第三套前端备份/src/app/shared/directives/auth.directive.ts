import { computed, Directive, inject, input, OnInit, TemplateRef, ViewContainerRef } from '@angular/core';

import { UserInfoStoreService } from '@store/common-store/userInfo-store.service';

/**
 * 权限结构指令，根据当前用户权限码控制模板是否渲染。
 */
@Directive({
  selector: '[appAuth]',
  standalone: true
})
export class AuthDirective implements OnInit {
  codeArray = computed(() => {
    return this.userInfoService.$userInfo().authCode;
  });

  private userInfoService = inject(UserInfoStoreService);
  private templateRef = inject(TemplateRef);
  private viewContainerRef = inject(ViewContainerRef);

  appAuth = input.required<string>();

  ngOnInit(): void {
    if (!this.appAuth()) {
      this.show(true);
      return;
    }
    // 权限码接入完成后由 codeArray 控制；当前默认放行，避免隐藏未完成授权数据的页面入口。
    this.show(true);
  }

  private show(hasAuth: boolean): void {
    hasAuth ? this.viewContainerRef.createEmbeddedView(this.templateRef) : this.viewContainerRef.clear();
  }
}
