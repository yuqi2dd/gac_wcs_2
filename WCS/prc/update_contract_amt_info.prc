CREATE OR REPLACE PROCEDURE GAC_WCS.UPDATE_CONTRACT_AMT_INFO AS

vs_task_name VARCHAR2(100);
vs_task_date DATE;
vs_start_time TIMESTAMP;
vs_stop_time TIMESTAMP;
log_start_time timestamp;
vs_busn_date timestamp;
BEGIN

vs_task_name:='UPDATE_CONTRACT_AMT_INFO';

SELECT PROCESSING_DTE INTO vs_task_date from processing_date;

SELECT SYSTIMESTAMP INTO vs_start_time FROM DUAL;

delete from GAC_DATA_TASK_LOG where TASK_NAME = vs_task_name and TASK_DATE = vs_task_date;

SELECT CURR_DATE INTO vs_busn_date FROM SM_CUTOVER WHERE CASE_TYPE_ID = '0001';

-- LOGIC BEGIN

-- OD_PRICIPAL_AMT, OD_INTEREST_AMT

DELETE FROM TMP_CONTRACT_AMOUNT;
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='INSERT INTO TMP_CONTRACT_AMOUNT(CONTRACT_ID, AMOUNT_1, AMOUNT_2)';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','INSERT INTO TMP_CONTRACT_AMOUNT(CONTRACT_ID, AMOUNT_1, AMOUNT_2)',log_start_time);
commit;
--执行
INSERT INTO TMP_CONTRACT_AMOUNT(CONTRACT_ID, AMOUNT_1, AMOUNT_2)
SELECT RPN.CONTRACT_ID,
  SUM (
    CASE
      WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE < PD.PROCESSING_DTE AND RPN.DEFFERED_ODI_RENTAL_DUE_DTE is null
        THEN NVL(RAS.PRINCIPAL_AMT,0) - NVL(RPN.PRINCIPAL_SETTLED_AMT,0)
      ELSE 0
    END
  ) AS PRINCIPAL_AMT,
  SUM(
    CASE
      WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE < PD.PROCESSING_DTE AND (RPN.DEFFERED_ODI_RENTAL_DUE_DTE is null OR RPN.DEFFERED_ODI_RENTAL_DUE_DTE<PD.PROCESSING_DTE) AND NVL(CSS.WRITE_OFF_FLAG,'N') <> 'Y'
        THEN NVL(RAS.INTEREST_AMT,0) - NVL(RPN.INTEREST_SETTLED_AMT,0)
      ELSE 0
    END
  ) AS INTEREST_AMT
FROM  REPAYMENT_PLAN RPN, RENTAL_AMORTIZATION_SCHEDULE RAS, cm_contract_sum CSS LEFT JOIN PROCESSING_DATE PD ON 1 = 1
WHERE CSS.CONTRACT_ID = RPN.CONTRACT_ID AND CSS.DISPLAY_FLAG = 'Y'
  AND RPN.CONTRACT_ID = RAS.CONTRACT_ID AND RPN.AGREEMENT_SEQ = RAS.AGREEMENT_SEQ AND RPN.RENTAL_ID = RAS.RENTAL_ID
--  AND EXISTS ( SELECT 1 FROM RENTAL_OVERDUE RO WHERE RO.CONTRACT_ID = RPN.CONTRACT_ID AND RO.AGREEMENT_SEQ = RPN.AGREEMENT_SEQ AND RO.RENTAL_ID = RPN.RENTAL_ID )
GROUP BY RPN.CONTRACT_ID;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='INSERT INTO TMP_CONTRACT_AMOUNT(CONTRACT_ID, AMOUNT_1, AMOUNT_2)';
commit;


--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET OD_PRICIPAL_AMT';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET OD_PRICIPAL_AMT',log_start_time);
commit;
--执行
UPDATE cm_contract_sum SET OD_PRICIPAL_AMT = 0, OD_INTEREST_AMT = 0 WHERE DISPLAY_FLAG = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET OD_PRICIPAL_AMT';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET (OD_PRICIPAL_AMT, OD_INTEREST_AMT)';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET (OD_PRICIPAL_AMT, OD_INTEREST_AMT)',log_start_time);
commit;
--执行
UPDATE cm_contract_sum SET (OD_PRICIPAL_AMT, OD_INTEREST_AMT) = (
  SELECT AMOUNT_1, AMOUNT_2 FROM TMP_CONTRACT_AMOUNT WHERE CONTRACT_ID = cm_contract_sum.CONTRACT_ID
) WHERE EXISTS ( SELECT 1 FROM TMP_CONTRACT_AMOUNT WHERE CONTRACT_ID = cm_contract_sum.CONTRACT_ID ) AND DISPLAY_FLAG = 'Y' ;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET (OD_PRICIPAL_AMT, OD_INTEREST_AMT)';
commit;


-- OD_PENALTY_AMT
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET OD_PENALTY_AMT';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET OD_PENALTY_AMT',log_start_time);
commit;
--执行
UPDATE cm_contract_sum SET OD_PENALTY_AMT = 0 WHERE DISPLAY_FLAG = 'Y' ;

