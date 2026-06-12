CREATE OR REPLACE PROCEDURE GAC_WCS.UPDATE_CONTRACT_BASIC_INFO AS

  vs_task_name  VARCHAR2(100);
  vs_task_date  DATE;
  vs_start_time TIMESTAMP;
  vs_stop_time  TIMESTAMP;

log_start_time timestamp;

BEGIN

  vs_task_name := 'UPDATE_CONTRACT_BASIC_INFO';

  SELECT PROCESSING_DTE INTO vs_task_date from processing_date;

  SELECT SYSTIMESTAMP INTO vs_start_time FROM DUAL;

  delete from GAC_DATA_TASK_LOG
   where TASK_NAME = vs_task_name
     and TASK_DATE = vs_task_date;

  -- LOGIC BEGIN
  /*
  delete from TMP_CASESUM_PAYOUTSTAT;

  insert into tmp_casesum_payoutstat tcs
    select ccs.contract_id, getpayoutstat(ccs.contract_id)
      from cm_case_sum ccs;

  update cm_case_sum c
     set c.payout_stat = (select tcp.payout_stat
                            from tmp_casesum_payoutstat tcp
                           where tcp.contract_id = c.contract_id);
  */
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='INSERT INTO CONTRACT_SUM';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','INSERT INTO CONTRACT_SUM',log_start_time);
commit;
-- 非SME合同插入
insert into cm_contract_sum(id,case_id,create_date,business_partner_id,contract_id,sme_flag)
select SEQ_CONTRACT_SUM.NEXTVAL,ccs.case_id,sysdate,gcc.business_partner_id,gcc.contract_id,'N'
from  GAC_COLLECT_CONTRACT gcc,cm_case_sum ccs where gcc.contract_id = ccs.contract_id and gcc.sme_flag ='N' and not exists (select 1 from cm_contract_sum cs where cs.contract_id= gcc.contract_id);
commit;
-- SME合同插入
insert into cm_contract_sum(id,case_id,create_date,business_partner_id,contract_id,sme_flag)
select SEQ_CONTRACT_SUM.NEXTVAL,ccs.case_id,sysdate,cb.BUSINESS_PARTNER_ID,gcc.contract_id,'Y'
from cm_case_sum ccs,GAC_CONTRACT_COMPAY gcc,CONTRACT_BP cb where gcc.CONTRACT_ID = CB.CONTRACT_ID and cb.ROLE_CDE = '00003' and gcc.union_certificate=ccs.union_certificate and not exists (select 1 from cm_contract_sum cs where cs.contract_id = gcc.contract_id)
;
commit;
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='INSERT INTO CONTRACT_SUM';
commit;

delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='UPDATE CONTRACT_SUM DISPLAYFLAG';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','UPDATE CONTRACT_SUM DISPLAYFLAG',log_start_time);
commit;

-- 更新cm_contract_sum中的display_flag
update cm_contract_sum ccs set ccs.display_flag =(select cs.display_flag from cm_case_sum cs where cs.case_id = ccs.case_id)
where exists (select 1 from cm_case_sum cs where cs.case_id = ccs.case_id);

SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='UPDATE CONTRACT_SUM DISPLAYFLAG';
commit;

--执行
DELETE FROM tmp_restructure_status;
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='INSERT INTO tmp_restructure_status(CONTRACT_ID)';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','INSERT INTO tmp_restructure_status(CONTRACT_ID)',log_start_time);
commit;
INSERT INTO tmp_restructure_status(CONTRACT_ID)
    SELECT CC.CONTRACT_ID
    FROM CONTRACT CT JOIN FINANCIAL_AGREEMENT FA ON FA.CONTRACT_ID = CT.CONTRACT_ID
         JOIN CONTRACT CC ON CC.CONTRACT_ID =CT.CONTRACT_REFERENCE_ID WHERE
   CT.CONTRACT_REFERENCE_ID =  CC.CONTRACT_ID
         AND CT.REQUEST_TYPE_CDE = '10'
         AND CT.REQUEST_STATUS_CDE = '28'
         AND FA.SPECIAL_RESTRUCTURE_IND = 'F'
         AND CC.CONTRACT_TRM >CT.CONTRACT_MINIMUM_TRM group by CC.CONTRACT_ID;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='INSERT INTO tmp_restructure_status(CONTRACT_ID)';
commit;

--ccs.restructure_status,ccs.balloon_restructure_status

  --清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set (ccs.restructure_status,ccs.balloon_restructure_status)';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set (ccs.restructure_status,ccs.balloon_restructure_status)',log_start_time);
