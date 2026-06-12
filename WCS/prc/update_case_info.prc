CREATE OR REPLACE PROCEDURE GAC_WCS.UPDATE_CASE_INFO AS

vs_task_name VARCHAR2(100);
vs_task_date DATE;
vs_start_time TIMESTAMP;
vs_stop_time TIMESTAMP;
log_start_time timestamp;
BEGIN

vs_task_name:='UPDATE_CASE_INFO';

SELECT PROCESSING_DTE INTO vs_task_date from processing_date;

SELECT SYSTIMESTAMP INTO vs_start_time FROM DUAL;

delete from GAC_DATA_TASK_LOG where TASK_NAME = vs_task_name and TASK_DATE = vs_task_date;

-- LOGIC BEGIN
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET REGION_CDE';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CASE_INFO','UPDATE CM_CASE_SUM SET REGION_CDE',log_start_time);
commit;
--执行
-- 更新区域信息
UPDATE cm_contract_sum SET REGION_CDE = (
  SELECT REGION_CODE FROM CT_CITY_INFO WHERE CITY_CODE = cm_contract_sum.CITY_CDE
) WHERE display_flag='Y' and  EXISTS ( SELECT 1 FROM CT_CITY_INFO WHERE CITY_CODE = cm_contract_sum.CITY_CDE );
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='UPDATE CM_CASE_SUM SET REGION_CDE';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='update cm_case_sum cs set cs.field_type_flag=F';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CASE_INFO','update cm_case_sum cs set cs.field_type_flag=F',log_start_time);
commit;
--执行
-- 更新实地标识
update cm_contract_sum cs set cs.field_type_flag='F' where cs.display_flag='Y' and  exists (
       select 1 from ct_field_city fc where fc.city_cde=cs.city_cde and fc.is_controller='N'
);
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='update cm_case_sum cs set cs.field_type_flag=F';
commit;


--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='update cm_case_sum cs set cs.field_type_flag=C';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CASE_INFO','update cm_case_sum cs set cs.field_type_flag=C',log_start_time);
commit;
--执行
update cm_contract_sum cs set cs.field_type_flag='C' where cs.display_flag='Y' and  exists (
       select 1 from ct_field_city fc where fc.city_cde=cs.city_cde and fc.is_controller='Y'
);

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='update cm_case_sum cs set cs.field_type_flag=C';
commit;


--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='update cm_case_sum cs set cs.field_type_flag=N';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CASE_INFO','update cm_case_sum cs set cs.field_type_flag=N',log_start_time);
commit;
--执行
update cm_contract_sum cs set cs.field_type_flag='N' where cs.display_flag='Y' and not exists (
       select 1 from ct_field_city fc where fc.city_cde=cs.city_cde
);

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='update cm_case_sum cs set cs.field_type_flag=N';
commit;

--外包状态
update cm_case_sum ccs set out_status = (
select temp1.out_status from
(select case_id,case when sum(ocount)>0 then 'O'  when sum(pcount)>0 then 'P'  when sum(clscount)>0 then 'OC' else 'N' end as out_status from (
select case_id,case when task_category_id = 'PRE_OUTSOC' then 1 else 0 end as pcount,
     case  WHEN task_category_id = 'OUTSRC_CLS' THEN 1 else 0 end as clscount,
     case  WHEN TASK_CATEGORY_ID LIKE  'OUTSOC_%' THEN 1 else 0 end as ocount
from th_ru_task  where closed_time is null and  task_category_id in
(select task_category_id from th_task_category where case_type_id = 'OUTSR_COLL')
) group by case_id) temp1 where ccs.case_id = temp1.case_id)
where exists
(select 1 from
(select case_id,case when task_category_id = 'PRE_OUTSOC' then 'P'
      WHEN task_category_id = 'OUTSRC_CLS' THEN 'OC'
      WHEN TASK_CATEGORY_ID LIKE  'OUTSOC_%' THEN 'O'
      ELSE 'N' END  as out_status
from th_ru_task  where closed_time is null and  task_category_id in
(select task_category_id from th_task_category where case_type_id = 'OUTSR_COLL')) temp1 where ccs.case_id = temp1.case_id) ;
commit;

