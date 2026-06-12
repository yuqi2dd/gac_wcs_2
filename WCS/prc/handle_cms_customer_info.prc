CREATE OR REPLACE PROCEDURE GAC_WCS.HANDLE_CMS_CUSTOMER_INFO AS

  vs_task_name    VARCHAR2(100);
  vs_task_date    DATE;
  vs_start_time   TIMESTAMP;
  vs_stop_time    TIMESTAMP;
  vs_busn_date    DATE;
  CURR_DATE       DATE;
  log_start_time  timestamp;
  LN_INS_COUNTER  NUMBER := 0;
  LN_COMMIT_LABEL NUMBER := 0;
  C_COMMIT_REC    NUMBER := 50000;

  TYPE CAI_TABLE IS TABLE OF BD_CMS_CUSTOMER_ADDRESS_INFO%ROWTYPE;
  CAI_TEMP CAI_TABLE;

--QT 2024-01-12更新wsj lhz，以下
  CURSOR address_cur is
    select cbp.contract_id as CONTRACT_ID,
           bm.business_partner_id as BUSINESS_PARTNER_ID,
           bm.business_partner_nme as BUSINESS_PARTNER_NAME,
           brc.role_dsc as BUSINESS_PARTNER_ROLE,
           cbp.role_cde as BUSINESS_PARTNER_ROLE_CDE,
           atc.address_type_dsc as ADDRESS_TYPE,
           ba.building_nme as ADDRESS_DETAIL,
           'CMS' AS MSG_SOURCE,
           ba.postal_cde as POST_CDE,
           atc.address_type_cde as ADDRESS_TYPE_CDE,
           ba.address_seq,
           ba.state_cde as STATE_CDE,
           (select sc.state_nme
              from state_code sc
             where sc.state_cde = ba.state_cde) as STATE_DSC,
           ba.city_cde as CITY_CDE,
           (select cc.city_nme
              from city_code cc
             where cc.city_cde = ba.city_cde) as CITY_DSC
      from bp_main           bm,
           bp_role_code      brc,
           bp_address        ba,
           address_type_code atc,
           contract_bp       cbp,
   CM_CASE_SUM   ccs
     where ba.business_partner_id = bm.business_partner_id
       and cbp.business_partner_id = bm.business_partner_id
       and atc.address_type_cde = ba.address_type_cde
       and cbp.role_cde = brc.role_cde
       and cbp.role_cde in ('00003', '00004', '00005')
       AND cbp.business_partner_id = ccs.business_partner_id
       AND ccs.DISPLAY_FLAG ='Y'
       AND ccs.SME_FLAG = 'N'
     UNION ALL
    select cbp.contract_id as CONTRACT_ID,
           bm.business_partner_id as BUSINESS_PARTNER_ID,
           bm.business_partner_nme as BUSINESS_PARTNER_NAME,
           brc.role_dsc as BUSINESS_PARTNER_ROLE,
           cbp.role_cde as BUSINESS_PARTNER_ROLE_CDE,
           atc.address_type_dsc as ADDRESS_TYPE,
           ba.building_nme as ADDRESS_DETAIL,
           'CMS' AS MSG_SOURCE,
           ba.postal_cde as POST_CDE,
           atc.address_type_cde as ADDRESS_TYPE_CDE,
           ba.address_seq,
           ba.state_cde as STATE_CDE,
           (select sc.state_nme
              from state_code sc
             where sc.state_cde = ba.state_cde) as STATE_DSC,
           ba.city_cde as CITY_CDE,
           (select cc.city_nme
              from city_code cc
             where cc.city_cde = ba.city_cde) as CITY_DSC
      from bp_main           bm,
           bp_role_code      brc,
           -- 先在 bp_address 内部取每个客户 address_seq 最小的一条，避免 group by + in 带来的大临时段消耗
           (select building_nme,
                   postal_cde,
                   address_seq,
                   state_cde,
                   city_cde,
                   business_partner_id,
                   address_type_cde
              from (select b.building_nme,
                           b.postal_cde,
                           b.address_seq,
                           b.state_cde,
                           b.city_cde,
                           b.business_partner_id,
                           b.address_type_cde,
                           row_number() over(partition by b.business_partner_id order by b.address_seq) as rn
                      from bp_address b)
             where rn = 1) ba,
           address_type_code atc,
           contract_bp       cbp,
           CM_CASE_SUM       ccs
     where ba.business_partner_id = bm.business_partner_id
       and cbp.business_partner_id = bm.business_partner_id
       and atc.address_type_cde = ba.address_type_cde
       and cbp.role_cde = brc.role_cde
       and cbp.role_cde in ('00003', '00004', '00005')
       AND cbp.business_partner_id = ccs.business_partner_id
       AND cbp.CONTRACT_ID = ccs.CONTRACT_ID
       AND ccs.DISPLAY_FLAG ='Y'
       AND ccs.SME_FLAG = 'Y';

