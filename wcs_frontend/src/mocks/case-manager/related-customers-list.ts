import { localUrl } from '@env/environment';
import { http, HttpResponse } from 'msw';

const getRelatedCustomersLList = http.get(`${localUrl}/supplement/customer/relations`, ({ request }) => {
  return HttpResponse.json({
    "code": 200,
    "message": "OK",
    "data": [
      {
          "case_id": "16052512261417237989",
          "account_id": "ACTF6DF5802A0A72",
          "customer_name": "Card customer 16",
          "customer_id": "CSR152B1313D5FCE",
          "cust_id_nbr": "110101195409306647",
          "cust_mobile_phone": "40930664",
          "reside_due_principal_amt": null,
          "overdue_dd": "180",
          "address_detail": null,
          "state_dsc": null,
          "city_dsc": null,
          "phone_relate": "Y",
          "customer_id_nbr_relate": "Y",
          "address_relate": "N",
          "relate_num": "2"
      }
  ]
  });
});


export const getRelatedCustomersLListRequest = [getRelatedCustomersLList];