UPDATE cm_contract_sum SET OD_PENALTY_AMT = (
  SELECT SUM(
    CASE
      WHEN NVL(OD.OVERDUE_AMT,0)-(NVL(OD.SETTLE_AMT,0)+NVL(OD.CHARGE_WAIVE_AMT,0)+NVL(OD.ADJUSTED_AMT,0)) > 0 AND NVL(OD.REFUND_AMT,0) = 0
        THEN NVL(OD.NET_OVERDUE_AMT,0)
      ELSE 0
    END ) OS_OVERDUE_INT
  FROM RENTAL_OVERDUE OD
  WHERE OD.CONTRACT_ID = cm_contract_sum.CONTRACT_ID
  GROUP BY OD.CONTRACT_ID
) WHERE EXISTS ( SELECT 1 FROM RENTAL_OVERDUE WHERE CONTRACT_ID = cm_contract_sum.CONTRACT_ID ) AND DISPLAY_FLAG = 'Y' ;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET OD_PENALTY_AMT';
commit;

-- OD_CHARGE_AMT
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET OD_CHARGE_AMT';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET OD_CHARGE_AMT',log_start_time);
commit;
--执行
UPDATE cm_contract_sum SET OD_CHARGE_AMT = (
  SELECT
    NVL(SUM(CCR.TOTAL_CHARGE_AMT),0)-NVL(SUM(CCR.SETTLE_AMT),0)-NVL(SUM(CCR.CHARGE_WAIVE_AMT),0)-NVL(SUM(CCR.ADJUSTED_AMT),0)-NVL(SUM(CCR.TAX_SETTLE_AMT),0) AS OD_CHARGE_AMT
  FROM
    CTR_CHARGE_RECEIVABLE CCR LEFT JOIN PROCESSING_DATE PD ON 1 = 1
  WHERE
    CCR.CONTRACT_ID = cm_contract_sum.CONTRACT_ID AND CCR.DUE_DTE < PROCESSING_DTE
) WHERE DISPLAY_FLAG = 'Y' ;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET OD_CHARGE_AMT';
commit;


-- COLL_FEE_AMT
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET COLL_FEE_AMT';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET COLL_FEE_AMT',log_start_time);
commit;
--执行
UPDATE cm_contract_sum SET COLL_FEE_AMT = (
  SELECT
    NVL(SUM(CCR.TOTAL_CHARGE_AMT),0)-NVL(SUM(CCR.SETTLE_AMT),0)-NVL(SUM(CCR.CHARGE_WAIVE_AMT),0)-NVL(SUM(CCR.ADJUSTED_AMT),0)-NVL(SUM(CCR.TAX_SETTLE_AMT),0) AS COLL_FEE_AMT
  FROM
    CTR_CHARGE_RECEIVABLE CCR LEFT JOIN PROCESSING_DATE PD ON 1 = 1
  WHERE
    CCR.CONTRACT_ID = cm_contract_sum.CONTRACT_ID
     AND CCR.CHARGE_CDE='00121'
    AND CCR.DUE_DTE < PROCESSING_DTE
) WHERE DISPLAY_FLAG = 'Y' ;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET COLL_FEE_AMT';
commit;

-- RESPOSS_FEE_AMT
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET RESPOSS_FEE_AMT';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET RESPOSS_FEE_AMT',log_start_time);
commit;
--执行
UPDATE cm_contract_sum SET RESPOSS_FEE_AMT = (
  SELECT
    NVL(SUM(CCR.TOTAL_CHARGE_AMT),0)-NVL(SUM(CCR.SETTLE_AMT),0)-NVL(SUM(CCR.CHARGE_WAIVE_AMT),0)-NVL(SUM(CCR.ADJUSTED_AMT),0)-NVL(SUM(CCR.TAX_SETTLE_AMT),0) AS RESPOSS_FEE_AMT
  FROM
    CTR_CHARGE_RECEIVABLE CCR LEFT JOIN PROCESSING_DATE PD ON 1 = 1
  WHERE
    CCR.CONTRACT_ID = cm_contract_sum.CONTRACT_ID
     AND CCR.CHARGE_CDE='00063'
    AND CCR.DUE_DTE < PROCESSING_DTE
) WHERE DISPLAY_FLAG = 'Y' ;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET RESPOSS_FEE_AMT';
commit;


-- LEGAL_FEE_AMT
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET LEGAL_FEE_AMT';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET LEGAL_FEE_AMT',log_start_time);
commit;
--执行
UPDATE cm_contract_sum SET LEGAL_FEE_AMT = (
  SELECT
    NVL(SUM(CCR.TOTAL_CHARGE_AMT),0)-NVL(SUM(CCR.SETTLE_AMT),0)-NVL(SUM(CCR.CHARGE_WAIVE_AMT),0)-NVL(SUM(CCR.ADJUSTED_AMT),0)-NVL(SUM(CCR.TAX_SETTLE_AMT),0) AS LEGAL_FEE_AMT
  FROM
    CTR_CHARGE_RECEIVABLE CCR LEFT JOIN PROCESSING_DATE PD ON 1 = 1
  WHERE
    CCR.CONTRACT_ID = cm_contract_sum.CONTRACT_ID
     AND CCR.CHARGE_CDE='00030'
    AND CCR.DUE_DTE < PROCESSING_DTE
) WHERE DISPLAY_FLAG = 'Y' ;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET LEGAL_FEE_AMT';
commit;

-- PRINCIPAL_OS_AMT, INTEREST_OS_AMT

