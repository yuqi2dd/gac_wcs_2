import { describe, expect, it } from 'vitest';
import { resolveTemplateManagementDefaultPath } from './index';

describe('resolveTemplateManagementDefaultPath', () => {
  it('prefers channel-template-auth over other template pages', () => {
    expect(
      resolveTemplateManagementDefaultPath({
        canViewChannelTemplateAuth: true,
        canViewSmsTemplates: true,
        canViewScriptManagement: true,
      }),
    ).toBe('/template-management/channel-template-auth');
  });

  it('falls back to script-management when only script permission exists', () => {
    expect(
      resolveTemplateManagementDefaultPath({
        canViewChannelTemplateAuth: false,
        canViewSmsTemplates: false,
        canViewScriptManagement: true,
      }),
    ).toBe('/template-management/script-management');
  });
});
