import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';


const getTaskStatistics = http.post(`${localUrl}/task/monitor/task-statistics`, () => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": [
      {
        "id": "PRE_OUTSOC",
        "pid": "0",
        "name": "To Be Outsourced",
        "field1": 16,
        "field2": 1,
        "field3": 0,
        "field4": 15
      },
      {
        "id": "RAMG_01-30",
        "pid": "0",
        "name": "RAMG OD 1-30 Bucket",
        "field1": 49,
        "field2": 20,
        "field3": 2,
        "field4": 27
      },
      {
        "id": "RAMG-DISPT",
        "pid": "0",
        "name": "RAMG Disputes Bucket",
        "field1": 19,
        "field2": 18,
        "field3": 1,
        "field4": 0
      },
      {
        "id": "PRE_WRTOFF",
        "pid": "0",
        "name": "Pre-Write-Off Queque",
        "field1": 18,
        "field2": 18,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "RAMG-INTTL",
        "pid": "0",
        "name": "RAMG Team leader Bucket",
        "field1": 4,
        "field2": 4,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "NO_MATCHED",
        "pid": "0",
        "name": "No Match Bucket",
        "field1": 8,
        "field2": 0,
        "field3": 0,
        "field4": 8
      },
      {
        "id": "CBSG90-119",
        "pid": "0",
        "name": "CBSG90-119 Bucket",
        "field1": 4,
        "field2": 4,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "ECAECAECAE",
        "pid": "0",
        "name": "DWAN",
        "field1": 5,
        "field2": 4,
        "field3": 0,
        "field4": 1
      },
      {
        "id": "LIT_INTRNL",
        "pid": "0",
        "name": "Internal Litigation",
        "field1": 26,
        "field2": 14,
        "field3": 8,
        "field4": 4
      },
      {
        "id": "PRE_LITIGA",
        "pid": "0",
        "name": "To be Litigation",
        "field1": 8,
        "field2": 0,
        "field3": 0,
        "field4": 8
      },
      {
        "id": "CBSG_60-89",
        "pid": "0",
        "name": "CBSG_60-89 Bucket",
        "field1": 2,
        "field2": 1,
        "field3": 0,
        "field4": 1
      },
      {
        "id": "CBSG_30-59",
        "pid": "0",
        "name": "CBSG_30-59 Bucket",
        "field1": 3,
        "field2": 2,
        "field3": 1,
        "field4": 0
      },
      {
        "id": "CBSG-DISPT",
        "pid": "0",
        "name": "CBSG Disputes Bucket",
        "field1": 12,
        "field2": 0,
        "field3": 4,
        "field4": 8
      },
      {
        "id": "CBSG_01-29",
        "pid": "0",
        "name": "CBSG_01-29 Bucket",
        "field1": 5,
        "field2": 1,
        "field3": 0,
        "field4": 4
      },
      {
        "id": "CBS120-149",
        "pid": "0",
        "name": "CBS120-149 Bucket",
        "field1": 4,
        "field2": 4,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "RAM151-180",
        "pid": "0",
        "name": "RAM151-180 Bucket",
        "field1": 1,
        "field2": 1,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "DIS0000000",
        "pid": "PRE_OUTSOC",
        "name": "DIS0000000",
        "field1": 16,
        "field2": 1,
        "field3": 0,
        "field4": 15
      },
      {
        "id": "DIS0000000",
        "pid": "RAMG_01-30",
        "name": "DIS0000000",
        "field1": 49,
        "field2": 20,
        "field3": 2,
        "field4": 27
      },
      {
        "id": "OUT2000000",
        "pid": "RAMG-DISPT",
        "name": "OUT2000000",
        "field1": 3,
        "field2": 3,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "OUT9000995",
        "pid": "RAMG-DISPT",
        "name": "OUT9000995",
        "field1": 16,
        "field2": 15,
        "field3": 1,
        "field4": 0
      },
      {
        "id": "DIS0000000",
        "pid": "PRE_WRTOFF",
        "name": "DIS0000000",
        "field1": 18,
        "field2": 18,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "OUT9000996",
        "pid": "RAMG-INTTL",
        "name": "OUT9000996",
        "field1": 4,
        "field2": 4,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "OUT1000000",
        "pid": "NO_MATCHED",
        "name": "OUT1000000",
        "field1": 8,
        "field2": 0,
        "field3": 0,
        "field4": 8
      },
      {
        "id": "OUT9000090",
        "pid": "CBSG90-119",
        "name": "OUT9000090",
        "field1": 4,
        "field2": 4,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "OUT9000993",
        "pid": "ECAECAECAE",
        "name": "OUT9000993",
        "field1": 5,
        "field2": 4,
        "field3": 0,
        "field4": 1
      },
      {
        "id": "OUT9000999",
        "pid": "LIT_INTRNL",
        "name": "OUT9000999",
        "field1": 26,
        "field2": 14,
        "field3": 8,
        "field4": 4
      },
      {
        "id": "DIS0000000",
        "pid": "PRE_LITIGA",
        "name": "DIS0000000",
        "field1": 8,
        "field2": 0,
        "field3": 0,
        "field4": 8
      },
      {
        "id": "OUT9000991",
        "pid": "CBSG_60-89",
        "name": "OUT9000991",
        "field1": 1,
        "field2": 1,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "OUT9000090",
        "pid": "CBSG_30-59",
        "name": "OUT9000090",
        "field1": 2,
        "field2": 1,
        "field3": 1,
        "field4": 0
      },
      {
        "id": "OUT1000000",
        "pid": "CBSG-DISPT",
        "name": "OUT1000000",
        "field1": 12,
        "field2": 0,
        "field3": 4,
        "field4": 8
      },
      {
        "id": "OUT9000090",
        "pid": "CBSG_01-29",
        "name": "OUT9000090",
        "field1": 2,
        "field2": 0,
        "field3": 0,
        "field4": 2
      },
      {
        "id": "OUT9000993",
        "pid": "CBS120-149",
        "name": "OUT9000993",
        "field1": 4,
        "field2": 4,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "OUT9000991",
        "pid": "CBSG_01-29",
        "name": "OUT9000991",
        "field1": 3,
        "field2": 1,
        "field3": 0,
        "field4": 2
      },
      {
        "id": "OUT9000090",
        "pid": "CBSG_60-89",
        "name": "OUT9000090",
        "field1": 1,
        "field2": 0,
        "field3": 0,
        "field4": 1
      },
      {
        "id": "OUT9000994",
        "pid": "RAM151-180",
        "name": "OUT9000994",
        "field1": 1,
        "field2": 1,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "OUT9000991",
        "pid": "CBSG_30-59",
        "name": "OUT9000991",
        "field1": 1,
        "field2": 1,
        "field3": 0,
        "field4": 0
      },
      {
        "id": null,
        "pid": "DIS0000000",
        "name": null,
        "field1": 16,
        "field2": 1,
        "field3": 0,
        "field4": 15
      },
      {
        "id": "TinaRodriguez",
        "pid": "DIS0000000",
        "name": "TinaRodriguez",
        "field1": 23,
        "field2": 0,
        "field3": 0,
        "field4": 23
      },
      {
        "id": "zhangaa",
        "pid": "DIS0000000",
        "name": "zhangaa",
        "field1": 26,
        "field2": 20,
        "field3": 2,
        "field4": 4
      },
      {
        "id": null,
        "pid": "OUT2000000",
        "name": null,
        "field1": 3,
        "field2": 3,
        "field3": 0,
        "field4": 0
      },
      {
        "id": null,
        "pid": "OUT9000995",
        "name": null,
        "field1": 16,
        "field2": 15,
        "field3": 1,
        "field4": 0
      },
      {
        "id": null,
        "pid": "DIS0000000",
        "name": null,
        "field1": 18,
        "field2": 18,
        "field3": 0,
        "field4": 0
      },
      {
        "id": null,
        "pid": "OUT9000996",
        "name": null,
        "field1": 4,
        "field2": 4,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "CharlesSantiago",
        "pid": "OUT1000000",
        "name": "CharlesSantiago",
        "field1": 7,
        "field2": 0,
        "field3": 0,
        "field4": 7
      },
      {
        "id": "LiendyLista",
        "pid": "OUT9000090",
        "name": "LiendyLista",
        "field1": 4,
        "field2": 4,
        "field3": 0,
        "field4": 0
      },
      {
        "id": null,
        "pid": "OUT9000993",
        "name": null,
        "field1": 5,
        "field2": 4,
        "field3": 0,
        "field4": 1
      },
      {
        "id": "fj",
        "pid": "OUT9000999",
        "name": "fj",
        "field1": 20,
        "field2": 8,
        "field3": 8,
        "field4": 4
      },
      {
        "id": null,
        "pid": "DIS0000000",
        "name": null,
        "field1": 8,
        "field2": 0,
        "field3": 0,
        "field4": 8
      },
      {
        "id": "CydrilArcilla",
        "pid": "OUT9000999",
        "name": "CydrilArcilla",
        "field1": 6,
        "field2": 6,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "NOTMATCH_U",
        "pid": "OUT9000991",
        "name": "NOTMATCH_U",
        "field1": 1,
        "field2": 1,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "LiendyLista",
        "pid": "OUT9000090",
        "name": "LiendyLista",
        "field1": 2,
        "field2": 1,
        "field3": 1,
        "field4": 0
      },
      {
        "id": null,
        "pid": "OUT1000000",
        "name": null,
        "field1": 12,
        "field2": 0,
        "field3": 4,
        "field4": 8
      },
      {
        "id": "LiendyLista",
        "pid": "OUT9000090",
        "name": "LiendyLista",
        "field1": 2,
        "field2": 0,
        "field3": 0,
        "field4": 2
      },
      {
        "id": "JunavelAbesado",
        "pid": "OUT9000993",
        "name": "JunavelAbesado",
        "field1": 4,
        "field2": 4,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "NOTMATCH_U",
        "pid": "OUT9000991",
        "name": "NOTMATCH_U",
        "field1": 3,
        "field2": 1,
        "field3": 0,
        "field4": 2
      },
      {
        "id": "LiendyLista",
        "pid": "OUT9000090",
        "name": "LiendyLista",
        "field1": 1,
        "field2": 0,
        "field3": 0,
        "field4": 1
      },
      {
        "id": "zx",
        "pid": "OUT1000000",
        "name": "zx",
        "field1": 1,
        "field2": 0,
        "field3": 0,
        "field4": 1
      },
      {
        "id": "AnaluPadugar",
        "pid": "OUT9000994",
        "name": "AnaluPadugar",
        "field1": 1,
        "field2": 1,
        "field3": 0,
        "field4": 0
      },
      {
        "id": "NOTMATCH_U",
        "pid": "OUT9000991",
        "name": "NOTMATCH_U",
        "field1": 1,
        "field2": 1,
        "field3": 0,
        "field4": 0
      }
    ]
  });
});

export const taskStatistics = [getTaskStatistics];