DELETE FROM TMP_CONTRACT_AMOUNT;
/*
INSERT INTO TMP_CONTRACT_AMOUNT(CONTRACT_ID, AMOUNT_1, AMOUNT_2)
SELECT RPN.CONTRACT_ID,
    SUM (
    CASE
      WHEN NVL(PRINCIPAL_SETTLED_AMT,0) + NVL(ADJUSTED_AMT,0) + NVL(RPN.SUBSIDY_AMT,0) = 0
        THEN NVL(PRINCIPAL_AMT,0)
      WHEN NVL(PRINCIPAL_SETTLED_AMT,0) + NVL(ADJUSTED_AMT,0) + NVL(RPN.SUBSIDY_AMT,0) <= NVL(PRINCIPAL_AMT,0)
        THEN NVL(PRINCIPAL_AMT,0) - (NVL(PRINCIPAL_SETTLED_AMT,0) + NVL(ADJUSTED_AMT,0) + NVL(RPN.SUBSIDY_AMT,0))
      ELSE 0
    END
  ) AS OUTSTANDING_PRINCIPAL,
    SUM (
    CASE
      WHEN NVL(RPN.ADJUSTED_AMT,0) > 0
        THEN 0
      ELSE NVL(INTEREST_AMT,0) - NVL(RPN.INTEREST_SETTLED_AMT,0)
    END
  ) AS OUTSTANDING_INTEREST
FROM CM_CASE_SUM CCS, REPAYMENT_PLAN RPN, RENTAL_AMORTIZATION_SCHEDULE RAS
WHERE CCS.CONTRACT_ID = RPN.CONTRACT_ID AND CCS.DISPLAY_FLAG = 'Y' AND NVL(RPN.ADJUSTED_AMT,0) = 0
  AND RPN.CONTRACT_ID = RAS.CONTRACT_ID AND RPN.AGREEMENT_SEQ = RAS.AGREEMENT_SEQ AND RPN.RENTAL_ID = RAS.RENTAL_ID
GROUP BY RPN.CONTRACT_ID;

UPDATE CM_CASE_SUM SET (PRINCIPAL_OS_AMT, INTEREST_OS_AMT) = (
  SELECT AMOUNT_1, AMOUNT_2 FROM TMP_CONTRACT_AMOUNT WHERE CONTRACT_ID = CM_CASE_SUM.CONTRACT_ID
) WHERE EXISTS ( SELECT 1 FROM TMP_CONTRACT_AMOUNT WHERE CONTRACT_ID = CM_CASE_SUM.CONTRACT_ID ) AND DISPLAY_FLAG = 'Y' AND WRITE_OFF_FLAG != 'T';
*/


/*
未到期本金总计 undue_principal_amt added by ysh
select sum( NVL(ras.principal_amt,0)) from RENTAL_AMORTIZATION_SCHEDULE ras where ras.contract_id='861' and ras.rental_id in (
       select rp.rental_id from repayment_plan rp where rp.contract_id='861' and rp.due_dte>log_start_time
);

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set undue_principal_amt';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','update cm_case_sum ccs set undue_principal_amt',log_start_time);
commit;
--执行
update cm_contract_sum ccs set undue_principal_amt  = (
      select sum( NVL(ras.principal_amt,0)) from RENTAL_AMORTIZATION_SCHEDULE ras where ras.contract_id=ccs.contract_id and ras.rental_id in (
       select rp.rental_id from repayment_plan rp where rp.contract_id=ccs.contract_id and rp.due_dte>vs_task_date
       )
    )
    where   ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set undue_principal_amt';
commit;


/*
未到期利息总计 undue_interest_amt added by ysh
select sum( NVL(ras.interest_amt,0)) from RENTAL_AMORTIZATION_SCHEDULE ras where ras.contract_id='861' and ras.rental_id in (
       select rp.rental_id from repayment_plan rp where rp.contract_id='861' and rp.due_dte>log_start_time
);

*/

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set undue_interest_amt';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','update cm_case_sum ccs set undue_interest_amt',log_start_time);
commit;
--执行
update cm_contract_sum ccs set undue_interest_amt  = (
      select sum( NVL(ras.interest_amt,0)) from RENTAL_AMORTIZATION_SCHEDULE ras where ras.contract_id=ccs.contract_id and ras.rental_id in (
       select rp.rental_id from repayment_plan rp where rp.contract_id=ccs.contract_id and rp.due_dte>vs_task_date
       )
    )
    where   ccs.display_flag = 'Y' ;


--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set undue_interest_amt';
commit;

/*
已偿还本金总计
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set total_paid_principal';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','update cm_case_sum ccs set total_paid_principal',log_start_time);
commit;
--执行
update cm_contract_sum ccs set total_paid_principal  =
    ( select sum( NVL(rp.principal_settled_amt,0)) from repayment_plan rp where rp.contract_id=ccs.contract_id )
    where   ccs.display_flag = 'Y';

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set total_paid_principal';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set total_paid_interest';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','update cm_case_sum ccs set total_paid_interest',log_start_time);
commit;
--执行
/*
已偿还利息总计
*/
update cm_contract_sum ccs set total_paid_interest  =
   (  select sum( NVL(rp.interest_settled_amt,0)) from repayment_plan rp where rp.contract_id=ccs.contract_id )

    where   ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set total_paid_interest';
commit;

