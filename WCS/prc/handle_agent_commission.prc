CREATE OR REPLACE PROCEDURE GAC_WCS.HANDLE_AGENT_COMMISSION AS

vs_task_name VARCHAR2(100);
vs_task_date DATE;
vs_start_time TIMESTAMP;
vs_stop_time TIMESTAMP;
vs_busn_date date;
vs_busn_pre_date  VARCHAR2(20);
vs_coll_comment_days number default 0;
vs_receivable_paid_days number default 3;
vs_palce_min_commission NUMBER(18,2) default 0;
log_start_time timestamp;
BEGIN

vs_task_name:='HANDLE_AGENT_COMMISSION';
SELECT  CURR_date INTO vs_task_date from SM_CUTOVER WHERE CASE_TYPE_ID='0001';
SELECT  CURR_date INTO vs_busn_date from SM_CUTOVER WHERE CASE_TYPE_ID='0001';
SELECT  to_char( pre_date,'YYYY-MM-DD') INTO vs_busn_pre_date from SM_CUTOVER WHERE CASE_TYPE_ID='0001';

select to_number(NVL(para.param_value,0)) into vs_coll_comment_days from SM_SYSTEM_PARAM para where para.param_name ='COLL_COMMENT_DAYS';
select to_number(NVL(para.param_value,3)) into vs_receivable_paid_days from SM_SYSTEM_PARAM para where para.param_name ='RECEIVABLE_PAID_DAYS';

SELECT SYSTIMESTAMP INTO vs_start_time FROM DUAL;

delete from GAC_DATA_TASK_LOG where TASK_NAME = vs_task_name and TASK_DATE = vs_task_date;
/**
--插入当前外包案件的费用等信息**/
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='HANDLE CASEHIS';
commit;
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_AGENT_COMMISSION','HANDLE CASEHIS',log_start_time);
commit;
--删除当前费用信息
delete from PM_AGENT_COMMISSION_CASEHIS where create_date =trunc(vs_busn_date,'DD');
commit;
--插入当前费用信息

 insert into PM_AGENT_COMMISSION_CASEHIS ( case_id ,contract_no, create_date , plac_type,curr_user  ,  curr_overdue_dd ,  od_pricipal_amt ,  od_interest_amt , od_penalty_amt , curr_fee_amt , et_chg_amt)
 select distinct  out.case_id,s.contract_no, trunc(vs_busn_date,'DD'),out.plac_type,(select user_id  from CT_CSUSER_AREA area where area.area_code =s.region_cde and area.task_category ='OUTSR_COLL' and area.od_days_start<=s.overdue_dd and area.od_days_end>=s.overdue_dd and (area.OUTSOURCE_LITIGA_FLAG ='A' OR area.OUTSOURCE_LITIGA_FLAG=ccs.OUTSOURCE_LITIGA_FLAG) and area.type=s.sme_flag and rownum = 1  ) as curr_user ,s.overdue_dd,
        case when s.write_off_flag ='Y' then  bw.PACKAGE_PRINCIPAL  when s.write_off_flag != 'Y' and (s.request_Status_Cde = 24 or s.request_Status_Cde = 25) then 0 else s.od_pricipal_amt end as od_pricipal_amt ,
      case when s.write_off_flag = 'Y' then bw.PACKAGE_INTEREST when s.write_off_flag != 'Y' and (s.request_Status_Cde = 24 or s.request_Status_Cde = 25) then 0 else s.od_interest_amt end as od_interest_amt ,
      case when s.write_off_flag = 'Y'  then bw.WCS_INTEREST when s.write_off_flag != 'Y' and (s.request_Status_Cde = 24 or s.request_Status_Cde = 25) then 0 else s.od_penalty_amt end as od_penalty_amt,
      case when s.write_off_flag = 'Y' then NVL(bw.PACKAGE_CHARGE,0)+NVL(bw.WCS_CHARGE,0)  when s.write_off_flag != 'Y' and (s.request_Status_Cde = 24 or s.request_Status_Cde = 25) then 0 else  s.od_Charge_Amt end as od_Charge_Amt,
      case when s.write_off_flag = 'Y' then  NVL(bw.PACKAGE_PRINCIPAL,0) +  NVL(bw.PACKAGE_INTEREST,0) +  NVL(bw.PACKAGE_CHARGE,0) +  NVL(bw.WCS_INTEREST,0) +  NVL(bw.WCS_CHARGE,0)  when s.write_off_flag != 'Y' and (s.request_Status_Cde = 24 or s.request_Status_Cde = 25) then 0 else  NVL(s.ET_CHARGE,0)+NVL(s.Pre_Interest,0)+NVL(s.TOTAL_OD_AMT,0)+NVL(s.UNDUE_PRINCIPAL_AMT,0)-NVL(s.UNALLOCATED_AMT,0) end as et_amt
