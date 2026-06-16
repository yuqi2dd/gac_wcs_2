import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const getAccountCardList = http.get(`${localUrl}/contract/card/list`, ({ request }) => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "caseId": "15821905938793626810",
      "outList": [
        {
          "crdnbr": "5124112833155289",
          "crdacct": "178109535201554663",
          "crdcustnm": "张武",
          "crdcust": "456789123",
          "crdbank": "WLVB",
          "crdpdtnbr": "金卡"
        },
        {
          "crdnbr": "6225881234567890",
          "crdacct": "178109535201554664",
          "crdcustnm": "李静",
          "crdcust": "310101199001015678",
          "crdbank": "ICBC",
          "crdpdtnbr": "白金卡"
        },
        {
          "crdnbr": "4367421098765432",
          "crdacct": "178109535201554665",
          "crdcustnm": "王强",
          "crdcust": "440305198512128765",
          "crdbank": "CCB",
          "crdpdtnbr": "钻石卡"
        },
        {
          "crdnbr": "5217880123456789",
          "crdacct": "178109535201554666",
          "crdcustnm": "赵敏",
          "crdcust": "110102199203031234",
          "crdbank": "ABC",
          "crdpdtnbr": "普通卡"
        }
      ]
    }
  });
});

const getAccountCardDetail = http.get(`${localUrl}/contract/card/detail`, ({ request }) => {
  const url = new URL(request.url);
  const accountId = url.searchParams.get('accountId');
  
  // 模拟不同卡号的详细信息
  const cardDetails: Record<string, any> = {
    "178109535201554663": {
      "crdnbr": "5124112833155289",
      "crdacct": "178109535201554663",
      "crdcustnm": "张武",
      "crdcust": "456789123",
      "crdbank": "WLVB",
      "crdembl1": "ZhangWu",
      "crdpinbase": "PIN验证",
      "crdnewnbr": "5124112833100000",
      "crdfirstopendt": "2020-01-15",
      "crdexpdte": "2025-12-31",
      "crddtmemb": "2024-01-15",
      "crdprvblk": "正常",
      "crdprvbldt": "2023-06-10",
      "crdprvbdte": "2023-07-10",
      "crdfmtid": "FMT001",
      "cardcpgcde": "ACT2024001",
      "crdpdtnbr": "金卡",
      "cardsrccde": "SRC001",
      "crdabuser": "USR001",
      "crdblkdte": "2024-06-15"
    },
    "178109535201554664": {
      "crdnbr": "6225881234567890",
      "crdacct": "178109535201554664",
      "crdcustnm": "李静",
      "crdcust": "310101199001015678",
      "crdbank": "ICBC",
      "crdembl1": "LiJing",
      "crdpinbase": "指纹验证",
      "crdnewnbr": "6225881234500000",
      "crdfirstopendt": "2019-05-20",
      "crdexpdte": "2026-05-31",
      "crddtmemb": "2023-05-20",
      "crdprvblk": "正常",
      "crdprvbldt": "2022-08-15",
      "crdprvbdte": "2022-09-15",
      "crdfmtid": "FMT002",
      "cardcpgcde": "ACT2023002",
      "crdpdtnbr": "白金卡",
      "cardsrccde": "SRC002",
      "crdabuser": "USR002",
      "crdblkdte": "2023-11-20"
    },
    "178109535201554665": {
      "crdnbr": "4367421098765432",
      "crdacct": "178109535201554665",
      "crdcustnm": "王强",
      "crdcust": "440305198512128765",
      "crdbank": "CCB",
      "crdembl1": "WangQiang",
      "crdpinbase": "人脸识别",
      "crdnewnbr": "4367421098700000",
      "crdfirstopendt": "2018-08-10",
      "crdexpdte": "2028-08-31",
      "crddtmemb": "2024-08-10",
      "crdprvblk": "冻结",
      "crdprvbldt": "2024-01-05",
      "crdprvbdte": "2024-02-05",
      "crdfmtid": "FMT003",
      "cardcpgcde": "ACT2022003",
      "crdpdtnbr": "钻石卡",
      "cardsrccde": "SRC003",
      "crdabuser": "USR003",
      "crdblkdte": "2024-03-18"
    },
    "178109535201554666": {
      "crdnbr": "5217880123456789",
      "crdacct": "178109535201554666",
      "crdcustnm": "赵敏",
      "crdcust": "110102199203031234",
      "crdbank": "ABC",
      "crdembl1": "ZhaoMin",
      "crdpinbase": "短信验证",
      "crdnewnbr": "5217880123400000",
      "crdfirstopendt": "2021-03-25",
      "crdexpdte": "2026-03-31",
      "crddtmemb": "2025-03-25",
      "crdprvblk": "正常",
      "crdprvbldt": "2023-12-10",
      "crdprvbdte": "2024-01-10",
      "crdfmtid": "FMT004",
      "cardcpgcde": "ACT2024004",
      "crdpdtnbr": "普通卡",
      "cardsrccde": "SRC004",
      "crdabuser": "USR004",
      "crdblkdte": "2024-10-05"
    }
  };
  
  // 默认返回第一个卡的详情，如果找不到对应的accountId
  const detail = cardDetails[accountId || "178109535201554663"] || cardDetails["178109535201554663"];
  
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "allList": detail
    }
  });
});

export const accountCard = [getAccountCardList, getAccountCardDetail];

