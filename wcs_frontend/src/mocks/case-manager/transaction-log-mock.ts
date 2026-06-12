import { http, HttpResponse } from 'msw';
import { localUrl } from '@env/environment';

const getTransactionLogView = http.get(`${localUrl}/case/query/transaction/view/:accountId`, ({ params }) => {
  const { accountId } = params;
  
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": {
      "transactionList": [
        {
          "acctnbr": accountId,
          "card_nbr": "1234567890123456",
          "inp_date": "2024-01-15",
          "xtranno": "T1001",
          "des_line": "超市消费",
          "tran_amt": 500.00,
          "tran_type": "C",
          "tran_type_desc": "消费",
          "merchant_code": "MC001",
          "merchant_type": "零售",
          "terminali": "T001",
          "rev_ind": "0",
          "tran_category": "日常消费",
          "inp_time": "2024-01-15 10:30:45"
        },
        {
          "acctnbr": accountId,
          "card_nbr": "1234567890123456",
          "inp_date": "2024-01-20",
          "xtranno": "T1002",
          "des_line": "餐厅消费",
          "tran_amt": 280.50,
          "tran_type": "C",
          "tran_type_desc": "消费",
          "merchant_code": "MC002",
          "merchant_type": "餐饮",
          "terminali": "T002",
          "rev_ind": "0",
          "tran_category": "餐饮",
          "inp_time": "2024-01-20 18:45:20"
        },
        {
          "acctnbr": accountId,
          "card_nbr": "1234567890123456",
          "inp_date": "2024-01-25",
          "xtranno": "T1003",
          "des_line": "ATM取现",
          "tran_amt": 1000.00,
          "tran_type": "W",
          "tran_type_desc": "取现",
          "merchant_code": null,
          "merchant_type": null,
          "terminali": "ATM001",
          "rev_ind": "0",
          "tran_category": "取现",
          "inp_time": "2024-01-25 14:15:30"
        },
        {
          "acctnbr": accountId,
          "card_nbr": "1234567890123456",
          "inp_date": "2024-02-01",
          "xtranno": "T1004",
          "des_line": "在线支付",
          "tran_amt": 399.00,
          "tran_type": "C",
          "tran_type_desc": "消费",
          "merchant_code": "MC003",
          "merchant_type": "电商",
          "terminali": "ONLINE",
          "rev_ind": "0",
          "tran_category": "网购",
          "inp_time": "2024-02-01 20:30:15"
        },
        {
          "acctnbr": accountId,
          "card_nbr": "1234567890123456",
          "inp_date": "2024-02-05",
          "xtranno": "T1005",
          "des_line": "转账还款",
          "tran_amt": 2000.00,
          "tran_type": "R",
          "tran_type_desc": "还款",
          "merchant_code": null,
          "merchant_type": null,
          "terminali": null,
          "rev_ind": "0",
          "tran_category": "还款",
          "inp_time": "2024-02-05 09:20:00"
        },
        {
          "acctnbr": accountId,
          "card_nbr": "1234567890123456",
          "inp_date": "2024-02-10",
          "xtranno": "T1006",
          "des_line": "加油站消费",
          "tran_amt": 350.00,
          "tran_type": "C",
          "tran_type_desc": "消费",
          "merchant_code": "MC004",
          "merchant_type": "加油站",
          "terminali": "T003",
          "rev_ind": "0",
          "tran_category": "交通",
          "inp_time": "2024-02-10 15:40:25"
        },
        {
          "acctnbr": accountId,
          "card_nbr": "1234567890123456",
          "inp_date": "2024-02-15",
          "xtranno": "T1007",
          "des_line": "商场购物",
          "tran_amt": 1580.00,
          "tran_type": "C",
          "tran_type_desc": "消费",
          "merchant_code": "MC005",
          "merchant_type": "百货",
          "terminali": "T004",
          "rev_ind": "0",
          "tran_category": "购物",
          "inp_time": "2024-02-15 16:20:35"
        },
        {
          "acctnbr": accountId,
          "card_nbr": "1234567890123456",
          "inp_date": "2024-02-20",
          "xtranno": "T1008",
          "des_line": "酒店住宿",
          "tran_amt": 680.00,
          "tran_type": "C",
          "tran_type_desc": "消费",
          "merchant_code": "MC006",
          "merchant_type": "酒店",
          "terminali": "T005",
          "rev_ind": "0",
          "tran_category": "住宿",
          "inp_time": "2024-02-20 22:10:15"
        }
      ]
    }
  });
});

export const transactionLog = [getTransactionLogView];