update CM_CASE_SUM ccs set out_status = (
select 'N' from
(select case_id,sum(case when trt.closed_time is null THEN 1 else 0 end) nclosect,sum(case when trt.closed_time is not null THEN 1 else 0 end) closect from th_ru_task trt where TRT.task_category_id in
(select task_category_id from th_task_category where case_type_id = 'OUTSR_COLL') group by case_id) temp1
where temp1.case_id = ccs.case_id and temp1.nclosect = 0)
WHERE EXISTS
(select 1 from
(select case_id,sum(case when trt.closed_time is null THEN 1 else 0 end) nclosect,sum(case when trt.closed_time is not null THEN 1 else 0 end) closect from th_ru_task trt where TRT.task_category_id in
(select task_category_id from th_task_category where case_type_id = 'OUTSR_COLL') group by case_id) temp1
where temp1.case_id = ccs.case_id and temp1.nclosect = 0);
commit;

--外包关闭时间
update cm_case_sum ccs set ccs.out_closed_date = (
select temp1.closed_dt from
(select case_id,max(closed_time) as closed_dt from
th_ru_task  where closed_time is not null and  task_category_id in
(select task_category_id from th_task_category where case_type_id = 'OUTSR_COLL') and task_category_id <> 'OUTSRC_CLS'  group by case_id) temp1
 where ccs.case_id = temp1.case_id )
 where exists
 (select 1  from
(select case_id,max(closed_time) as closed_dt from
th_ru_task  where closed_time is not null and  task_category_id in
(select task_category_id from th_task_category where case_type_id = 'OUTSR_COLL') and task_category_id <> 'OUTSRC_CLS'  group by case_id) temp1
 where ccs.case_id = temp1.case_id );
commit;

--更新复联案件的失联标识
update cm_case_sum ccs set ccs.lost_Contact_Flag = 'N'
WHERE EXISTS
(SELECT 1 from bd_cust_collection bcc, sm_cutover sc where ccs.case_id = bcc.case_id and bcc.collection_code_name = 'RR'
AND trunc(bcc.create_datetime,'dd') = trunc(sc.pre_date,'dd'));
COMMIT;
-- LOGIC END

-- 更新免电催标识，当天入催才更新
update cm_contract_sum ccs set ccs.low_risk_flag = (select case when (rc.low_risk_flag = '1' or rc.low_risk_flag = '2') then 'Y' else  'N' end as low_risk_flag  from wcs_low_risk_contract rc where rc.contract_id = ccs.contract_id)
where ccs.display_flag = 'Y' and exists (select 1 from cm_case_sum cs where ccs.case_id = cs.case_id and cs.input_date = (select s.curr_date from sm_cutover s where s.case_type_id ='0001')) and exists (select 1 from  wcs_low_risk_contract rc where rc.contract_id = ccs.contract_id);
COMMIT;

-- 插入历史
insert into wcs_low_risk_contract_his(period_id,contract_id,low_risk_flag,cm_flag,create_date)
select period_id,contract_id,low_risk_flag, case when (rc.low_risk_flag = '1' or rc.low_risk_flag = '2') then 'Y' else  'N' end as cm_flag,sysdate  from wcs_low_risk_contract rc where exists (select 1 from cm_case_sum ccs where ccs.display_flag = 'Y' and ccs.input_date = (select s.curr_date from sm_cutover s where s.case_type_id ='0001') and ccs.contract_id = rc.contract_id );
COMMIT;