from PM_OUTSOURCE_CASE out
left join (select * from th_ru_task union select * from th_hi_task)　task on task.task_id = out.task_id
left join cm_contract_sum s on out.contract_no = s.contract_no
left join bd_writeoffs bw on bw.contractno = out.contract_no
left join cm_case_sum ccs on s.case_id = ccs.case_id
 where (task.closed_time is null or   trunc(vs_busn_date,'DD')-trunc(task.closed_time,'DD') <= 30 ) and out.status = 'A' ;
commit;


--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='HANDLE CASEHIS';
commit;
-- LOGIC END

-- 删除当天费用
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='HANDLE DELETE FEE';
commit;
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_AGENT_COMMISSION','HANDLE DELETE FEE',log_start_time);
commit;

delete from PM_AGENT_COMMISSION_FEE where trunc(settle_date,'DD') =trunc(vs_task_date,'DD');

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='HANDLE DELETE FEE';
commit;
-- LOGIC END

--执行  扣款流水
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='HANDLE RECEIVABLE_PAID';
commit;
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_AGENT_COMMISSION','HANDLE RECEIVABLE_PAID',log_start_time);
commit;
insert into PM_AGENT_COMMISSION_FEE(id,agent_commission_id ,payment_amt,payment_date,State,settle_date,settle_type,rel_id,Settle_Days,Agent_Code,PLAC_TYPE,CURR_USER)
select sys_guid() ,
       o.id,
       a.receipt_amt,
       a.receipt_dte,
       'P',
        vs_task_date,
        'D',
       a.receipt_id ,
       trunc(a.receipt_dte,'DD')-trunc(o.plac_date,'DD'),
       o.agent_code,
       case when casehis.plac_type is null then o.plac_type
         else   casehis.plac_type  end plac_type ,
       case when casehis.curr_user is null then  o.assign_person
         else  casehis.curr_user end curr_user
  from PM_AGENT_COMMISSION_INFO o
  left join cm_contract_sum s
    on s.contract_no = o.contract_no
  left join (select * from th_ru_task union select * from th_hi_task) t on o.task_id=t.task_id
  left join (
    select  r.receipt_id, r.receipt_amt, r.receipt_dte,c.contract_id from  receivable_paid r , CONTRACT_RECEIVABLE_PAID c where   r.RECEIPT_STS <> 'U'
   and r.receipt_id = c.receipt_id and not exists (select 1 from PM_AGENT_COMMISSION_FEE fee where fee.rel_id = to_char(r.receipt_id) ) and r.receipt_dte > to_date( vs_busn_pre_date, 'YYYY-MM-DD')-vs_receivable_paid_days and r.receipt_dte < trunc(vs_busn_date,'DD') --业务日期前一天
  )a on a.contract_id = s.contract_id
  left join PM_AGENT_COMMISSION_CASEHIS casehis on(casehis.contract_no = s.contract_no and casehis.create_date =  trunc( a.receipt_dte,'DD'))
  where 1=1
  -- 若外包类型是委外收车，但实际上收了款，按收到的款项算 2017-06-15
  -- and  ( casehis.plac_type ='A' or casehis.plac_type ='O'  or ( casehis.plac_type is null  and ( o.plac_type ='A' or  o.plac_type ='O'   ) ) ) --外包收款
   and  (o.close_time is null or   trunc( a.receipt_dte,'DD') <= trunc( t.closed_time,'DD')) and  trunc( a.receipt_dte,'DD') >trunc( o.plac_date,'DD')
  and a.receipt_id is not null --有还款的
;
commit;

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='HANDLE RECEIVABLE_PAID';
commit;
-- LOGIC END

--执行  登记入账
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='HANDLE BD_REPAY_ENTRY';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_AGENT_COMMISSION','HANDLE BD_REPAY_ENTRY',log_start_time);
commit;
insert into PM_AGENT_COMMISSION_FEE(id,agent_commission_id ,payment_amt,payment_date,State,settle_date,settle_type,rel_id,Settle_Days,Agent_Code,PLAC_TYPE,CURR_USER)
select sys_guid() ,
       o.id,
       a.repayment_amt,
       a.repay_entry_time,
       'P',
        vs_task_date,
        'F',
        a.entry_id,
        trunc(a.repay_entry_time,'DD')-trunc(o.plac_date,'DD'),
        o.agent_code,
        case when casehis.plac_type is null then o.plac_type
         else   casehis.plac_type  end plac_type ,
       case when casehis.curr_user is null then  o.assign_person
         else  casehis.curr_user end curr_user
   from PM_AGENT_COMMISSION_INFO o
  left join  BD_REPAY_ENTRY a on a.CONTRACT_NO = o.CONTRACT_NO
  left join (select * from th_ru_task union select * from th_hi_task) t on o.task_id=t.task_id
  left join PM_AGENT_COMMISSION_CASEHIS casehis on(casehis.contract_no = o.contract_no and casehis.create_date =  trunc( a.repay_entry_time,'DD'))
 where 1=1
  -- 若外包类型是委外收车，但实际上收了款，按收到的款项算 2017-06-15
  -- and  ( casehis.plac_type ='A' or casehis.plac_type ='O'  or ( casehis.plac_type is null  and ( o.plac_type ='A' or  o.plac_type ='O'   ) ) ) --外包收款
  and ( o.close_time is null  or   trunc( a.repay_entry_time,'DD') <= trunc( t.closed_time,'DD')) --任务未关闭或者关闭时间大于等于入账时间
  and to_char(a.check_time,'YYYY-MM-DD') =vs_busn_pre_date and ( a.entry_flag='Y' or a.entry_flag ='P')  --复核日期为业务日期，并且复核通过或者已经入账
  and a.entry_id is not null --有还款的
