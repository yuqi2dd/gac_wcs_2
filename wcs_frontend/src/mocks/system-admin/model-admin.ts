import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const modelTypeOptions = [
  {
    modelTypeId: 'MT000001',
    modeltypeName: 'System Management',
    modeltypeNameEn: 'System',
    modeltypeNameI18N: 'System Management'
  },
  {
    modelTypeId: 'MT000002',
    modeltypeName: 'Collection Management',
    modeltypeNameEn: 'Collection',
    modeltypeNameI18N: 'Collection Management'
  }
];

const modelTypeList = http.post(`${localUrl}/model-type/query`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      pageIndex: 1,
      pageSize: 10,
      total: 2,
      pages: 1,
      list: [
        {
          ...modelTypeOptions[0],
          isvalid: 'Y',
          icon: 'setting',
          sort: 1
        },
        {
          ...modelTypeOptions[1],
          isvalid: 'Y',
          icon: 'profile',
          sort: 2
        }
      ]
    }
  });
});

const modelTypeDetail = http.get(`${localUrl}/model-type/detail/:modelTypeId`, ({ params }) => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      modelTypeId: params['modelTypeId'],
      modeltypeName: 'System Management',
      modeltypeNameEn: 'System',
      modeltypeNameI18N: 'System Management',
      isvalid: 'Y',
      icon: 'setting',
      sort: 1
    }
  });
});

const modelTypeOptionList = http.get(`${localUrl}/model-type/options`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: modelTypeOptions
  });
});

const modelTypeCreate = http.post(`${localUrl}/model-type/create`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const modelTypeUpdate = http.put(`${localUrl}/model-type/update/:modelTypeId`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const modelTypeDelete = http.delete(`${localUrl}/model-type/delete/:modelTypeId`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const modelList = http.post(`${localUrl}/model/query`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      pageIndex: 1,
      pageSize: 10,
      total: 2,
      pages: 1,
      list: [
        {
          modelId: 'MO000001',
          modelTypeId: 'MT000001',
          modelTypeName: 'System Management',
          modelTypeNameEn: 'System',
          modelTypeNameI18N: 'System Management',
          modelName: 'User Management',
          modelNameEng: 'User',
          modelUrl: '/default/system/user',
          modelKey: 'user',
          icon: 'user'
        },
        {
          modelId: 'MO000002',
          modelTypeId: 'MT000001',
          modelTypeName: 'System Management',
          modelTypeNameEn: 'System',
          modelTypeNameI18N: 'System Management',
          modelName: 'Role Management',
          modelNameEng: 'Role',
          modelUrl: '/default/system/role-manager',
          modelKey: 'role',
          icon: 'team'
        }
      ]
    }
  });
});

const modelDetail = http.get(`${localUrl}/model/detail/:modelId`, ({ params }) => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data: {
      modelId: params['modelId'],
      modelTypeId: 'MT000001',
      modelTypeName: 'System Management',
      modelTypeNameEn: 'System',
      modelTypeNameI18N: 'System Management',
      modelName: 'User Management',
      modelNameEng: 'User',
      modelUrl: '/default/system/user',
      modelKey: 'user',
      icon: 'user'
    }
  });
});

const modelCreate = http.post(`${localUrl}/model/create`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const modelUpdate = http.put(`${localUrl}/model/update/:modelId`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

const modelDelete = http.delete(`${localUrl}/model/delete/:modelId`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: null });
});

export const modelAdmin = [
  modelTypeList,
  modelTypeDetail,
  modelTypeOptionList,
  modelTypeCreate,
  modelTypeUpdate,
  modelTypeDelete,
  modelList,
  modelDetail,
  modelCreate,
  modelUpdate,
  modelDelete
];
