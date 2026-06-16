import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getOutsoureInfo = http.get(`${localUrl}/outsourcing/info`, ({ request }) => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      outsource: {
        currentOutsourcingCompany: '卓越法律咨询有限公司',
        commitment: '6个月内回款50%',
        currentHand: '高级专员-赵六',
        placDate: '2021-09-01T09:54:43.000+00:00',
        dueDate: '2021-09-01T09:54:43.000+00:00',
        placAmount: '258000.75',
        ContactPhone: '021-88886666',
        AssignOverdueDD: '91',
        AssignPerson: '系统自动分配'
      },
      outsourceHis: [
        {
          company: '初步催收服务部',
          commitment: '30天内联系客户',
          hand: '初级催收员-孙七',
          placDate: '2021-09-01T09:54:43.000+00:00',
          dueDate: '2021-09-01T09:54:43.000+00:00',
          placAmount: '258000.75',
          AssignOverdueDD: '1',
          AssignPerson: '系统'
        },
        {
          company: '深度催收解决方案',
          commitment: '90天内回款30%',
          hand: '中级专员-周八',
          placDate: '2021-09-01T09:54:43.000+00:00',
          dueDate: '2021-09-01T09:54:43.000+00:00',
          placAmount: '258000.75',
          AssignOverdueDD: '34',
          AssignPerson: '李经理'
        }
      ],
      Power: 'Y' 
     } 
    });
});


export const getOutsoureInfoRequest = [getOutsoureInfo];