;
commit;

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='HANDLE BD_REPAY_ENTRY';
commit;
-- LOGIC END

--执行  收车登记
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='HANDLE BD_REPOSS_ENTRY';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_AGENT_COMMISSION','HANDLE BD_REPOSS_ENTRY',log_start_time);
commit;

insert into PM_AGENT_COMMISSION_FEE(id,agent_commission_id, payment_amt,payment_date,State,settle_date,settle_type,Settle_Days,rel_id,Agent_Code,PLAC_TYPE,CURR_USER)
select sys_guid() ,
       o.id,
       o.plac_amount,--收车时回款金额设置为外包金额
       a.reposs_date,
       'P',
       vs_task_date,
        'C'  ,
        trunc(a.reposs_date,'DD')-trunc(o.plac_date,'DD'),
        a.case_id,
        o.agent_code ,
        case when casehis.plac_type is null then o.plac_type
         else   casehis.plac_type  end plac_type ,
       case when casehis.curr_user is null then  o.assign_person
         else  casehis.curr_user end curr_user
   from PM_AGENT_COMMISSION_INFO o
  left join  BD_REPOSS_ENTRY a on a.contract_no = o.contract_no
  left join (select * from th_ru_task union select * from th_hi_task) t on o.task_id=t.task_id
  left join PM_AGENT_COMMISSION_CASEHIS casehis on(casehis.contract_no = o.contract_no and casehis.create_date =  trunc( a.reposs_date,'DD'))
 where 1=1
  -- 若外包类型是委外收款，但实际上收了车，按最低佣金计算算 2017-08-02
  -- and ( casehis.plac_type ='C'  or ( casehis.plac_type is null  and o.plac_type ='C' ) ) --外包收车
  and ( o.close_time is null or trunc( a.reposs_date,'DD') <= trunc( t.closed_time,'DD')) --任务未关闭或者收车时间小于任务关闭时间
  and to_char(a.entry_date,'YYYY-MM-DD') =vs_busn_pre_date and a.reposs_status ='Y' and a.car_source !='善意还车'
  and a.case_id is not null --有还款的
;
commit;

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='HANDLE BD_REPOSS_ENTRY';
commit;
-- LOGIC END

-- 执行  计算佣金
-- 清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='UPDATE COMMISSION';
commit;
-- 插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_AGENT_COMMISSION','UPDATE COMMISSION',log_start_time);
commit;

select to_number(NVL(para.param_value,0)) into vs_palce_min_commission from SM_SYSTEM_PARAM para where para.param_name ='PLAC_MIN_COMMISSION';
-- 外包收款后收车按最低佣金计算，佣金比率为0
update PM_AGENT_COMMISSION_FEE fee set fee.commission = vs_palce_min_commission ,fee.state='T'
where fee.State ='P'and fee.settle_type='C' and exists (select 1 from pm_agent_commission_info info where info.id = fee.agent_commission_id and info.plac_type in ('A','O')) ;
commit;
-- 根据配置计算佣金及比率
update PM_AGENT_COMMISSION_FEE fee set fee.commission_rate=(
select rate.commission_rate from PM_COMMISSION_RATE rate , Pm_Agent_Commission_Info info where info.agent_code=rate.agent_id and info.plac_type =rate.plac_type and info.assign_overdue_dd>=rate.overdue_min and info.assign_overdue_dd<=rate.overdue_max
and info.id=fee.agent_commission_id and fee.settle_days >=rate.reposs_min and fee.settle_days<=rate.reposs_max
),fee.commission =(
select rate.commission_rate from PM_COMMISSION_RATE rate , Pm_Agent_Commission_Info info where info.agent_code=rate.agent_id and info.plac_type =rate.plac_type and info.assign_overdue_dd>=rate.overdue_min and info.assign_overdue_dd<=rate.overdue_max
and info.id=fee.agent_commission_id and fee.settle_days >=rate.reposs_min and fee.settle_days<=rate.reposs_max
)*fee.payment_amt/100
where exists (
select 1 from PM_COMMISSION_RATE rate , Pm_Agent_Commission_Info info where info.agent_code=rate.agent_id and info.plac_type =rate.plac_type and info.assign_overdue_dd>=rate.overdue_min and info.assign_overdue_dd<=rate.overdue_max
and info.id=fee.agent_commission_id and fee.settle_days >=rate.reposs_min and fee.settle_days<=rate.reposs_max
) and fee.State ='P';
commit;
-- 更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='UPDATE COMMISSION';
commit;