commit;
--执行
update cm_contract_sum ccs set (ccs.restructure_status,ccs.balloon_restructure_status) =
    (select
           (
         CASE
             WHEN NVL((select count(*) from tmp_restructure_status trs where trs.contract_id=ccs.contract_id),0)>=1
                 THEN 'T'
             ELSE
                  'F'
          END
         ) AS restructure_status,
         (
         CASE
             WHEN NVL((select count(*) from tmp_restructure_status trs where trs.contract_id=ccs.contract_id),0)>=1 and c.fp_group_id='7'
                 THEN 'T'
             ELSE
                  'F'
          END
         ) AS balloon_restructure_status
       from contract c where c.contract_id = ccs.contract_id)
     where ccs.display_flag = 'Y';

  --更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set (ccs.restructure_status,ccs.balloon_restructure_status)';
commit;
  --清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set (ccs.contract_no, ccs.state_cde,ccs.city_cde,ccs.overdue_dd,ccs.contract_end_date';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set (ccs.contract_no, ccs.state_cde,ccs.city_cde,ccs.overdue_dd,ccs.contract_end_date',log_start_time);
commit;
--执行
  update cm_contract_sum ccs set (ccs.contract_no,ccs.abs_flag, ccs.state_cde,ccs.city_cde,ccs.overdue_dd,ccs.contract_end_date,
        ccs.contract_start_date,ccs.payment_dd,ccs.request_status_cde,
        ccs.request_status_dsc,ccs.et_status,ccs.overdue_interest_ind) =
    (select c.external_contract_nbr,

        (
         CASE
            WHEN  c.abs_project =  'ABS'
             THEN 'Y'
            WHEN c.abs_project =  'ABS Del'
              THEN 'N'
            ELSE ''
          END
         ) AS abs_project,
       c.state_cde,
       c.city_cde,nvl(c.overdue_dd,0),
       c.contract_end_dte,
       c.contract_start_dte,
       (
         CASE
            WHEN c.payment_dd is  null
             THEN to_char(c.contract_start_dte,'dd')
            ELSE to_char(c.payment_dd)
          END
         ) AS payment_dd,
       c.request_status_cde,
      ( select rsc.request_status_dsc from request_status_code rsc where rsc.request_status_cde=c.request_status_cde)
         as request_status_dsc,
       (
         CASE
            WHEN c.contract_reference_id is not null and c.request_type_cde='POP'
             THEN 'T'
            ELSE 'F'
          END
         ) AS et_status,
         c.overdue_interest_ind
       from contract c where c.contract_id = ccs.contract_id)
     where ccs.display_flag = 'Y' and (ccs.write_off_flag <> 'Y' or ccs.write_off_flag is null );

     update cm_contract_sum ccs
     set ccs.et_status = 'T'
   where ccs.request_status_cde='24';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set (ccs.contract_no, ccs.state_cde,ccs.city_cde,ccs.overdue_dd,ccs.contract_end_date';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set( ccs.business_partner_nme )';
commit;

--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set( ccs.business_partner_nme )',log_start_time);
commit;
--执行
  update cm_contract_sum ccs set( ccs.business_partner_nme ) = (
         select bm.business_partner_nme from bp_main bm where  bm.business_partner_id=ccs.business_partner_id
) where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set( ccs.business_partner_nme )';
commit;


--GAP标识
--插入执行日志
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set( ccs.gap_cost_ind )';
commit;

 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set( ccs.gap_cost_ind )',log_start_time);
commit;
--执行
  update cm_contract_sum ccs set( ccs.gap_cost_ind ) = (
         select cc.gap_cost_ind from CONTRACT_CONFIGURATION cc where  cc.contract_id=ccs.contract_id
) where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set( ccs.gap_cost_ind )';
commit;

/* --一人多贷标识
  update cm_case_sum ccs
     set ccs.mul_contract_flag = 'N'
   where ccs.display_flag = 'Y';

  update cm_case_sum ccs
     set ccs.mul_contract_flag = 'Y'
   where exists
   (select 1
            from contract_bp cb
           where cb.role_cde = '00003'
             and exists
           (select 1
                    from (select cb.business_partner_id
                            from contract_bp cb
                           where exists (select 1
                                    from contract c
                                   where c.live_sts = 'L'
                                     and c.contract_id = cb.contract_id)
                             and cb.role_cde = '00003'
                           group by cb.business_partner_id
                          having count(cb.contract_id) > 1) tmp
                   where tmp.business_partner_id = cb.business_partner_id)
             and cb.contract_id = ccs.contract_id)
     and ccs.display_flag = 'Y';
*/
/* -- 是否展期状态，逻辑需确认
  update cm_case_sum ccs
     set ccs.restructure_flag = 'N'
   where ccs.display_flag = 'Y';

  update cm_case_sum ccs
     set ccs.restructure_flag = 'Y'
   where exists (select 1
            from contract_restructure cr
           where cr.contract_id = ccs.contract_id)
     and ccs.display_flag = 'Y';
*/
/** -- ET状态
  update cm_case_sum ccs
     set ccs.et_status = 'N'
   where ccs.et_status is null
     and ccs.display_flag = 'Y';

  update cm_case_sum ccs
     set ccs.et_status = 'Y'
   where exists (select 1
            from contract c
           where c.request_status_dsc = 'Early Payout'
             and c.contract_id = ccs.contract_id)
     and ccs.et_status = 'N'
     and ccs.display_flag = 'Y';
**/
/* --特殊催收标识
  update cm_case_sum ccs
     set ccs.special_code = 'NL', ccs.special_phase_code = 'NL'
   where ccs.display_flag = 'Y';

  update cm_case_sum ccs
     set (ccs.special_code, ccs.special_phase_code) = (select tsc.special_code,
                                                              tsc.special_phase_code
                                                         from tfs_special_contract tsc
                                                        where tsc.contract_id =
                                                              ccs.contract_id
                                                          and tsc.valid_flag = 'Y')
   where exists (select 1
            from tfs_special_contract tsc
           where tsc.contract_id = ccs.contract_id
             and tsc.valid_flag = 'Y')
     and ccs.display_flag = 'Y';
*/
/* --是否公司客户
  update cm_case_sum ccs
     set ccs.corp_case_flag = 'N'
   where ccs.display_flag = 'Y';

  update cm_case_sum ccs
     set ccs.corp_case_flag = 'Y'
   where exists (select 1
            from bp_main
           where legal_status_cde = '00002'
             and business_partner_id = ccs.business_partner_id)
     and ccs.display_flag = 'Y';
*/
/** 百龙标识
  update cm_case_sum
     set balloon_res_code = (select balloon_res_code
                               from (select ccs.case_id,
                                            case
                                              when c.balloon_contract_ind = 'R' and
                                                   nvl(fa.residual_amt, 0) = 0 then
                                               1
                                              when c.balloon_contract_ind = 'R' and
                                                   nvl(fa.residual_amt, 0) != 0 then
                                               2
                                              else
                                               3
                                            end as balloon_res_code
                                       from cm_case_sum         ccs,
                                            contract            c,
                                            financial_agreement fa
                                      where ccs.display_flag = 'Y'
                                        and ccs.contract_id = c.contract_id
                                        and c.contract_id = fa.contract_id) tmp
                              where tmp.case_id = cm_case_sum.case_id)
   where display_flag = 'Y';
**/
/* --核销标识
  update cm_case_sum
     set writeoff_flag = 3,
         hx_hold_flag  = 'Y',
         writeoff_date = (select curr_date
                            from sm_cutover
                           where case_type_id = '0001')
   where write_off_flag = 'T'
     and nvl(writeoff_flag, 0) != 3;
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.update_date';
commit;

--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set ccs.update_date',log_start_time);
commit;
--执行
  update cm_case_sum ccs set ccs.update_date = (select curr_date
                             from sm_cutover
                             where case_type_id = '0001')
   where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.update_date';

commit;

/*处理城市与区域名称

  select cc.city_nme from city_code cc where cc.city_cde=c.city_cde as city_nme,
       select sc.state_nme from state_code sc where sc.state_cde=c.state_cde  as state_nme

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.city_nme';

commit;

--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set ccs.city_nme',log_start_time);
commit;
--执行
 update cm_contract_sum ccs set ccs.city_nme  = (
    select cc.city_nme from city_code cc where
         cc.city_cde=ccs.city_cde
   )
    where  ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.city_nme';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.state_nme';


commit;

--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;

insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set ccs.state_nme',log_start_time);

commit;
--执行
 update cm_contract_sum ccs set ccs.state_nme  = (
    select sc.state_nme from state_code sc where
         sc.state_cde=ccs.state_cde
    )
    where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.state_nme';

commit;


/*
处理VPS标识 added by ysh
select ipd.vps_ind from insurance_policy_detail ipd where
  ipd.policy_id=
  (select max(ipd.policy_id) as policyId from insurance_policy_detail ipd,contract c
  where ipd.contract_id= ccs.contract_id
  )

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.VPS_FLAG';

commit;

--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;

insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs  set ccs.VPS_FLAG',log_start_time);

commit;
--执行
 update cm_contract_sum ccs  set ccs.VPS_FLAG  = (
    select ipd.vps_ind from insurance_policy_detail ipd where
            ipd.policy_id=
                       (select max(ipd.policy_id) as policyId from insurance_policy_detail ipd
                                where ipd.contract_id = ccs.contract_id and ipd.policy_reference_id is null
                        )
    )
    where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.VPS_FLAG';
commit;

     /*
处理贷款金额 financed_amt added by ysh
  select fa.financed_amt from financial_agreement fa where fa.contract_id='1238';
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.financed_amt';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set ccs.financed_amt',log_start_time);
commit;
--执行
 update cm_contract_sum ccs set ccs.financed_amt  = (
        select fa.financed_amt from financial_agreement fa where fa.contract_id = ccs.contract_id
    )
    where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.financed_amt';
commit;

/*
处理贷款产品名称 financial_product_nme added by ysh

select c.financial_product_id from contract c;
select fp.financial_product_nme from financial_product fp where fp.financial_product_id='35' ;

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.financial_product_nme';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs  set ccs.financial_product_nme',log_start_time);
commit;
 update cm_contract_sum ccs  set ccs.financial_product_nme  = (
        select fp.financial_product_nme from financial_product fp where fp.financial_product_id=(
         select c.financial_product_id from contract c where c.contract_id=ccs.contract_id
        )
    )
    where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.financial_product_nme';
commit;
/*
处理贷款产品ID financial_product_id added by ysh

select c.financial_product_id from contract c;
select fp.financial_product_nme from financial_product fp where fp.financial_product_id='35' ;

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs   set ccs.financial_product_id';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs   set ccs.financial_product_id',log_start_time);
commit;
--执行
 update cm_contract_sum ccs   set ccs.financial_product_id  = (
        select fp.financial_product_id from financial_product fp where fp.financial_product_id=(
         select c.financial_product_id from contract c where c.contract_id=ccs.contract_id
        )
    )
    where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs   set ccs.financial_product_id';
commit;

/*
处理产品组信息 FP_GROUP_NME added by wusj 202409
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_contract_sum ccs set ccs.fp_group_nme';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_contract_sum ccs set ccs.fp_group_nme',log_start_time);
commit;
--执行
 update cm_contract_sum ccs   set ccs.fp_group_nme  = (
        select fp.fp_group_nme from financial_product fp where fp.financial_product_id=(
         select c.financial_product_id from contract c where c.contract_id=ccs.contract_id
        )
    )
    where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_contract_sum ccs set ccs.fp_group_nme';
commit;
/*
车型 asset_model_dsc added by ysh
select amc.asset_model_dsc from asset_model_code amc where amc.asset_model_cde=(
         select vi.asset_model_cde from vehicle_information vi where vi.asset_id=
                                    (select ca.asset_id from contract_asset ca where ca.contract_id='92')

);

给的数据有问题当合同ID为111375时

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.asset_model_dsc';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs  set ccs.asset_model_dsc',log_start_time);
commit;
--执行
update cm_contract_sum ccs  set ccs.asset_model_dsc  = (
      select amc.asset_brand_dsc||'  '||am.asset_dsc from asset_brand_code amc,asset_main am,vehicle_information vi
             where   vi.asset_id=(select ca.asset_id from contract_asset ca where ca.contract_id=ccs.contract_id)
             and am.asset_id=(select ca.asset_id from contract_asset ca where ca.contract_id=ccs.contract_id)
             and amc.asset_brand_cde = vi.asset_brand_cde
    ) where  ccs.display_flag = 'Y'
    and not exists (select 1 from bd_car_info_main bcim where bcim.CONTRACT_NO=ccs.CONTRACT_NO and
    (bcim.asset_model_dsc is not null or bcim.asset_model_dsc!=''));

commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.asset_model_dsc';
commit;
/*
车架号 vin_nbr added by ysh

 select vi.vin_nbr from vehicle_information vi where vi.asset_id=
                                    (select ca.asset_id from contract_asset ca where ca.contract_id='92')
);

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.vin_nbr';

commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set ccs.vin_nbr',log_start_time);
commit;
--执行
update cm_contract_sum ccs set ccs.vin_nbr  = (
       select vi.vin_nbr from vehicle_information vi where vi.asset_id=
                                    (select ca.asset_id from contract_asset ca where ca.contract_id=ccs.contract_id)
    )
    where ccs.display_flag = 'Y'
     and not exists (select 1 from bd_car_info_main bcim where bcim.case_id=ccs.case_id and (bcim.vin_nbr is not null or bcim.vin_nbr!=''));
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.vin_nbr';
commit;
/*
车牌号 vehicle_reg_nbr added by ysh
select vi.vehicle_registration_nbr from vehicle_information vi where vi.asset_id=
                                    (select ca.asset_id from contract_asset ca where ca.contract_id='92')
);

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.vehicle_reg_nbr';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set ccs.vehicle_reg_nbr',log_start_time);
commit;
--执行
update cm_contract_sum ccs set ccs.vehicle_reg_nbr  = (
      select vi.vehicle_registration_nbr from vehicle_information vi where vi.asset_id=
                                    (select ca.asset_id from contract_asset ca where ca.contract_id=ccs.contract_id)
    )
    where ccs.display_flag = 'Y'
        and not exists (select 1 from bd_car_info_main bcim where bcim.case_id=ccs.case_id and (bcim.vehicle_no is not null or bcim.vehicle_no!=''));
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.vehicle_reg_nbr';
commit;

/*
发动机号 engine_no added by ysh
select vi.engine_no from vehicle_information vi where vi.asset_id=
                                    (select ca.asset_id from contract_asset ca where ca.contract_id='92')
);

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.engine_no';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set ccs.engine_no',log_start_time);
commit;
--执行
update cm_contract_sum ccs set ccs.engine_no  = (
      select vi.engine_nbr from vehicle_information vi where vi.asset_id=
                                    (select ca.asset_id from contract_asset ca where ca.contract_id=ccs.contract_id)
    )
    where ccs.display_flag = 'Y'
        and not exists (select 1 from bd_car_info_main bcim where bcim.case_id=ccs.case_id and (bcim.engine_no is not null or bcim.engine_no!=''));
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.engine_no';
commit;

/*
职业类型 occupation_cde added by ysh
role_cde为00003贷款人
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.occupation_cde';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs  set ccs.occupation_cde',log_start_time);
commit;
--执行
update cm_contract_sum ccs  set ccs.occupation_cde  = (
     select bi.occupation_cde from bp_individual bi where bi.business_partner_id =
                                    (select cb.business_partner_id from contract_bp cb where cb.contract_id=ccs.contract_id and cb.role_cde='00003')
    )
    where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.occupation_cde';
commit;

/*
职业类型描述 occupation_dsc added by ysh
role_cde为00003贷款人
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs   set ccs.occupation_dsc';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs   set ccs.occupation_dsc',log_start_time);
commit;
--执行
update cm_contract_sum ccs   set ccs.occupation_dsc  = (
     select oc.occupation_dsc from occupation_code oc where oc.occupation_cde =
                                   (
                                     select bi.occupation_cde from bp_individual bi where bi.business_partner_id =
                                    (select cb.business_partner_id from contract_bp cb where cb.contract_id=ccs.contract_id and cb.role_cde='00003')
    )
    )
    where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs   set ccs.occupation_dsc';
commit;

/*
经销商ID  dealer_id added by ysh
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.dealer_id';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs  set ccs.dealer_id',log_start_time);
commit;
--执行
update cm_contract_sum ccs  set ccs.dealer_id  = (
     select c.bp_dealer_id from contract c where c.contract_id =ccs.contract_id
    )
    where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.dealer_id';
commit;

/*
经销商名称  added by ysh
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.dealer_nme';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs set ccs.dealer_nme',log_start_time);
commit;
--执行
update cm_contract_sum ccs set ccs.dealer_nme  = (
        select bm.business_partner_nme from bp_main bm where bm.business_partner_id=( select c.bp_dealer_id from contract c where c.contract_id =ccs.contract_id )
    )
    where  exists (select 1
　　from   contract c
　　where  c.contract_id=ccs.contract_id
) and  ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs set ccs.dealer_nme';
commit;
/*
首付比例  cash_deposit_pct
百灵尾款  residual_amt
added by ysh
*/

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set (ccs.cash_deposit_pct,ccs.residual_amt)';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs  set (ccs.cash_deposit_pct,ccs.residual_amt)',log_start_time);
commit;
--执行
  update cm_contract_sum ccs  set (ccs.cash_deposit_pct,ccs.residual_amt) = (select fa.cash_deposit_pct,fa.residual_amt
        from financial_agreement fa  where fa.contract_id = ccs.contract_id
        )
     where ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set (ccs.cash_deposit_pct,ccs.residual_amt)';