----2024-01-12更新wsj lhz ,以上

BEGIN

  vs_task_name := 'HANDLE_CMS_CUSTOMER_INFO';

  SELECT PROCESSING_DTE INTO vs_task_date from processing_date;

  SELECT CURR_DATE
    INTO vs_busn_date
    FROM SM_CUTOVER
   WHERE CASE_TYPE_ID = '0001';

  SELECT SYSTIMESTAMP INTO vs_start_time FROM DUAL;

  delete from GAC_DATA_TASK_LOG
   where TASK_NAME = vs_task_name
     and TASK_DATE = vs_task_date;
  --delete from BD_CMS_CUSTOMER_ADDRESS_INFO;

  -- LOGIC BEGIN
  --handle BD_CMS_CUSTOMER_PHONE_INFO
  delete from BD_CMS_CUSTOMER_PHONE_INFO;
  --清除对应日志
  delete from GAC_PROC_LOG gpl
   where gpl.biz_date = vs_task_date
     and gpl.proc_name = 'HANDLE_CMS_CUSTOMER_INFO'
     and gpl.operate_key = 'insert into BD_CMS_CUSTOMER_PHONE_INFO';
  commit;
  --插入执行日志
  SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;

  insert into GAC_PROC_LOG
    (BIZ_DATE, PROC_NAME, OPERATE_KEY, START_TIME)
  values
    (vs_task_date,
     'HANDLE_CMS_CUSTOMER_INFO',
     'insert into BD_CMS_CUSTOMER_PHONE_INFO',
     log_start_time);
  commit;
  insert into BD_CMS_CUSTOMER_PHONE_INFO
    (CONTRACT_ID,
     BUSINESS_PARTNER_ID,
     BUSINESS_PARTNER_NAME,
     BUSINESS_PARTNER_ROLE_CDE,
     BUSINESS_PARTNER_ROLE,
     PHONE_TYPE,
     PHONE_TYPE_CDE,
     AREA_CODE,
     COUNTRY_CODE,
     PHONE_NBR,
     PHONE_SEQ,
     MSG_SOURCE)
    select cbp.contract_id as CONTRACT_ID,
           bm.business_partner_id as BUSINESS_PARTNER_ID,
           bm.business_partner_nme as BUSINESS_PARTNER_NAME,
           br.role_cde as BUSINESS_PARTNER_ROLE_CDE,
           brc.role_dsc as BUSINESS_PARTNER_ROLE,
           btc.phone_type_dsc as PHONE_TYPE,
           btc.phone_type_cde as PHONE_TYPE_CDE,
           bpp.area_cde as AREA_CODE,
           bpp.country_cde as COUNTRY_CODE,
           bpp.phone_nbr as PHONE_NBR,
           bpp.phone_seq,
           'CMS' AS MSG_SOURCE
      from bp_main         bm,
           bp_role         br,
           bp_role_code    brc,
           bp_phone        bpp,
           phone_type_code btc,
           contract_bp     cbp
     where br.business_partner_id = bm.business_partner_id
       and bpp.business_partner_id = bm.business_partner_id
       and cbp.business_partner_id = bm.business_partner_id
       and btc.phone_type_cde = bpp.phone_type_cde
       and cbp.role_cde = brc.role_cde
       and br.role_cde = brc.role_cde
       and br.role_cde in ('00003', '00004', '00005');
  SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
  update GAC_PROC_LOG gpl
     set gpl.end_time = log_start_time
   where gpl.biz_date = vs_task_date
     and gpl.proc_name = 'HANDLE_CMS_CUSTOMER_INFO'
     and gpl.operate_key = 'insert into BD_CMS_CUSTOMER_PHONE_INFO';
  commit;

  --清除对应日志
  delete from GAC_PROC_LOG gpl
   where gpl.biz_date = vs_task_date
     and gpl.proc_name = 'HANDLE_CMS_CUSTOMER_INFO'
     and gpl.operate_key = 'insert into BD_CMS_CUSTOMER_ADDRESS_INFO';
  commit;
  --插入执行日志
  SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;

  insert into GAC_PROC_LOG
    (BIZ_DATE, PROC_NAME, OPERATE_KEY, START_TIME)
  values
    (vs_task_date,
     'HANDLE_CMS_CUSTOMER_INFO',
     'insert into BD_CMS_CUSTOMER_ADDRESS_INFO',
     log_start_time);
  commit;

  --handle BD_CMS_CUSTOMER_ADDRESS_INFO
  LN_INS_COUNTER := 0;
  EXECUTE IMMEDIATE 'truncate table BD_CMS_CUSTOMER_ADDRESS_INFO';

  OPEN address_cur;
  LOOP
    BEGIN
      FETCH address_cur BULK COLLECT
        INTO CAI_TEMP LIMIT C_COMMIT_REC;
      IF CAI_TEMP.COUNT > 0 THEN
        FORALL LN_IDX IN CAI_TEMP.FIRST .. CAI_TEMP.LAST
          INSERT INTO BD_CMS_CUSTOMER_ADDRESS_INFO
          VALUES CAI_TEMP
            (LN_IDX);
        LN_INS_COUNTER  := LN_INS_COUNTER + CAI_TEMP.COUNT;
        LN_COMMIT_LABEL := LN_COMMIT_LABEL + CAI_TEMP.COUNT;
        --CLEAR TABLE VARIABLE
        CAI_TEMP.DELETE;
        -- COMMIT IF V_COMMIT_LABEL = 50000
        IF LN_COMMIT_LABEL >= C_COMMIT_REC THEN
          BEGIN
            COMMIT;
            LN_COMMIT_LABEL := 0;
          END;
        END IF;
      ELSE
        EXIT;
      END IF;
      EXIT WHEN address_cur%NOTFOUND;
    END;
  END LOOP;
  COMMIT;
  CLOSE address_cur;
  COMMIT;

  SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
  update GAC_PROC_LOG gpl
     set gpl.end_time = log_start_time
   where gpl.biz_date = vs_task_date
     and gpl.proc_name = 'HANDLE_CMS_CUSTOMER_INFO'
     and gpl.operate_key = 'insert into BD_CMS_CUSTOMER_ADDRESS_INFO';
  commit;

  --handle BD_CMS_CUSTOMER_EMAIL_INFO
  delete from BD_CMS_CUSTOMER_EMAIL_INFO;
  --清除对应日志
  delete from GAC_PROC_LOG gpl
   where gpl.biz_date = vs_task_date
     and gpl.proc_name = 'HANDLE_CMS_CUSTOMER_INFO'
     and gpl.operate_key = 'insert into BD_CMS_CUSTOMER_EMAIL_INFO';
  commit;
  --插入执行日志
  SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;

  insert into GAC_PROC_LOG
    (BIZ_DATE, PROC_NAME, OPERATE_KEY, START_TIME)
  values
    (vs_task_date,
     'HANDLE_CMS_CUSTOMER_INFO',
     'insert into BD_CMS_CUSTOMER_EMAIL_INFO',
     log_start_time);
  commit;

  insert into BD_CMS_CUSTOMER_EMAIL_INFO
    (CONTRACT_ID,
     BUSINESS_PARTNER_ID,
     BUSINESS_PARTNER_NAME,
     BUSINESS_PARTNER_ROLE_CDE,
     BUSINESS_PARTNER_ROLE,
     EMAIL_ADDRESS,
     EMAIL_SEQ,
     MSG_SOURCE)
    select cbp.contract_id as CONTRACT_ID,
           bm.business_partner_id as BUSINESS_PARTNER_ID,
           bm.business_partner_nme as BUSINESS_PARTNER_NAME,
           br.role_cde as BUSINESS_PARTNER_ROLE_CDE,
           brc.role_dsc as BUSINESS_PARTNER_ROLE,
           be.email_add as EMAIL_ADDRESS,
           be.email_seq as EMAIL_SEQ,
           'CMS' AS MSG_SOURCE
      from bp_main      bm,
           bp_role      br,
           bp_role_code brc,
           bp_email     be,
           contract_bp  cbp
     where br.business_partner_id = bm.business_partner_id
       and be.business_partner_id = bm.business_partner_id
       and cbp.business_partner_id = bm.business_partner_id
       and cbp.role_cde = brc.role_cde
       and br.role_cde = brc.role_cde
       and br.role_cde in ('00003', '00004', '00005');

  SELECT SYSTIMESTAMP INTO log_start_time FROM DUAL;
  update GAC_PROC_LOG gpl
     set gpl.end_time = log_start_time
   where gpl.biz_date = vs_task_date
     and gpl.proc_name = 'HANDLE_CMS_CUSTOMER_INFO'
     and gpl.operate_key = 'insert into BD_CMS_CUSTOMER_EMAIL_INFO';
  commit;
  -- LOGIC END

  SELECT SYSTIMESTAMP INTO vs_stop_time FROM DUAL;

  INSERT INTO GAC_DATA_TASK_LOG
    (TASK_NAME, TASK_DATE, START_TIME, STOP_TIME, COMMENTS)
  VALUES
    (vs_task_name, vs_task_date, vs_start_time, vs_stop_time, '');

  COMMIT;

  RETURN;

END HANDLE_CMS_CUSTOMER_INFO;
/

