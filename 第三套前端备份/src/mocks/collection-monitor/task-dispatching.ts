import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

// 岗位任务列表接口 - 保持原始报文格式不变
const statlist = http.post(`${localUrl}/task/monitor/statlist`, () => {
  return HttpResponse.json({
    "code" : 200,
    "message" : "OK",
    "data" : {
      "categoryMap" : {
        "AAAAAAAAAA" : "AAAAAAA",
        "CBS120-149" : "CBS120-149 Bucket",
        "CBS150-179" : "CBS150-179 Bucket",
        "CBS180-209" : "CBS180-209 Bucket",
        "CBSG-DISPT" : "CBSG Disputes Bucket",
        "CBSG-TLEAD" : "CBSG Team Leader Bucket",
        "CBSG90-119" : "CBSG90-119 Bucket",
        "CBSG_01-29" : "CBSG_01-29 Bucket",
        "CBSG_210__" : "CBSG_210 Above Bucket",
        "CBSG_30-59" : "CBSG_30-59 Bucket",
        "CBSG_60-89" : "CBSG_60-89 Bucket",
        "ECAECAECAE" : "DWAN",
        "LIT_CLOSED" : "Litigation to closed",
        "LIT_INTRNL" : "Internal Litigation",
        "NO_MATCHED" : "No Match Bucket",
        "PRE_LITIGA" : "To be Litigation",
        "PRE_OUTSOC" : "To Be Outsourced",
        "PRE_WRTOFF" : "Pre-Write-Off Queque",
        "RAM121-150" : "RAM121-150 Bucket",
        "RAM151-180" : "RAM151-180 Bucket",
        "RAM181-210" : "RAM181-210 Bucket",
        "RAMG-DISPT" : "RAMG Disputes Bucket",
        "RAMG-INTTL" : "RAMG Team leader Bucket",
        "RAMG91-120" : "RAMG91-120 Bucket",
        "RAMG_01-30" : "RAMG OD 1-30 Bucket",
        "RAMG_31-60" : "RAMG_31-60 Bucket",
        "RAMG_61-90" : "RAMG_61-90 Bucket"
      },
      "positionMap" : {
        "DIS0000000" : "CBSG Collection Manager-4",
        "DIS0000001" : "CBSG Collection Collector-4",
        "DIS0000002" : "RAMG collector-2",
        "NOTMATCH_P" : "NOTMATCH_P",
        "OUT0000000" : "CBSG Collection Director",
        "OUT1000000" : "CBSG collection manager-1",
        "OUT1010000" : "CBSG collector-2",
        "OUT1010101" : "WriteOff Collection Team",
        "OUT2000000" : "Agent Collection Group",
        "OUT9000090" : "CBSG collection manager-2",
        "OUT9000991" : "CBSG collection manager-3",
        "OUT9000992" : "CBSG collector-3",
        "OUT9000993" : "CBSG Agent",
        "OUT9000994" : "RAMG collection manager-2",
        "OUT9000995" : "RAMG collection manager-3",
        "OUT9000996" : "RAMG collector-3",
        "OUT9000999" : "CBSG Admin",
        "SysReports" : "Reports",
        "VIVO000000" : "RAMG Collection Director",
        "VIVO020000" : "Financial IT Development",
        "VIVOCONALL" : "XXX PNB General"
      },
      "userMap" : {
        "admin" : "admin",
        "AnaluPadugar" : "Analu Padugar",
        "AnaSuerte" : "Ana Suerte",
        "CharlesSantiago" : "Charles Santiago",
        "CJTuazon" : "CJ Tuazon",
        "CydrilArcilla" : "Cydril Arcilla",
        "DondonAquino" : "Dondon Aquino",
        "FerdieRubio" : "Ferdie Rubio",
        "fj" : "fj",
        "harryhu" : "hu harry",
        "JomsManeclang" : "Joms Maneclang",
        "JunavelAbesado" : "Junavel Abesado",
        "LiendyLista" : "Liendy Lista",
        "MarlonBarrameda" : "Marlon Barrameda",
        "MaryAnnCodoy" : "MaryAnnCodoy",
        "Renee" : "Renee",
        "TinaRodriguez" : "Tina Rodriguez",
        "zhangaa" : "zhangaa",
        "zx" : "zx"
      },
      "positionStat" : {
        "OUT9000991" : {
          "count" : 3,
          "detailMap" : {
            "CBSG_30-59" : 1,
            "CBSG_01-29" : 1,
            "CBSG_60-89" : 1
          }
        },
        "OUT9000993" : {
          "count" : 8,
          "detailMap" : {
            "ECAECAECAE" : 4,
            "CBS120-149" : 4
          }
        },
        "OUT9000994" : {
          "count" : 1,
          "detailMap" : {
            "RAM151-180" : 1
          }
        },
        "OUT2000000" : {
          "count" : 3,
          "detailMap" : {
            "RAMG-DISPT" : 3
          }
        },
        "DIS0000000" : {
          "count" : 41,
          "detailMap" : {
            "RAMG_01-30" : 22,
            "PRE_OUTSOC" : 1,
            "PRE_WRTOFF" : 18
          }
        },
        "OUT9000999" : {
          "count" : 22,
          "detailMap" : {
            "LIT_INTRNL" : 22
          }
        },
        "OUT1000000" : {
          "count" : 4,
          "detailMap" : {
            "CBSG-DISPT" : 4
          }
        },
        "OUT9000995" : {
          "count" : 16,
          "detailMap" : {
            "RAMG-DISPT" : 16
          }
        },
        "OUT9000996" : {
          "count" : 4,
          "detailMap" : {
            "RAMG-INTTL" : 4
          }
        },
        "OUT9000090" : {
          "count" : 6,
          "detailMap" : {
            "CBSG90-119" : 4,
            "CBSG_30-59" : 2
          }
        }
      },
      "userStat" : {
        "NOTMATCH_U" : {
          "count" : 3,
          "detailMap" : {
            "CBSG_30-59" : 1,
            "CBSG_01-29" : 1,
            "CBSG_60-89" : 1
          }
        },
        "fj" : {
          "count" : 16,
          "detailMap" : {
            "LIT_INTRNL" : 16
          }
        },
        "AnaluPadugar" : {
          "count" : 1,
          "detailMap" : {
            "RAM151-180" : 1
          }
        },
        "zhangaa" : {
          "count" : 22,
          "detailMap" : {
            "RAMG_01-30" : 22
          }
        },
        "JunavelAbesado" : {
          "count" : 4,
          "detailMap" : {
            "CBS120-149" : 4
          }
        },
        "LiendyLista" : {
          "count" : 6,
          "detailMap" : {
            "CBSG90-119" : 4,
            "CBSG_30-59" : 2
          }
        },
        "CydrilArcilla" : {
          "count" : 6,
          "detailMap" : {
            "LIT_INTRNL" : 6
          }
        }
      }
    }
  });
});

export const taskDispatching = [statlist];