commit;
/*
     逾期首次未偿日期 FIRST_UNPAID_DATE added by ysh
     select * from repayment_plan rp where rp.contract_id='2308' and
       rp.rental_id=(
         select min(rpl.rental_id) from repayment_plan rpl where rpl.settle_amt is null
         and rpl.due_dte<sysdate
         and rpl.contract_id='2308'
       )
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='INSERT INTO tmp_repayment_first_unpay';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','INSERT INTO tmp_repayment_first_unpay',log_start_time);
commit;
--执行
DELETE FROM tmp_repayment_first_unpay;

INSERT INTO tmp_repayment_first_unpay
select min(rpl.rental_id) rental_id,rpl.contract_id,'1' from rental_overdue rpl,cm_case_sum ccs
       where rpl.contract_id=ccs.contract_id and rpl.net_overdue_amt>0
       and ccs.first_unpaid_date is null
       and ccs.display_flag='Y'
       group by rpl.contract_id;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='INSERT INTO tmp_repayment_first_unpay';

commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.first_unpaid_date';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum ccs  set ccs.first_unpaid_date',log_start_time);
commit;
--执行
update cm_contract_sum ccs set ccs.first_unpaid_date=(
    SELECT RPL.DUE_DTE FROM REPAYMENT_PLAN rpl,tmp_repayment_first_unpay tmp
  where rpl.rental_id=tmp.rental_id and ccs.contract_id=rpl.contract_id and rpl.contract_id=tmp.contract_id and rpl.agreement_seq=tmp.agreement_seq
) where ccs.display_flag = 'Y' and ccs.first_unpaid_date is null;



--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum ccs  set ccs.first_unpaid_date';

commit;


--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum';
commit;
--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_BASIC_INFO','update cm_case_sum',log_start_time);
commit;
--执行
-- 以主合同为汇总对象汇总 restructure_status,ccs.balloon_restructure_status ccs.contract_no,ccs.abs_flag, ccs.state_cde,ccs.city_cde,ccs.overdue_dd,ccs.contract_end_date,
   --     ccs.contract_start_date,ccs.payment_dd,ccs.request_status_cde,  ccs.request_status_dsc,ccs.et_status,ccs.overdue_interest_ind

update cm_case_sum cs set (restructure_status,balloon_restructure_status,contract_no,contract_id,abs_flag,state_cde,city_cde,overdue_dd,contract_end_date,contract_start_date,payment_dd,request_status_cde, request_status_dsc,et_status,overdue_interest_ind,business_partner_id,business_partner_nme,gap_cost_ind,city_nme,state_nme,VPS_FLAG,financed_amt,financial_product_nme,financial_product_id,asset_model_dsc,vin_nbr,vehicle_reg_nbr,engine_no,occupation_cde,occupation_dsc,dealer_id,dealer_nme,cash_deposit_pct,residual_amt,first_unpaid_date)=
(select restructure_status,balloon_restructure_status ,contract_no,contract_id,abs_flag,state_cde,city_cde,overdue_dd,contract_end_date,contract_start_date,payment_dd,request_status_cde, request_status_dsc,et_status,overdue_interest_ind,business_partner_id,business_partner_nme,gap_cost_ind,city_nme,state_nme,VPS_FLAG,financed_amt,financial_product_nme,financial_product_id,asset_model_dsc,vin_nbr,vehicle_reg_nbr,engine_no,occupation_cde,occupation_dsc,dealer_id,dealer_nme,cash_deposit_pct,residual_amt,first_unpaid_date
from cm_contract_sum ccs where  ccs.case_id = cs.case_id and ccs.overdue_dd =(select max(s.overdue_dd) from cm_contract_sum s where s.case_id =ccs.case_id )and rownum =1 )where cs.display_flag ='Y' and exists (select 1 from cm_contract_sum ccs where  ccs.case_id = cs.case_id );

commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_BASIC_INFO' and gpl.operate_key='update cm_case_sum';

commit;
  -- LOGIC END

  SELECT SYSTIMESTAMP INTO vs_stop_time FROM DUAL;

  INSERT INTO GAC_DATA_TASK_LOG
    (TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS)
  VALUES
    (vs_task_name, vs_task_date, vs_start_time, vs_stop_time, '');

  COMMIT;

  RETURN;

END;
/