/*
已偿还费用总计
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set total_paid_charge';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','update cm_case_sum ccs set total_paid_charge',log_start_time);
commit;
--执行
update cm_case_sum ccs set total_paid_charge  =
  ( select sum( NVL(ccr.settle_amt,0)) from ctr_charge_receivable ccr where ccr.contract_id=ccs.contract_id )

    where   ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set total_paid_charge';
commit;
/*
已偿还罚息总计
*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs  set total_paid_penalty';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','update cm_case_sum ccs  set total_paid_penalty',log_start_time);
commit;
--执行
update cm_contract_sum ccs  set total_paid_penalty  =
  ( select sum( NVL(ro.settle_amt,0)) from rental_overdue ro where ro.contract_id=ccs.contract_id )

    where   ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs  set total_paid_penalty';
commit;
/*

逾期月还款总金额
*/

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs  set rental_totalod_amt';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','update cm_case_sum ccs  set rental_totalod_amt',log_start_time);
commit;
--执行
update cm_contract_sum ccs  set rental_totalod_amt  =
  ( select sum( NVL(ro.rental_overdue_amt,0)) from rental_overdue ro
    where ro.contract_id=ccs.contract_id and ro.net_overdue_amt>0
    )
    where   ccs.display_flag = 'Y' ;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs  set rental_totalod_amt';
commit;

/*
已收回金额=已偿还本金总计+已偿还利息总计+已偿还费用总计+已偿还罚息总计

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET total_paid_amt';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM ccs SET total_paid_amt',log_start_time);
commit;
--执行
UPDATE cm_contract_sum ccs SET total_paid_amt = (
  NVL(ccs.total_paid_principal,0) + NVL(ccs.total_paid_interest,0)+NVL(ccs.total_paid_penalty,0)+NVL(ccs.total_paid_charge,0)
) WHERE DISPLAY_FLAG = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET total_paid_amt';
commit;

/*
最近一次还款金额 lastPaidAmt
最近一次还款日期 lastPaidDate

added by ysh
Select max ( CRP.RECEIPT_ID ) from receivable_paid RP join contract_receivable_paid CRP on CRP.receipt_id =RP.receipt_id where CRP.CONTRACT_ID =89541 and RP.receipt_Sts ='A'
;
SELECT rp.receipt_dte , crp.receipt_id , crp.settle_amt
From contract_receivable_paid crp Join Receivable_Paid rp On crp.receipt_id =rp.receipt_id
 Where crp.receipt_id =1322128 and crp.contract_id =89541 and rownum =1
;

*/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set(ccs.last_paid_date,ccs.last_paid_amt)';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','update cm_case_sum ccs set(ccs.last_paid_date,ccs.last_paid_amt)',log_start_time);
commit;
--执行
update cm_contract_sum ccs set(ccs.last_paid_date,ccs.last_paid_amt)  = (
        SELECT rp.receipt_dte ,crp.settle_amt
        From contract_receivable_paid crp Join Receivable_Paid rp On crp.receipt_id =rp.receipt_id
         Where crp.receipt_id =(
               Select max ( CRP.RECEIPT_ID ) from receivable_paid RP join contract_receivable_paid CRP on CRP.receipt_id =RP.receipt_id where CRP.CONTRACT_ID =ccs.contract_id and RP.receipt_Sts ='A'
         ) and crp.contract_id =ccs.contract_id and rownum =1

    )
    where   ccs.display_flag = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='update cm_case_sum ccs set(ccs.last_paid_date,ccs.last_paid_amt)';
commit;

-- TOTAL_OD_AMT
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET TOTAL_OD_AMT1';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET TOTAL_OD_AMT1',log_start_time);
commit;
--执行
UPDATE cm_contract_sum SET TOTAL_OD_AMT = (
  --NVL(OD_PRICIPAL_AMT,0) + NVL(OD_INTEREST_AMT,0) + NVL(OD_PENALTY_AMT,0) + NVL(OD_CHARGE_AMT,0)
  NVL(OD_PRICIPAL_AMT,0) + NVL(OD_INTEREST_AMT,0) + NVL(OD_CHARGE_AMT,0) + NVL(OD_PENALTY_AMT,0)
) WHERE DISPLAY_FLAG = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET TOTAL_OD_AMT1';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET (OD_PRICIPAL_AMT, OD_INTEREST_AMT) DUE_DATE';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET (OD_PRICIPAL_AMT, OD_INTEREST_AMT) DUE_DATE',log_start_time);
commit;
--执行
UPDATE cm_contract_sum CCS SET  (OD_PRICIPAL_AMT, OD_INTEREST_AMT) = (
 SELECT
 ( SUM (
    CASE
      WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE = vs_busn_date AND (RPN.DEFFERED_ODI_RENTAL_DUE_DTE is null OR RPN.DEFFERED_ODI_RENTAL_DUE_DTE<vs_busn_date)
        THEN NVL(RAS.PRINCIPAL_AMT,0) - NVL(RPN.PRINCIPAL_SETTLED_AMT,0)
      ELSE 0
    END
  ) +CCS.OD_PRICIPAL_AMT) AS OD_PRICIPAL_AMT,
   (SUM (
    CASE
     WHEN NVL(RPN.CMP_RECEIVABLE_AMT,0) > 0 AND RPN.DUE_DTE = vs_busn_date AND (RPN.DEFFERED_ODI_RENTAL_DUE_DTE is null OR RPN.DEFFERED_ODI_RENTAL_DUE_DTE<vs_busn_date)  AND NVL(CCS.WRITE_OFF_FLAG,'N') <> 'Y'
        THEN NVL(RAS.INTEREST_AMT,0) - NVL(RPN.INTEREST_SETTLED_AMT,0)
    ELSE 0
    END
  )+CCS.OD_INTEREST_AMT) AS OD_INTEREST_AMT
FROM  REPAYMENT_PLAN RPN, RENTAL_AMORTIZATION_SCHEDULE RAS
WHERE   RPN.CONTRACT_ID=CCS.CONTRACT_ID
  AND  RAS.CONTRACT_ID=CCS.CONTRACT_ID
  AND RPN.AGREEMENT_SEQ = RAS.AGREEMENT_SEQ
  AND RPN.RENTAL_ID = RAS.RENTAL_ID
) WHERE DISPLAY_FLAG = 'Y'  AND 200<=CCS.TOTAL_OD_AMT;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET (OD_PRICIPAL_AMT, OD_INTEREST_AMT) DUE_DATE';
commit;

