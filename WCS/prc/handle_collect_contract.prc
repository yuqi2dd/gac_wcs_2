CREATE OR REPLACE PROCEDURE GAC_WCS.HANDLE_COLLECT_CONTRACT AS

vs_task_name VARCHAR2(100);
vs_task_date DATE;
vs_start_time TIMESTAMP;
vs_stop_time TIMESTAMP;
log_start_time timestamp;
BEGIN
-- 20240202 鲲腾版本 请编译确认
vs_task_name:='HANDLE_COLLECT_CONTRACT';

SELECT PROCESSING_DTE INTO vs_task_date from processing_date;

SELECT SYSTIMESTAMP INTO vs_start_time FROM DUAL;

delete from GAC_DATA_TASK_LOG where TASK_NAME = vs_task_name and TASK_DATE = vs_task_date;

-- LOGIC BEGIN

delete from GAC_COLLECT_CONTRACT;

/**

insert into TFS_COLLECT_CONTRACT(CONTRACT_ID, BUSINESS_PARTNER_ID, REASON_CODE, SPECIAL_CODE)
select TEMP.CONTRACT_ID, TEMP.BUSINESS_PARTNER_ID, TEMP.REASON_CODE, TEMP.SPECIAL_CODE from (
  select CONTRACT_ID, BUSINESS_PARTNER_ID, '02' as REASON_CODE, 'NL' as SPECIAL_CODE from CONTRACT_BP
  where ROLE_CDE = '00003' and BUSINESS_PARTNER_ID in ( select distinct BUSINESS_PARTNER_ID from TFS_OVERDUE_CONTRACT toc, CONTRACT_BP cb where toc.CONTRACT_ID = cb.CONTRACT_ID and cb.ROLE_CDE = '00003' )
)TEMP, CONTRACT C where TEMP.CONTRACT_ID = C.CONTRACT_ID and NVL(C.LIVE_STS, '') <> 'NL';

update TFS_COLLECT_CONTRACT set REASON_CODE = '01' where CONTRACT_ID in ( select CONTRACT_ID from TFS_OVERDUE_CONTRACT );

**/
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_COLLECT_CONTRACT' and gpl.operate_key='gac_contract_compay';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_COLLECT_CONTRACT','gac_contract_compay',log_start_time);
commit;
--执行
INSERT
  INTO
  gac_contract_compay(CONTRACT_ID, APPLICATION_NUMBER, unified_credit_id, organization_code, local_tax_id, national_tax_id, union_Certificate)
SELECT
  toc.CONTRACT_ID,
  toc.PROPOSAL_NBR,
  '',
  '',
  '',
  '',
  bm.BUSINESS_PARTNER_NBR
FROM
  contract toc,
  contract_bp cb,
  bp_main bm,
  application app
WHERE
  toc.contract_id = cb.contract_id
  AND cb.role_cde = '00003'
  AND cb.business_partner_id = bm.business_partner_id
  AND toc.proposal_nbr = app.application_number
  AND app.is_sme_proposal = 'T'
  AND toc.live_sts = 'L'
  AND NOT EXISTS (
    SELECT
      1
    FROM
      gac_contract_compay p
    WHERE
      toc.CONTRACT_ID = p.CONTRACT_ID);
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_COLLECT_CONTRACT' and gpl.operate_key='gac_contract_compay';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_COLLECT_CONTRACT' and gpl.operate_key='insert into GAC_COLLECT_CONTRACT(CONTRACT_ID, BUSINESS_PARTNER_ID, REASON_CODE, SPECIAL_CODE)';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_COLLECT_CONTRACT','insert into GAC_COLLECT_CONTRACT(CONTRACT_ID, BUSINESS_PARTNER_ID, REASON_CODE, SPECIAL_CODE)',log_start_time);
commit;
--执行
insert into GAC_COLLECT_CONTRACT(CONTRACT_ID, BUSINESS_PARTNER_ID, REASON_CODE, SPECIAL_CODE,SME_FLAG)
select toc.CONTRACT_ID, cb.BUSINESS_PARTNER_ID, '01' as REASON_CODE, 'NL' as SPECIAL_CODE,toc.SME_FLAG
from gac_overdue_contract toc, contract_bp cb where toc.sme_flag='N' and toc.contract_id = cb.contract_id and cb.role_cde = '00003';