-- 执行  计算佣金，收车佣金小于设定佣金时
-- 清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='UPDATE COMMISSION CAR';
commit;
-- 插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_AGENT_COMMISSION','UPDATE COMMISSION CAR',log_start_time);
commit;

update PM_AGENT_COMMISSION_FEE fee set fee.commission = vs_palce_min_commission
where fee.commission <vs_palce_min_commission and fee.State ='P'and fee.settle_type='C' ;
commit;
-- 更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='UPDATE COMMISSION CAR';
commit;


-- 执行  更新状态  参数天内有行动代码，佣金才计算到外包公司
-- 只要是已经委外期间的收车/收款均计算佣金，无需再判断有无催收备注或行动代码 2017-06-15
-- 清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='UPDATE FEE STATE';
commit;
-- 插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_AGENT_COMMISSION','UPDATE FEE STATE',log_start_time);
commit;
/** 核销当天有一笔还款为0的DD还款入账
**/
update PM_AGENT_COMMISSION_FEE fee set fee.State ='F' where fee.State ='P' and (fee.COMMISSION =0 or fee.commission is null);
commit;

update PM_AGENT_COMMISSION_FEE fee set fee.State ='T' where fee.State ='P';
/**
update PM_AGENT_COMMISSION_FEE fee set fee.State ='T'
where exists  (select 1 from BD_CUST_COLLECTION coll, Pm_Agent_Commission_Info info,BD_AGENT_INFOMATION a ,sm_user_position p where coll.case_id = info.case_id  and info.id = fee.agent_commission_id
  and a.agent_id = info.agent_code and p.user_id = coll.collection_user and p.position_id = a.position_id
  and (
    ( trunc(coll.create_datetime,'DD') between fee.payment_date - vs_coll_comment_days and fee.payment_date ) -- 行动代码创建日期在参数天内
    or(coll.collection_code_comment = 'PTP' and trunc(coll.commit_date,'DD') between fee.payment_date and fee.payment_date - vs_coll_comment_days )  --PTP承诺日期
    )
 )
and fee.State ='P';
**/
commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='UPDATE FEE STATE';
commit;
/**
--执行  更新状态  参数天内有行动代码，佣金才计算到外包公司
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='UPDATE FEE STATE F';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_AGENT_COMMISSION','UPDATE FEE STATE F',log_start_time);
commit;
update PM_AGENT_COMMISSION_FEE fee set fee.State ='F'  --无行动代码
where not exists (select 1 from BD_CUST_COLLECTION coll, Pm_Agent_Commission_Info info,BD_AGENT_INFOMATION a ,sm_user_position p where coll.case_id = info.case_id  and info.id = fee.agent_commission_id
    and a.agent_id = info.agent_code and p.user_id = coll.collection_user and p.position_id = a.position_id
    and (
    ( trunc(coll.create_datetime,'DD') between fee.payment_date - vs_coll_comment_days and fee.payment_date   ) -- 行动代码创建日期在参数天内
    or(coll.collection_code_comment = 'PTP' and trunc(coll.commit_date,'DD') between fee.payment_date and fee.payment_date - vs_coll_comment_days )  --PTP承诺日期
    )
 )
and fee.State ='P';
commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='UPDATE FEE STATE F';
commit;
**/
--更新表中closetime
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='UPDATE CLOSE TIME';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_AGENT_COMMISSION','UPDATE CLOSE TIME',log_start_time);
commit;

update Pm_Agent_Commission_Info info set info.close_time = (
select a.closed_time from (select * from th_ru_task union select * from th_hi_task) a where a.task_id=info.task_id
) where info.close_time is null;
commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_AGENT_COMMISSION' and gpl.operate_key='UPDATE CLOSE TIME';
commit;


SELECT SYSTIMESTAMP INTO vs_stop_time FROM DUAL;

INSERT INTO GAC_DATA_TASK_LOG(TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS) VALUES(vs_task_name, vs_task_date, vs_start_time, vs_stop_time, '');

COMMIT;

RETURN;

END HANDLE_AGENT_COMMISSION;
/