-- TOTAL_OD_AMT
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET TOTAL_OD_AMT';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET TOTAL_OD_AMT',log_start_time);
commit;
--执行
UPDATE cm_contract_sum SET TOTAL_OD_AMT = (
  --NVL(OD_PRICIPAL_AMT,0) + NVL(OD_INTEREST_AMT,0) + NVL(OD_PENALTY_AMT,0) + NVL(OD_CHARGE_AMT,0)
  NVL(OD_PRICIPAL_AMT,0) + NVL(OD_INTEREST_AMT,0) + NVL(OD_CHARGE_AMT,0) + NVL(OD_PENALTY_AMT,0)
) WHERE DISPLAY_FLAG = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET TOTAL_OD_AMT';
commit;


--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET reside_due_principal_amt';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM SET reside_due_principal_amt',log_start_time);
commit;
--执行
-- reside_due_principal_amt 剩余本金总计=逾期本金总计+未到期本金总计

UPDATE cm_contract_sum SET reside_due_principal_amt = (
  NVL(OD_PRICIPAL_AMT,0) + NVL(undue_principal_amt,0)
) WHERE DISPLAY_FLAG = 'Y';

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET reside_due_principal_amt';
commit;

-- reside_due_principal_amt 剩余利息总计=逾期利息总计+未到期利息总计
-- 2022年2月需求【核销收费计算逻辑调整】改为：剩余利息总计=逾期利息总计
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET residue_interest_amt';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM ccs SET residue_interest_amt',log_start_time);
commit;
--执行
UPDATE cm_contract_sum ccs SET residue_interest_amt = (
  NVL(ccs.od_interest_amt,0)
) WHERE DISPLAY_FLAG = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET residue_interest_amt';
commit;


-- residual_total_amt 剩余金额总计=剩余本金总计+逾期罚息总计+剩余利息总计+逾期费用总计
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET residual_total_amt';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM ccs SET residual_total_amt',log_start_time);
commit;
--执行
UPDATE cm_contract_sum ccs SET residual_total_amt = (
  NVL(ccs.reside_due_principal_amt,0) + NVL(ccs.od_penalty_amt,0)+NVL(ccs.residue_interest_amt,0)+NVL(ccs.od_charge_amt,0)
) WHERE DISPLAY_FLAG = 'Y';
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET residual_total_amt';
commit;

-- Et_Charge 提前还款手续费(补偿金)
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET Et_Charge';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM ccs SET Et_Charge',log_start_time);
commit;
--执行
UPDATE
  cm_contract_sum ccs
