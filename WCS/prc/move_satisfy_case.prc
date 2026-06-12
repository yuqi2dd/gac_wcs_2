CREATE OR REPLACE PROCEDURE GAC_WCS.MOVE_SATISFY_CASE AS

vs_task_name VARCHAR2(100);
vs_task_date DATE;
vs_start_time TIMESTAMP;
vs_stop_time TIMESTAMP;
log_start_time timestamp;
BEGIN

vs_task_name:='MOVE_SATISFY_CASE';

SELECT CURR_DATE INTO vs_task_date from SM_CUTOVER WHERE CASE_TYPE_ID='0001';

SELECT SYSTIMESTAMP INTO vs_start_time FROM DUAL;

delete from GAC_DATA_TASK_LOG where TASK_NAME = vs_task_name and TASK_DATE = vs_task_date;

-- LOGIC BEGIN
--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='MOVE_SATISFY_CASE' and gpl.operate_key='insert into th_hi_task';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'MOVE_SATISFY_CASE','insert into th_hi_task',log_start_time);
commit;
--执行
-- 将出催案件的任务移入历史
--insert into th_hi_task (select * from th_ru_task task where exists (select 1 from tmp_satisfy_case sc where task.case_id=sc.case_id));
insert into th_hi_task (select * from th_ru_task task where exists (select 1 from tmp_satisfy_case sc where task.case_id=sc.case_id) and not exists
(select 1 from th_hi_task tht where task.task_id = tht.task_id));

--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='MOVE_SATISFY_CASE' and gpl.operate_key='insert into th_hi_task';
commit;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='MOVE_SATISFY_CASE' and gpl.operate_key='delete from th_ru_task task';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'MOVE_SATISFY_CASE','delete from th_ru_task task',log_start_time);
commit;
--执行
--先执行删除代管任务
delete from  BD_CASE_ENTRUSTMENT TASK WHERE EXISTS (SELECT 1 FROM TMP_SATISFY_CASE SC WHERE  TASK.CASE_ID = SC.CASE_ID);
commit;
-- 删除现实表中的任务
delete from th_ru_task task where exists (select 1 from tmp_satisfy_case sc where task.case_id=sc.case_id);
commit;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='MOVE_SATISFY_CASE' and gpl.operate_key='delete from th_ru_task task';
commit;

-- LOGIC END
SELECT SYSTIMESTAMP INTO vs_stop_time FROM DUAL;

INSERT INTO GAC_DATA_TASK_LOG(TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS) VALUES(vs_task_name, vs_task_date, vs_start_time, vs_stop_time, '');

COMMIT;

RETURN;

END MOVE_SATISFY_CASE;
/

