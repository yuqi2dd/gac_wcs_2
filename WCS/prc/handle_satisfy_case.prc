CREATE OR REPLACE PROCEDURE GAC_WCS.HANDLE_SATISFY_CASE AS

vs_task_name VARCHAR2(100);
vs_task_date DATE;
vs_start_time TIMESTAMP;
vs_stop_time TIMESTAMP;
log_start_time timestamp;
BEGIN

vs_task_name:='HANDLE_SATISFY_CASE';

SELECT CURR_DATE INTO vs_task_date from SM_CUTOVER WHERE CASE_TYPE_ID='0001';

SELECT SYSTIMESTAMP INTO vs_start_time FROM DUAL;

delete from GAC_DATA_TASK_LOG where TASK_NAME = vs_task_name and TASK_DATE = vs_task_date;
commit;
-- LOGIC BEGIN

delete from tmp_satisfy_case;
commit;
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_SATISFY_CASE' and gpl.operate_key='insert into TMP_SATISFY_CASE1';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_SATISFY_CASE','insert into TMP_SATISFY_CASE1',log_start_time);
commit;
--执行
-- 非核销 出催案件
insert into TMP_SATISFY_CASE(CASE_ID)
 select cs.case_id from cm_case_sum cs where (cs.write_off_flag<>'Y' or cs.write_off_flag is null) and cs.total_od_amt <=0
 and cs.display_flag='Y'
 and CS.REASON_CODE <> '00'
 and not exists(select 1 from pm_outsource_case oc where cs.case_id=oc.case_id and oc.status='A')
 and not exists(select 1 from th_ru_task t where cs.case_id=t.case_id and t.task_category_id='OUTSRC_CLS' and t.closed_time is null)
 and not exists(select 1 from th_ru_task t where t.case_id=cs.case_id and t.task_category_id in ( select ttc.task_category_id from th_task_category ttc where ttc.case_type_id='LITIG_COLL') and t.closed_time is null);
 commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_SATISFY_CASE' and gpl.operate_key='insert into TMP_SATISFY_CASE1';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_SATISFY_CASE' and gpl.operate_key='insert into TMP_SATISFY_CASE2';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_SATISFY_CASE','insert into TMP_SATISFY_CASE2',log_start_time);
commit;
-- 核销出催案件
 insert into TMP_SATISFY_CASE(CASE_ID)
 select cs.case_id from cm_case_sum cs,bd_writeoffs bw where cs.write_off_flag='Y'
 and cs.case_id=bw.case_id and (bw.PACKAGE_PRINCIPAL+bw.PACKAGE_INTEREST+bw.PACKAGE_CHARGE+bw.WCS_INTEREST+bw.WCS_CHARGE)<=0
 and cs.display_flag='Y'
 and CS.REASON_CODE <> '00'
 and not exists(select 1 from pm_outsource_case oc where cs.case_id=oc.case_id and oc.status='A')
 and not exists(select 1 from th_ru_task t where cs.case_id=t.case_id and t.task_category_id='OUTSRC_CLS' and t.closed_time is null)
 and not exists(select 1 from th_ru_task t where t.case_id=cs.case_id and t.task_category_id in ( select ttc.task_category_id from th_task_category ttc where ttc.case_type_id='LITIG_COLL') and t.closed_time is null);
  commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_SATISFY_CASE' and gpl.operate_key='insert into TMP_SATISFY_CASE2';
commit;


--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_SATISFY_CASE' and gpl.operate_key='update cm_case_sum';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_SATISFY_CASE','update cm_case_sum',log_start_time);
commit;
--执行
update cm_case_sum cc set cc.display_Flag='N',output_Date=vs_task_date where exists(select 1 from TMP_SATISFY_CASE sc where cc.case_id=sc.case_id);
commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_SATISFY_CASE' and gpl.operate_key='update cm_case_sum';
commit;
-- LOGIC END
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_SATISFY_CASE' and gpl.operate_key='update IN_CASE';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_SATISFY_CASE','update IN_CASE',log_start_time);
commit;
 --更新强制入催出催入催信息
update BD_MANDATORY_CONTRACT bmc set BMC.IN_CASE =
(SELECT ccs.DISPLAY_FLAG FROM CM_CASE_SUM CCS WHERE CCS.CONTRACT_ID = BMC.CONTRACT_ID and ccs.sme_flag ='N')
where bmc.union_certificate is null ;
commit;
update BD_MANDATORY_CONTRACT bmc set BMC.IN_CASE =
(SELECT ccs.DISPLAY_FLAG FROM CM_CASE_SUM CCS WHERE CCS.Union_Certificate = BMC.Union_Certificate and ccs.sme_flag ='Y')
where bmc.union_certificate is not null;
commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_SATISFY_CASE' and gpl.operate_key='update IN_CASE';
commit;
-- LOGIC END
SELECT SYSTIMESTAMP INTO vs_stop_time FROM DUAL;

INSERT INTO GAC_DATA_TASK_LOG(TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS) VALUES(vs_task_name, vs_task_date, vs_start_time, vs_stop_time, '');

COMMIT;

RETURN;

END HANDLE_SATISFY_CASE;
/