SET
  ET_CHARGE_RATE = (
  SELECT
    (
    CASE WHEN
      (
        SELECT
        MAX(ET_CHARGE_PERCENTAGE) keep(dense_rank first order by PRIORITY_ID ASC)
        FROM
        CT_ET_CONFIG
        where IS_VALID='Y'
        AND ET_CONFIG_TYPE = '1'
        AND (RENTAL_ID_START <= ccs.PAID_TERMS OR RENTAL_ID_START is null OR RENTAL_ID_START = '')
        AND (RENTAL_ID_END >= ccs.PAID_TERMS OR RENTAL_ID_END is null OR RENTAL_ID_END = '' )
        AND (CUSTOMER_RTE_START <= cd.CUSTOMER_RTE OR CUSTOMER_RTE_START is null OR CUSTOMER_RTE_START = '' )
        AND (CUSTOMER_RTE_END >= cd.CUSTOMER_RTE OR CUSTOMER_RTE_END is null OR CUSTOMER_RTE_END = '' )
        AND (OVERDUE_DD_START <= ccs.OVERDUE_DD OR OVERDUE_DD_START is null OR OVERDUE_DD_START = '' )
        AND (OVERDUE_DD_END >= ccs.OVERDUE_DD OR OVERDUE_DD_END is null OR OVERDUE_DD_END = '' )
        AND ( INSTR(ccs.REQUEST_STATUS_DSC,REQUEST_STATUS_DSC)>0  OR REQUEST_STATUS_DSC is null OR REQUEST_STATUS_DSC = '' )
        AND ( INSTR(ccs.FINANCIAL_PRODUCT_NME,FINANCIAL_PRODUCT_NME)>0  OR FINANCIAL_PRODUCT_NME is null OR FINANCIAL_PRODUCT_NME = '' )
      )
    IS NOT NULL THEN '已同步'
    ELSE '未同步' END
    )
  FROM
    rental_amortization_schedule T, contract P, financial_agreement cd
  WHERE
    T.CONTRACT_ID = P.CONTRACT_ID
    AND ccs.contract_id = t.contract_id
    AND t.rental_id = (
    SELECT
    CASE
        WHEN to_number(ccs.payment_dd) = to_number(to_char(sm.curr_date, 'dd')) THEN ccs.curr_rental_id + 1
        ELSE ccs.curr_rental_id
      END
    FROM
      sm_cutover sm
    WHERE
      sm.case_type_id = '0001')
    AND cd.contract_id = p.contract_id ),
  ET_CHARGE = (
  SELECT
    ROUND(
    CASE WHEN
      (
        SELECT
        MAX(ET_CHARGE_PERCENTAGE) keep(dense_rank first order by PRIORITY_ID ASC)
        FROM
        CT_ET_CONFIG
        where IS_VALID='Y'
        AND ET_CONFIG_TYPE = '1'
        AND (RENTAL_ID_START <= ccs.PAID_TERMS OR RENTAL_ID_START is null OR RENTAL_ID_START = '')
        AND (RENTAL_ID_END >= ccs.PAID_TERMS OR RENTAL_ID_END is null OR RENTAL_ID_END = '' )
        AND (CUSTOMER_RTE_START <= cd.CUSTOMER_RTE OR CUSTOMER_RTE_START is null OR CUSTOMER_RTE_START = '' )
        AND (CUSTOMER_RTE_END >= cd.CUSTOMER_RTE OR CUSTOMER_RTE_END is null OR CUSTOMER_RTE_END = '' )
        AND (OVERDUE_DD_START <= ccs.OVERDUE_DD OR OVERDUE_DD_START is null OR OVERDUE_DD_START = '' )
        AND (OVERDUE_DD_END >= ccs.OVERDUE_DD OR OVERDUE_DD_END is null OR OVERDUE_DD_END = '' )
        AND ( INSTR(ccs.REQUEST_STATUS_DSC,REQUEST_STATUS_DSC)>0  OR REQUEST_STATUS_DSC is null OR REQUEST_STATUS_DSC = '' )
        AND ( INSTR(ccs.FINANCIAL_PRODUCT_NME,FINANCIAL_PRODUCT_NME)>0  OR FINANCIAL_PRODUCT_NME is null OR FINANCIAL_PRODUCT_NME = '' )
      )
    IS NOT NULL THEN
      (
        SELECT
        MAX(ET_CHARGE_PERCENTAGE) keep(dense_rank first order by PRIORITY_ID ASC)
        FROM
        CT_ET_CONFIG
        where IS_VALID='Y'
        AND ET_CONFIG_TYPE = '1'
        AND (RENTAL_ID_START <= ccs.PAID_TERMS OR RENTAL_ID_START is null OR RENTAL_ID_START = '')
        AND (RENTAL_ID_END >= ccs.PAID_TERMS OR RENTAL_ID_END is null OR RENTAL_ID_END = '' )
        AND (CUSTOMER_RTE_START <= cd.CUSTOMER_RTE OR CUSTOMER_RTE_START is null OR CUSTOMER_RTE_START = '' )
        AND (CUSTOMER_RTE_END >= cd.CUSTOMER_RTE OR CUSTOMER_RTE_END is null OR CUSTOMER_RTE_END = '' )
        AND (OVERDUE_DD_START <= ccs.OVERDUE_DD OR OVERDUE_DD_START is null OR OVERDUE_DD_START = '' )
        AND (OVERDUE_DD_END >= ccs.OVERDUE_DD OR OVERDUE_DD_END is null OR OVERDUE_DD_END = '' )
        AND ( INSTR(ccs.REQUEST_STATUS_DSC,REQUEST_STATUS_DSC)>0  OR REQUEST_STATUS_DSC is null OR REQUEST_STATUS_DSC = '' )
        AND ( INSTR(ccs.FINANCIAL_PRODUCT_NME,FINANCIAL_PRODUCT_NME)>0  OR FINANCIAL_PRODUCT_NME is null OR FINANCIAL_PRODUCT_NME = '' )
      )
    ELSE 0 END
    * 0.01 * CASE WHEN ccs.curr_rental_id = ccs.RENTAL_TERMS THEN T.PRINCIPAL_AMT ELSE T.PRINCIPAL_OUTSTANDING_AMT END, 2) ET_CHG_AMT
  FROM
    rental_amortization_schedule T, contract P, financial_agreement cd
  WHERE
    T.CONTRACT_ID = P.CONTRACT_ID
    AND ccs.contract_id = t.contract_id
    AND t.rental_id = (
    SELECT
    CASE
        WHEN to_number(ccs.payment_dd) = to_number(to_char(sm.curr_date, 'dd')) THEN ccs.curr_rental_id + 1
        ELSE ccs.curr_rental_id
      END
    FROM
      sm_cutover sm
    WHERE
      sm.case_type_id = '0001')
    AND cd.contract_id = p.contract_id ),
  ET_CHARGE_REFER_RATE=(
  SELECT
    (
    CASE WHEN
      (
        SELECT
        MAX(ET_CHARGE_PERCENTAGE) keep(dense_rank first order by PRIORITY_ID ASC)
        FROM
        CT_ET_CONFIG
        where IS_VALID='Y'
        AND ET_CONFIG_TYPE = '2'
        AND (RENTAL_ID_START <= ccs.PAID_TERMS OR RENTAL_ID_START is null OR RENTAL_ID_START = '')
        AND (RENTAL_ID_END >= ccs.PAID_TERMS OR RENTAL_ID_END is null OR RENTAL_ID_END = '' )
        AND (CUSTOMER_RTE_START <= cd.CUSTOMER_RTE OR CUSTOMER_RTE_START is null OR CUSTOMER_RTE_START = '' )
        AND (CUSTOMER_RTE_END >= cd.CUSTOMER_RTE OR CUSTOMER_RTE_END is null OR CUSTOMER_RTE_END = '' )
        AND (OVERDUE_DD_START <= ccs.OVERDUE_DD OR OVERDUE_DD_START is null OR OVERDUE_DD_START = '' )
        AND (OVERDUE_DD_END >= ccs.OVERDUE_DD OR OVERDUE_DD_END is null OR OVERDUE_DD_END = '' )
        AND ( INSTR(ccs.REQUEST_STATUS_DSC,REQUEST_STATUS_DSC)>0  OR REQUEST_STATUS_DSC is null OR REQUEST_STATUS_DSC = '' )
        AND ( INSTR(ccs.FINANCIAL_PRODUCT_NME,FINANCIAL_PRODUCT_NME)>0  OR FINANCIAL_PRODUCT_NME is null OR FINANCIAL_PRODUCT_NME = '' )
      )
    IS NOT NULL THEN '已同步'
    ELSE '未同步' END
    )
  FROM
    rental_amortization_schedule T, contract P, financial_agreement cd
  WHERE
    T.CONTRACT_ID = P.CONTRACT_ID
    AND ccs.contract_id = t.contract_id
    AND t.rental_id = (
    SELECT
    CASE
        WHEN to_number(ccs.payment_dd) = to_number(to_char(sm.curr_date, 'dd')) THEN ccs.curr_rental_id + 1
        ELSE ccs.curr_rental_id
      END
    FROM
      sm_cutover sm
    WHERE
      sm.case_type_id = '0001')
    AND cd.contract_id = p.contract_id ),
  ET_CHARGE_REFER = (
  SELECT
    ROUND(
    CASE WHEN
      (
        SELECT
        MAX(ET_CHARGE_PERCENTAGE) keep(dense_rank first order by PRIORITY_ID ASC)
        FROM
        CT_ET_CONFIG
        where IS_VALID='Y'
        AND ET_CONFIG_TYPE = '2'
        AND (RENTAL_ID_START <= ccs.PAID_TERMS OR RENTAL_ID_START is null OR RENTAL_ID_START = '')
        AND (RENTAL_ID_END >= ccs.PAID_TERMS OR RENTAL_ID_END is null OR RENTAL_ID_END = '' )
        AND (CUSTOMER_RTE_START <= cd.CUSTOMER_RTE OR CUSTOMER_RTE_START is null OR CUSTOMER_RTE_START = '' )
        AND (CUSTOMER_RTE_END >= cd.CUSTOMER_RTE OR CUSTOMER_RTE_END is null OR CUSTOMER_RTE_END = '' )
        AND (OVERDUE_DD_START <= ccs.OVERDUE_DD OR OVERDUE_DD_START is null OR OVERDUE_DD_START = '' )
        AND (OVERDUE_DD_END >= ccs.OVERDUE_DD OR OVERDUE_DD_END is null OR OVERDUE_DD_END = '' )
        AND ( INSTR(ccs.REQUEST_STATUS_DSC,REQUEST_STATUS_DSC)>0  OR REQUEST_STATUS_DSC is null OR REQUEST_STATUS_DSC = '' )
        AND ( INSTR(ccs.FINANCIAL_PRODUCT_NME,FINANCIAL_PRODUCT_NME)>0  OR FINANCIAL_PRODUCT_NME is null OR FINANCIAL_PRODUCT_NME = '' )
      )
    IS NOT NULL THEN
      (
        SELECT
        MAX(ET_CHARGE_PERCENTAGE) keep(dense_rank first order by PRIORITY_ID ASC)
        FROM
        CT_ET_CONFIG
        where IS_VALID='Y'
        AND ET_CONFIG_TYPE = '2'
        AND (RENTAL_ID_START <= ccs.PAID_TERMS OR RENTAL_ID_START is null OR RENTAL_ID_START = '')
        AND (RENTAL_ID_END >= ccs.PAID_TERMS OR RENTAL_ID_END is null OR RENTAL_ID_END = '' )
        AND (CUSTOMER_RTE_START <= cd.CUSTOMER_RTE OR CUSTOMER_RTE_START is null OR CUSTOMER_RTE_START = '' )
        AND (CUSTOMER_RTE_END >= cd.CUSTOMER_RTE OR CUSTOMER_RTE_END is null OR CUSTOMER_RTE_END = '' )
        AND (OVERDUE_DD_START <= ccs.OVERDUE_DD OR OVERDUE_DD_START is null OR OVERDUE_DD_START = '' )
        AND (OVERDUE_DD_END >= ccs.OVERDUE_DD OR OVERDUE_DD_END is null OR OVERDUE_DD_END = '' )
        AND ( INSTR(ccs.REQUEST_STATUS_DSC,REQUEST_STATUS_DSC)>0  OR REQUEST_STATUS_DSC is null OR REQUEST_STATUS_DSC = '' )
        AND ( INSTR(ccs.FINANCIAL_PRODUCT_NME,FINANCIAL_PRODUCT_NME)>0  OR FINANCIAL_PRODUCT_NME is null OR FINANCIAL_PRODUCT_NME = '' )
      )
    ELSE 0 END
    * 0.01 * CASE WHEN ccs.curr_rental_id = ccs.RENTAL_TERMS THEN T.PRINCIPAL_AMT ELSE T.PRINCIPAL_OUTSTANDING_AMT END, 2) ET_CHG_AMT
  FROM
    rental_amortization_schedule T, contract P, financial_agreement cd
  WHERE
    T.CONTRACT_ID = P.CONTRACT_ID
    AND ccs.contract_id = t.contract_id
    AND t.rental_id = (
    SELECT
    CASE
        WHEN to_number(ccs.payment_dd) = to_number(to_char(sm.curr_date, 'dd')) THEN ccs.curr_rental_id + 1
        ELSE ccs.curr_rental_id
      END
    FROM
      sm_cutover sm
    WHERE
      sm.case_type_id = '0001')
    AND cd.contract_id = p.contract_id )