insert into GAC_COLLECT_CONTRACT(CONTRACT_ID, union_certificate, REASON_CODE, SPECIAL_CODE,SME_FLAG)
select toc.CONTRACT_ID, p.union_Certificate, '01' as REASON_CODE, 'NL' as SPECIAL_CODE,toc.SME_FLAG
from gac_overdue_contract toc,gac_contract_compay p where  toc.sme_flag='Y' and toc.contract_id = p.contract_id;

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_COLLECT_CONTRACT' and gpl.operate_key='insert into GAC_COLLECT_CONTRACT(CONTRACT_ID, BUSINESS_PARTNER_ID, REASON_CODE, SPECIAL_CODE)';
commit;
/**
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_COLLECT_CONTRACT' and gpl.operate_key='update GAC_COLLECT_CONTRACT tcc set tcc.SPECIAL_CODE';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_COLLECT_CONTRACT','update GAC_COLLECT_CONTRACT tcc set tcc.SPECIAL_CODE',log_start_time);
commit;
--执行
update GAC_COLLECT_CONTRACT tcc set tcc.SPECIAL_CODE = (
    select tsc.SPECIAL_CODE from GAC_SPECIAL_CONTRACT tsc where tsc.CONTRACT_ID = tcc.CONTRACT_ID and tsc.valid_flag = 'Y' )
where tcc.CONTRACT_ID in ( select CONTRACT_ID from GAC_SPECIAL_CONTRACT where valid_flag = 'Y' );
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_COLLECT_CONTRACT' and gpl.operate_key='update GAC_COLLECT_CONTRACT tcc set tcc.SPECIAL_CODE';
commit;
**/

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_COLLECT_CONTRACT' and gpl.operate_key='insert into GAC_COLLECT_CONTRACT2';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_COLLECT_CONTRACT','insert into GAC_COLLECT_CONTRACT2',log_start_time);
commit;
/**
--执行
insert into GAC_COLLECT_CONTRACT(CONTRACT_ID, BUSINESS_PARTNER_ID, REASON_CODE, SPECIAL_CODE,SME_FLAG)
select cb.CONTRACT_ID, cb.BUSINESS_PARTNER_ID, '00' as REASON_CODE, tsc.SPECIAL_CODE,'N' from GAC_SPECIAL_CONTRACT tsc, CONTRACT_BP cb
where tsc.CONTRACT_ID = cb.CONTRACT_ID and tsc.valid_flag = 'Y' and cb.ROLE_CDE = '00003' and not exists ( select 1 from GAC_COLLECT_CONTRACT tcc where tcc.CONTRACT_ID = cb.CONTRACT_ID );
commit;
*/
--强制入催合同零售
insert into GAC_COLLECT_CONTRACT(CONTRACT_ID, BUSINESS_PARTNER_ID, REASON_CODE, SPECIAL_CODE,SME_FLAG)
select tsc.CONTRACT_ID, cb.BUSINESS_PARTNER_ID, '00' as REASON_CODE, TSC.STAGE_TAG,'N' as SME_FLAG from BD_MANDATORY_CONTRACT tsc, CONTRACT_BP cb
where TSC.CONTRACT_ID = CB.CONTRACT_ID and TSC.OUT_TAG IS NULL and cb.ROLE_CDE = '00003' and tsc.union_certificate IS NULL and not exists(select 1 from GAC_COLLECT_CONTRACT tcc where tcc.CONTRACT_ID = cb.CONTRACT_ID );
commit;
--强制入催合同SME
insert into GAC_COLLECT_CONTRACT(CONTRACT_ID, union_certificate, REASON_CODE, SPECIAL_CODE,SME_FLAG)
select tsc.CONTRACT_ID, tsc.union_certificate, '00' as REASON_CODE, TSC.STAGE_TAG,'Y' as SME_FLAG from BD_MANDATORY_CONTRACT tsc
where TSC.OUT_TAG IS NULL and tsc.union_certificate IS NOT NULL and not exists( select 1 from GAC_COLLECT_CONTRACT tcc where tsc.union_certificate = tcc.union_certificate );
commit;
--更新强制入催合同与正常入催合同同时出现的强制入催标识
update GAC_COLLECT_CONTRACT GCC set (GCC.REASON_CODE,GCC.SPECIAL_CODE) =
(SELECT '00' , TSC.STAGE_TAG from BD_MANDATORY_CONTRACT tsc WHERE (TSC.CONTRACT_ID = GCC.CONTRACT_ID or tsc.union_certificate = GCC.union_certificate)AND (TSC.OUT_TAG <> 'Y' OR TSC.OUT_TAG IS NULL))
WHERE exists
(SELECT 1 from BD_MANDATORY_CONTRACT tsc WHERE (TSC.CONTRACT_ID = GCC.CONTRACT_ID or tsc.union_certificate = GCC.union_certificate) AND (TSC.OUT_TAG <> 'Y' OR TSC.OUT_TAG IS NULL));
commit;
--如果设置了强制入催的出催，则更新案件信息中的标识
update cm_case_sum ccs set CCS.REASON_CODE = '01' where CCS.REASON_CODE = '00' and
 CCS.CONTRACT_NO in (select bmc.CONTRACT_NO from BD_MANDATORY_CONTRACT bmc where BMC.OUT_TAG = 'Y');
