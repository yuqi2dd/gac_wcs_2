import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const outboundPhone = http.post(`${localUrl}/wcs/agentphone/agentphone/view-list`, () => {
  return HttpResponse.json({
    code: 200,
    message: 'SUCCESS',
    data:
    {
list: [
  { sapId: "d1a5f6b2-3c4e-11ee-b2b3-0242ac120002", phoneNo: "110", isValid: "0", updateUserId: "FerdieRubio", updateDt: "2026-12-27" },
  { sapId: "e2b6f7a3-4d5f-12ff-c3d4-0352bd220003", phoneNo: "120", isValid: "0", updateUserId: "Renee", updateDt: "2015-01-07" },
  { sapId: "f3c7a8b4-5e60-23aa-d4e5-1463ce330004", phoneNo: "130", isValid: "0", updateUserId: "AlexKim", updateDt: "2024-03-18" },
  { sapId: "a4d8b9c5-6f71-34bb-e5f6-2574df440005", phoneNo: "140", isValid: "0", updateUserId: "MiaChen", updateDt: "2023-11-02" },
  { sapId: "b5e9cad6-7082-45cc-f6a7-3685ef550006", phoneNo: "150", isValid: "0", updateUserId: "JonLee", updateDt: "2022-07-09" },
  { sapId: "c6fabbd7-8193-56dd-07b8-4796f0560007", phoneNo: "160", isValid: "0", updateUserId: "SaraZhang", updateDt: "2021-05-21" },
  { sapId: "d7abcde8-92a4-67ee-18c9-58a7f0670008", phoneNo: "170", isValid: "0", updateUserId: "TomWang", updateDt: "2020-02-14" },
  { sapId: "e8b9cdef-a3b5-78ff-29da-69b8f0780009", phoneNo: "180", isValid: "0", updateUserId: "LiuQi", updateDt: "2019-09-30" },
  { sapId: "f9cadfe0-b4c6-89aa-3b0c-70c9f0900010", phoneNo: "190", isValid: "0", updateUserId: "GraceYu", updateDt: "2018-04-12" },
  { sapId: "a0b1c2d3-e4f5-60a7-b8c9-1d2e3f405060", phoneNo: "200", isValid: "0", updateUserId: "ChrisLee", updateDt: "2017-08-05" }
  ],
    pageIndex: 1,
    pageSize: 10,
    pages: 1,
    total: 10
    }

  });
});
// const preAddReportCategory = http.post(`${localUrl}/agentphone/pre-add`, () => {
//   return HttpResponse.json({ code: 200, message: 'SUCCESS', data:{}})
// });

const detailOutboundPhone = http.get(`${localUrl}/wcs/agentphone/agentphone/detail/"0000000001"`, () => {
  return HttpResponse.json({ code: 200, message: 'SUCCESS', data: {
    outboundPhone: {
      sapId: "0000000001",
      phoneNo: '110',
      isValid: 0,
      updateUserId: 'FerdieRubio',
      updateDt: '2026-12-27'
    }
  } });
});

export const MockOutboundPhone = [outboundPhone, detailOutboundPhone];