-- 更新催收评分，当天入催才更新
UPDATE CM_CONTRACT_SUM ccs SET ccs.SCORE_CARD = (SELECT TEMP.ttl_scr FROM (SELECT ROW_NUMBER () OVER (PARTITION BY BF.CONTRACT_ID ORDER BY BF.PERIOD_ID DESC nulls last) rn, bf.CONTRACT_ID,BF.TTL_SCR FROM
bl_rtl_con_clt_scr_fact bf ) temp WHERE temp.rn = 1 AND CCS.CONTRACT_ID = temp.contract_id )WHERE ccs.display_flag = 'Y' AND exists (select 1 from cm_case_sum cs where ccs.case_id = cs.case_id and cs.input_date = (select s.curr_date from sm_cutover s where s.case_type_id ='0001'));
COMMIT;
-- 更新M2催收评分，非当日入催也更新
UPDATE CM_CONTRACT_SUM ccs SET ccs.M2_SCORE_CARD = (SELECT TEMP.ttl_scr_m2 FROM (SELECT ROW_NUMBER () OVER (PARTITION BY BF.CONTRACT_ID ORDER BY BF.PERIOD_ID DESC nulls last) rn, bf.CONTRACT_ID,BF.TTL_SCR_M2 FROM
bl_rtl_con_clt_scr_fact_m2 bf ) temp WHERE temp.rn = 1 AND CCS.CONTRACT_ID = temp.contract_id )WHERE ccs.display_flag = 'Y' ;
COMMIT;

-- 更新联合贷标识，入催当天才更新，只针对零售合同案件
UPDATE CM_CASE_SUM ccs SET JL_FLAG = (SELECT CASE WHEN c.JNT_IND = 'T' THEN 'Y' ELSE 'N' END FROM CONTRACT c WHERE ccs.CONTRACT_ID = c.CONTRACT_ID )
WHERE ccs.INPUT_DATE = (SELECT s.curr_date FROM sm_cutover s WHERE s.case_type_id = '0001')
AND ccs.SME_FLAG ='N';


-- 更新免抵押标识
update cm_contract_sum ccs set ccs.MORTAGE_FLAG = (select md.MORTAGE_FLAG  from CONTRACT_MORTAGE_DTL md where md.contract_id = ccs.contract_id)
where ccs.display_flag = 'Y' and exists (select 1 from  CONTRACT_MORTAGE_DTL rc where rc.contract_id = ccs.contract_id);
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='update cm_case_sum';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CASE_INFO','update cm_case_sum',log_start_time);
commit;
--执行
update cm_case_sum cs set (REGION_CDE,field_type_flag,low_risk_flag,MORTAGE_FLAG,SCORE_CARD,M2_SCORE_CARD)=
(select REGION_CDE,field_type_flag,low_risk_flag,MORTAGE_FLAG,SCORE_CARD,M2_SCORE_CARD
from cm_contract_sum ccs where  ccs.case_id = cs.case_id and ccs.overdue_dd =(select max(s.overdue_dd) from cm_contract_sum s where s.case_id =ccs.case_id )and rownum =1 )where cs.display_flag ='Y' and exists (select 1 from cm_contract_sum ccs where  ccs.case_id = cs.case_id );
commit;

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='update cm_case_sum';
commit;
-- LOGIC END

/**--更新车辆主信息（车架号、车牌号）--START
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='update cm_case_sum cs set carMainInfo';
commit;

--插入执行日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'UPDATE_CASE_INFO','update cm_case_sum cs set carMainInfo',log_start_time);
commit;

--执行-更新车辆主信息
update cm_case_sum t set
(t.vin_nbr ,t.vehicle_reg_nbr)=
(SELECT bcim.vin_nbr,bcim.vehicle_no FROM bd_car_info_main bcim)
where exists (SELECT 1 FROM bd_car_info_main bci where t.case_id = bci.case_id);

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='UPDATE_CASE_INFO' and gpl.operate_key='update cm_case_sum cs set carMainInfo';

commit;
--更新车辆主信息（车架号、车牌号）--END
**/

SELECT SYSTIMESTAMP INTO vs_stop_time FROM DUAL;

INSERT INTO GAC_DATA_TASK_LOG(TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS) VALUES(vs_task_name, vs_task_date, vs_start_time, vs_stop_time, '');

COMMIT;

RETURN;

END UPDATE_CASE_INFO;
/