commit;

update cm_case_sum ccs set CCS.REASON_CODE = '01' where CCS.REASON_CODE = '00' and
 CCS.union_certificate in (select bmc.union_certificate from BD_MANDATORY_CONTRACT bmc where BMC.OUT_TAG = 'Y');
commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_COLLECT_CONTRACT' and gpl.operate_key='insert into GAC_COLLECT_CONTRACT2';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_COLLECT_CONTRACT' and gpl.operate_key='insert into GAC_COLLECT_CONTRACT OD';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_COLLECT_CONTRACT','insert into GAC_COLLECT_CONTRACT OD',log_start_time);
commit;
--执行,将在CMS移除了OD标识的合同直接进入待核销队列
insert into GAC_COLLECT_CONTRACT(CONTRACT_ID, BUSINESS_PARTNER_ID, REASON_CODE, SPECIAL_CODE,SME_FLAG)
select  toc.CONTRACT_ID, cb.BUSINESS_PARTNER_ID, '02' as REASON_CODE, 'OD' as SPECIAL_CODE,  'N'  as sme_flag
from contract toc inner join contract_bp cb on toc.contract_id = cb.contract_id left join APPLICATION a on toc.PROPOSAL_NBR = a.application_number  where  toc.request_status_cde not in (24,25,39) and cb.role_cde = '00003'
and toc.external_contract_nbr is not null and toc.overdue_interest_ind ='F' and a.application_type_code !='00002' and a.application_type_code !='00002'  and not  exists(select 1 from GAC_COLLECT_CONTRACT c where toc.contract_id =c.contract_id);

insert into GAC_COLLECT_CONTRACT(CONTRACT_ID, union_certificate, REASON_CODE, SPECIAL_CODE,SME_FLAG)
select  toc.CONTRACT_ID, p.union_certificate, '02' as REASON_CODE, 'OD' as SPECIAL_CODE,  'Y'  as sme_flag
from contract toc inner join gac_contract_compay p on toc.contract_id = p.contract_id left join APPLICATION a on toc.PROPOSAL_NBR = a.application_number  where  toc.request_status_cde not in (24,25,39)
and toc.external_contract_nbr is not null and toc.overdue_interest_ind ='F' and  a.application_type_code ='00002' and a.is_sme_proposal = 'T'  and not exists(select 1 from GAC_COLLECT_CONTRACT c where p.union_certificate =c.union_certificate);


--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_COLLECT_CONTRACT' and gpl.operate_key='insert into GAC_COLLECT_CONTRACT OD';
commit;

--分案前更新外包状态
update CM_CASE_SUM ccs set ccs.out_status = 'N'
where (ccs.out_status <> 'N' or ccs.out_status is null)  and  not EXISTS
(select 1 from
(select trt.case_id,sum(case when trt.closed_time is null THEN 1 else 0 end) nclosect,sum(case when trt.closed_time is not null THEN 1 else 0 end) closect from th_ru_task trt where TRT.task_category_id in
(select task_category_id from th_task_category where case_type_id = 'OUTSR_COLL') group by case_id) temp1
where temp1.case_id = ccs.case_id and temp1.nclosect > 0);
commit;

-- LOGIC END
SELECT SYSTIMESTAMP INTO vs_stop_time FROM DUAL;

INSERT INTO GAC_DATA_TASK_LOG(TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS) VALUES(vs_task_name, vs_task_date, vs_start_time, vs_stop_time, '');

COMMIT;

RETURN;

END HANDLE_COLLECT_CONTRACT;
/

