package net.atos.wcs.etconfig;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.utils.StringUtils;

import java.util.Map;

/**
 * 计算提前还款手续费工具类
 */
public class EtChargeUtils {

    private final static Logger logger = LoggerFactory.getLogger(EtChargeUtils.class);
    /**
     * 通过合同ID，查询"提前还款补偿金比例规则"获取，提前还款手续费比例
     *
     * @param contractId 合同号
     * @param etConfigType 补偿金类型：1-补偿金，2-补偿金参考
     * @return
     */
    public static String getEtChargePercentage(String contractId, String etConfigType) {
        if (StringUtils.isNullOrEmpty(etConfigType) || StringUtils.isNullOrEmpty(contractId)) {
            throw new RuntimeException("查询\"提前还款补偿金比例规则\"，获取提前还款手续费比例，合同号和补偿金类型都不能为空");
        }
        String etChargePercentage = "0";
        try {

            SqlBuilder sqlBuilderCustSum = SQL.begin().sql("SELECT\n" +
                    "\tccs.CONTRACT_ID ,\n" +
                    "\tccs.OVERDUE_DD,\n" +
                    "\tccs.REQUEST_STATUS_DSC,\n" +
                    "\tccs.FINANCIAL_PRODUCT_NME ,\n" +
                    "\tccs.PAID_TERMS,\n" +
                    "\tfa.CUSTOMER_RTE\n" +
                    "FROM\n" +
                    "\tCM_CASE_SUM ccs\n" +
                    "LEFT JOIN FINANCIAL_AGREEMENT fa ON\n" +
                    "\tfa.CONTRACT_ID = CCS.CONTRACT_ID\n" +
                    "WHERE\n" +
                    "\tccs.CONTRACT_ID = ?", contractId);
            Map mapCustSum = JdbcTemplateEx.getInstance().findFirst(sqlBuilderCustSum.end());

            SqlBuilder sqlBuilder = SQL.begin().sql("SELECT " +
                    "ET_CHARGE_PERCENTAGE as etChargePercentage " +
                    "FROM " +
                    "CT_ET_CONFIG where IS_VALID='Y' ");
            sqlBuilder.sql(" AND ET_CONFIG_TYPE = ? ", etConfigType);
            sqlBuilder.sql(" AND (RENTAL_ID_START <= ? OR RENTAL_ID_START is null OR RENTAL_ID_START = '')", mapCustSum.get("PAID_TERMS"));
            sqlBuilder.sql(" AND (RENTAL_ID_END >= ? OR RENTAL_ID_END is null OR RENTAL_ID_END = '')", mapCustSum.get("PAID_TERMS"));
            sqlBuilder.sql(" AND (CUSTOMER_RTE_START <= ? OR CUSTOMER_RTE_START is null OR CUSTOMER_RTE_START = '')", mapCustSum.get("CUSTOMER_RTE"));
            sqlBuilder.sql(" AND (CUSTOMER_RTE_END >= ? OR CUSTOMER_RTE_END is null OR CUSTOMER_RTE_END = '')", mapCustSum.get("CUSTOMER_RTE"));
            sqlBuilder.sql(" AND (OVERDUE_DD_START <= ? OR OVERDUE_DD_START is null OR OVERDUE_DD_START = '')", mapCustSum.get("OVERDUE_DD"));
            sqlBuilder.sql(" AND (OVERDUE_DD_END >= ? OR OVERDUE_DD_END is null OR OVERDUE_DD_END = '')", mapCustSum.get("OVERDUE_DD"));
//            sqlBuilder.sql(" AND (REQUEST_STATUS_DSC = upper(?) OR REQUEST_STATUS_DSC is null OR REQUEST_STATUS_DSC = '')", mapCustSum.get("REQUEST_STATUS_DSC"));
            sqlBuilder.sql(" AND ( INSTR(?,REQUEST_STATUS_DSC)>0  OR REQUEST_STATUS_DSC is null OR REQUEST_STATUS_DSC = '')", mapCustSum.get("REQUEST_STATUS_DSC"));
//            sqlBuilder.sql(" AND (FINANCIAL_PRODUCT_NME = upper(?) OR FINANCIAL_PRODUCT_NME is null OR FINANCIAL_PRODUCT_NME = '')", mapCustSum.get("FINANCIAL_PRODUCT_NME"));
            sqlBuilder.sql(" AND ( INSTR(?,FINANCIAL_PRODUCT_NME)>0  OR FINANCIAL_PRODUCT_NME is null OR FINANCIAL_PRODUCT_NME = '')", mapCustSum.get("FINANCIAL_PRODUCT_NME"));
            sqlBuilder.sql(" ORDER BY PRIORITY_ID ASC");
            Map resultMap = JdbcTemplateEx.getInstance().findFirst(sqlBuilder.end());
            logger.info("wusj-----getEtChargePercentage-----contractId=" + contractId + "etConfigType="+ etConfigType +",ET_CHARGE_PERCENTAGE=" + etChargePercentage);
            logger.info("wusj-----getEtChargePercentage-----sqlBuilderCustSum=" + sqlBuilderCustSum.end().getText());
            logger.info("wusj-----getEtChargePercentage-----sqlBuilder=" + sqlBuilder.end().getText());
            if(resultMap==null || resultMap.get("etChargePercentage")==null){
                throw new NullPointerException();
            }
            etChargePercentage = resultMap.get("etChargePercentage").toString();
        } catch (Exception e) {
            logger.info("getEtChargePercentage--exception="+ e.getMessage() +"contractId=" + contractId + ",etConfigType=" + etConfigType);
            if(e instanceof NullPointerException){
                return etChargePercentage;
            }
            throw new RuntimeException("查询\"提前还款补偿金比例规则\"，获取提前还款手续费比例，出现异常");
        }

        return etChargePercentage;

    }

}