WHERE
  DISPLAY_FLAG = 'Y';
commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET Et_Charge';
commit;

-- PreInterest 次期利息
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET Pre_Interest';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM ccs SET Pre_Interest',log_start_time);
commit;
--执行
UPDATE cm_contract_sum ccs SET Pre_Interest = (
 SELECT case when interest_amt is null then 0 else interest_amt end  FROM rental_amortization_schedule ras WHERE ras.contract_id= ccs.contract_id and rental_id =
                    (select case when to_number(ccs.payment_dd) = to_number(to_char(sm.curr_date, 'dd')) then ccs.curr_rental_id + 1 else  ccs.curr_rental_id end
                       from sm_cutover sm where sm.case_type_id = '0001')
) WHERE DISPLAY_FLAG = 'Y';
commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET Pre_Interest';
commit;


-- UnallocatedAmt 待分配金额
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET Unallocated_Amt';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM ccs SET Unallocated_Amt',log_start_time);
commit;
--执行
UPDATE cm_contract_sum ccs SET Unallocated_Amt = (
 select sum(rp.unallocated_amt) as unallocatedAmt from receivable_paid rp where NVL(RECEIPT_STS, 'XXXXX') <> upper('C') AND NVL(RECEIPT_TYP, 'XXXXX') NOT IN ('7')
 and (RECEIPT_TYP in ('R','E') AND CONTRACT_REFERENCE_ID =ccs.contract_id) OR (RECEIPT_TYP NOT in ('R','E') AND  rp.CONTRACT_ID = ccs.contract_id )
) WHERE DISPLAY_FLAG = 'Y';
commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM ccs SET Unallocated_Amt';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CONTRACT_AMT_INFO','UPDATE CM_CASE_SUM',log_start_time);
commit;
--执行
update cm_case_sum cs set (OD_PRICIPAL_AMT,OD_INTEREST_AMT,OD_PENALTY_AMT,OD_CHARGE_AMT,COLL_FEE_AMT,RESPOSS_FEE_AMT,LEGAL_FEE_AMT,undue_principal_amt,undue_interest_amt,total_paid_principal,total_paid_interest,total_paid_charge,total_paid_penalty,rental_totalod_amt,total_paid_amt,TOTAL_OD_AMT,reside_due_principal_amt,residue_interest_amt,residual_total_amt)=
( select sum(OD_PRICIPAL_AMT),sum(OD_INTEREST_AMT),sum(OD_PENALTY_AMT),sum(OD_CHARGE_AMT),sum(COLL_FEE_AMT),sum(RESPOSS_FEE_AMT),sum(LEGAL_FEE_AMT),sum(undue_principal_amt),sum(undue_interest_amt),sum(total_paid_principal),sum(total_paid_interest),sum(total_paid_charge),sum(total_paid_penalty),sum(rental_totalod_amt),sum(total_paid_amt),sum(TOTAL_OD_AMT),sum(reside_due_principal_amt),sum(residue_interest_amt),sum(residual_total_amt)
 from cm_contract_sum ccs where ccs.case_id= cs.case_id group by case_id) where  cs.display_flag ='Y' and exists (select 1 from cm_contract_sum ccs where  ccs.case_id = cs.case_id );
commit;

update  cm_case_sum cs set (last_paid_amt,last_paid_date)=
(select last_paid_amt,last_paid_date from cm_contract_sum ccs where ccs.case_id= cs.case_id and ccs.last_paid_date = (select max(last_paid_date) from cm_contract_sum s where s.case_id = ccs.case_id ) and rownum =1 )  where  cs.display_flag ='Y' and exists (select 1 from cm_contract_sum ccs where  ccs.case_id = cs.case_id );

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CONTRACT_AMT_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM';
commit;


-- LOGIC END

SELECT SYSTIMESTAMP INTO vs_stop_time FROM DUAL;

INSERT INTO GAC_DATA_TASK_LOG(TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS) VALUES(vs_task_name, vs_task_date, vs_start_time, vs_stop_time, '');

COMMIT;

RETURN;

END UPDATE_CONTRACT_AMT_INFO;
/

