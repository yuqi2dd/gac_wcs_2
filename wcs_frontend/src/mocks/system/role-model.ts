import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const roleModels = http.get(`${localUrl}/role/:roleId/models`, ({ params }) => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: [
      {
        modelId: 'MO000001',
        modelName: '用户管理',
        modelNameEng: 'User'
      },
      {
        modelId: 'MO000002',
        modelName: '角色管理',
        modelNameEng: 'Role'
      }
    ],
    roleId: params['roleId']
  });
});

const updateRoleModels = http.put(`${localUrl}/role/:roleId/models`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

export const roleModel = [roleModels, updateRoleModels];
