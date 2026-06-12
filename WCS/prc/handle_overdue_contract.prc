CREATE OR REPLACE PROCEDURE GAC_WCS.HANDLE_OVERDUE_CONTRACT AS

vs_task_name VARCHAR2(100);
vs_task_date DATE;
vs_start_time TIMESTAMP;
vs_stop_time TIMESTAMP;
log_start_time timestamp;
BEGIN

vs_task_name:='HANDLE_OVERDUE_CONTRACT';

SELECT PROCESSING_DTE INTO vs_task_date from processing_date;

SELECT SYSTIMESTAMP INTO vs_start_time FROM DUAL;

delete from GAC_DATA_TASK_LOG where TASK_NAME = vs_task_name and TASK_DATE = vs_task_date;

-- LOGIC BEGIN

-- 合同状态 D N L F ''

delete from GAC_OVERDUE_CONTRACT;

--清除对应日志
delete from GAC_PROC_LOG gpl where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_OVERDUE_CONTRACT' and gpl.operate_key='insert into GAC_OVERDUE_CONTRACT(CONTRACT_ID, DUE_DATE, DUE_DAYS)';
commit;
--插入执行日志
 SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
insert into GAC_PROC_LOG(BIZ_DATE,PROC_NAME,OPERATE_KEY,START_TIME)values(vs_task_date,'HANDLE_OVERDUE_CONTRACT','insert into GAC_OVERDUE_CONTRACT(CONTRACT_ID, DUE_DATE, DUE_DAYS)',log_start_time);
commit;
--执行
insert into GAC_OVERDUE_CONTRACT(CONTRACT_ID, DUE_DATE, DUE_DAYS,sme_flag)
select C.CONTRACT_ID, min(DUE_DTE) as DUE_DATE, max(DUE_DAYS) as DUE_DAYS,case when sum(sme_flag) >0  then 'Y' else 'N' end as sme_flag from (
select  C.CONTRACT_ID,DUE_DTE,PD.PROCESSING_DTE - RP.DUE_DTE as DUE_DAYS ,case when a.application_type_code ='00002' and a.is_sme_proposal = 'T' then 1 else 0 end as sme_flag
from CONTRACT C inner join REPAYMENT_PLAN RP on  C.CONTRACT_ID = RP.CONTRACT_ID left join PROCESSING_DATE PD on 1 = 1 left join APPLICATION a on  a.application_number = C.proposal_nbr
where C.LIVE_STS = 'L' and RP.CMP_RECEIVABLE_AMT > 0 and C.OVERDUE_DD > 0
)c
group by C.CONTRACT_ID
having max(DUE_DAYS) > 0;
--更新日志
SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
update  GAC_PROC_LOG gpl set gpl.end_time=log_start_time where gpl.biz_date=vs_task_date and gpl.proc_name='HANDLE_OVERDUE_CONTRACT' and gpl.operate_key='insert into GAC_OVERDUE_CONTRACT(CONTRACT_ID, DUE_DATE, DUE_DAYS)';
commit;
-- LOGIC END

SELECT SYSTIMESTAMP INTO vs_stop_time FROM DUAL;

INSERT INTO GAC_DATA_TASK_LOG(TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS) VALUES(vs_task_name, vs_task_date, vs_start_time, vs_stop_time, '');

COMMIT;

RETURN;

END HANDLE_OVERDUE_CONTRACT;
/

