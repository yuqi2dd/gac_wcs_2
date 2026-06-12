create or replace procedure gac_wcs.proc_writeoff_Interest
as
    vi_curr_date DATE;
    vi_proc_date DATE;
    vi_next_date DATE;
 begin
    select CURR_BUSI_DATE,PROC_DATE,NEXT_DATE into vi_curr_date,vi_proc_date,vi_next_date from PROC_DATE_TMP; --变量赋值
        dbms_output.put_line('process curr_date:'|| vi_curr_date);
        dbms_output.put_line('process proc_date:'|| vi_proc_date);
    while vi_curr_date >= vi_proc_date
        loop
            dbms_output.put_line('process:'|| vi_proc_date);

            --计算利,并保存利息
            INSERT INTO BD_INTEREST (
                INTEREST_ID,
                CASE_ID,
                CONTRACT_ID,
                PACKAGE_PRINCIPAL,
                PACKAGE_INTEREST,
                PACKAGE_CHARGE,
                WCS_INTEREST,
                WCS_DATE,
                WCS_BEFOREINTEREST)
            select
                sys_guid(),
                BW.CASE_ID,
                BW.CONTRACT_ID,
                BW.PACKAGE_PRINCIPAL,
                BW.PACKAGE_INTEREST,
                BW.PACKAGE_CHARGE,
                case when nvl(bw.WCS_INTEREST,0) = 0 then
                        (BW.PACKAGE_PRINCIPAL + BW.PACKAGE_INTEREST) * FA.ACTUAL_RTE * 1.5 / 36000
                     else
                         nvl(bw.WCS_INTEREST,0) + (nvl(BI.WCS_INTEREST,0)) * FA.ACTUAL_RTE * 1.5 / 36000 + (BW.PACKAGE_PRINCIPAL + BW.PACKAGE_INTEREST) * FA.ACTUAL_RTE * 1.5 / 36000
                     end,
                 vi_PROC_DATE-1,
                BW.WCS_INTEREST
            from FINANCIAL_AGREEMENT fa,BD_WRITEOFFS bw
            left join BD_INTEREST bi on BW.CONTRACT_ID = bi.CONTRACT_ID and to_char(BI.WCS_DATE,'yyyy-mm-dd')  = to_char(vi_proc_date-2,'yyyy-mm-dd')
            where BW.CONTRACT_ID = FA.CONTRACT_ID and
                    bw.NCA_WRITEOFF_FLAG='N'
                    and BW.CONTRACTNO in (select brt.contract_no from bd_repay_temp brt where trunc(brt.entry_time) < vi_PROC_DATE)
                    --and BW.CONTRACT_ID not in (select CONTRACT_ID from BD_FEE_WAIVEOFF where waive_type in (4,5,6,7,8))
                    --and bw.contractno in (select contractno from MIDDLEWRITEOFF Where approveddate >='20141201' And   approveddate <='20141231')
                and bw.APPROVED_DATE < vi_proc_date;
            commit;
            --更新核销表中的wcs产生利息
            update BD_WRITEOFFS bw set BW.WCS_INTEREST =
            (select BI.WCS_INTEREST from BD_INTEREST bi where BI.CASE_ID = BW.CASE_ID and BI.WCS_DATE = vi_proc_date-1)
            where exists
             (select 1 from BD_INTEREST bi where BI.CASE_ID = BW.CASE_ID and BI.WCS_DATE = vi_proc_date-1)
                and bw.APPROVED_DATE < vi_proc_date and  BW.CONTRACTNO in
             (select brt.contract_no from bd_repay_temp brt where trunc(brt.entry_time) < vi_PROC_DATE);
            -- and bw.contractno in (select contractno from MIDDLEWRITEOFF Where approveddate >='20141201' And   approveddate <='20141231')

            commit;
            --入账异常后存在WCS利息减免的，先冲减相应的利息
            update BD_WRITEOFFS bw set BW.WCS_INTEREST =
            (select BW.WCS_INTEREST - nvl(brs.reayment_amt,0) from bd_repay_succ brs where BW.CASE_ID = brs.case_id and brs.in_type = 'W' and trunc(brs.entry_time) = trunc(vi_proc_date))
            where exists
            (select 1 from bd_repay_succ brs where BW.CASE_ID = brs.case_id and brs.in_type = 'W' and trunc(brs.entry_time) = trunc(vi_proc_date));
            commit;

            update bd_writeoffs bw set (bw.package_principal,bw.package_interest,bw.wcs_interest,bw.package_charge,bw.wcs_charge)=
            (select
            --减打包本金
            case when (bre.repayment_amt-bw.package_principal)>= 0 then 0 else  (bw.package_principal-bre.repayment_amt) end,
            --减打包利息
            case when (bre.repayment_amt-bw.package_principal) > 0 then
                      case when (bre.repayment_amt-bw.package_principal-bw.package_interest) >= 0 then 0 else (bw.package_principal+bw.package_interest-bre.repayment_amt) end
                      else bw.package_interest end,
            --WCS产生利息
            case when (bre.repayment_amt-bw.package_principal-bw.package_interest) >0 then
                      case when (bre.repayment_amt-bw.package_principal-bw.package_interest-bw.wcs_interest) >= 0 then 0
                           else (bw.package_principal+bw.package_interest+bw.wcs_interest-bre.repayment_amt) end
                      else bw.wcs_interest end,
            --打包费用
            case when (bre.repayment_amt-bw.package_principal-bw.package_interest-bw.wcs_interest) > 0 then
                      case when (bre.repayment_amt-bw.package_principal-bw.package_interest-bw.wcs_interest-bw.package_charge) >= 0
                      then 0 else (bw.package_principal+bw.package_interest+bw.wcs_interest+bw.package_charge-bre.repayment_amt) end
                      else bw.package_charge end,
            --wcs产生费用
            case when (bre.repayment_amt-bw.package_principal-bw.package_interest-bw.package_charge-bw.wcs_interest) >0 then
                      case when (bre.repayment_amt-bw.package_principal-bw.package_interest-bw.package_charge-bw.wcs_interest-bw.wcs_charge) > 0 then 0 else (bw.package_principal+bw.package_interest+bw.package_charge+bw.wcs_interest+bw.wcs_charge-bre.repayment_amt) end
                      else bw.wcs_charge end
                        from (select b.case_id,sum(b.reayment_amt) as repayment_amt from bd_repay_succ b left join cm_case_sum c on c.case_id=b.case_id
                        where b.in_type = 'R' and trunc(b.entry_time) = trunc(vi_proc_date)
                        group by  b.case_id) bre
            where bw.case_id= bre.case_id )
            where exists
            (select 1 from bd_repay_succ brs
            where bw.case_id=brs.case_id and brs.in_type = 'R' and trunc(brs.entry_time) = trunc(vi_proc_date));
            commit;

            --更新日期
            vi_proc_date := vi_proc_date +1;
            vi_next_date := vi_next_date +1;
            update PROC_DATE_TMP pdt set pdt.proc_date = vi_proc_date,pdt.next_date = vi_next_date;
            commit;
        end loop;
        dbms_output.put_line('process end');
end;
/

