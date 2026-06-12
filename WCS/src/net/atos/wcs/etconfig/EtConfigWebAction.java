package net.atos.wcs.etconfig;

import net.atos.wcs.entity.agent.AgentRate;
import net.atos.wcs.entity.etconfig.EtConfig;
import org.apache.commons.lang.RandomStringUtils;
import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 提前还款补偿金比例规则配置
 */
public class EtConfigWebAction extends DaoWebAction {

    /**
     * 查询
     */
    public Object actQuery(){
        SqlBuilder sqlBuilder =  SQL.begin().sql("SELECT " +
                "ID as id ," +
                "CREATE_TIME as createTime," +
                "CREATE_USER as createUser," +
                "UPDATE_TIME as updateTime," +
                "UPDATE_USER as updateUser," +
                "ET_CONFIG_TYPE as etConfigType," +
                "PRIORITY_ID as priorityId," +
                "RENTAL_ID_START as rentalIdStart," +
                "RENTAL_ID_END as rentalIdEnd," +
                "CUSTOMER_RTE_START as customerRteStart," +
                "CUSTOMER_RTE_END as customerRteEnd," +
                "OVERDUE_DD_START as overdueDdStart," +
                "OVERDUE_DD_END as overdueDdEnd," +
                "REQUEST_STATUS_DSC as requestStatusDsc," +
                "FINANCIAL_PRODUCT_NME as financialProductNme," +
                "ET_CHARGE_PERCENTAGE as etChargePercentage," +
                "REMARK as remark," +
                "IS_VALID as isValid " +
                "FROM " +
                "GAC_WCS.CT_ET_CONFIG where IS_VALID='Y' " +
                "ORDER BY ET_CONFIG_TYPE ASC, PRIORITY_ID ASC");

        List<EtConfig> lists= JdbcTemplateEx.getInstance().find(sqlBuilder.end());
        this.setTransientVar("lists",lists);
        return success();
    }
    //预新增外
    public Object actPreAdd(){
        return success();
    }

    //新增
    public Object actAdd(){
        EtConfig etConfig=new EtConfig();
        Date currentDate = new Date();
        String id = new SimpleDateFormat("yyyyMMddHHmmssSSS") .format(new Date())+ RandomStringUtils.randomAlphanumeric(12);
        etConfig.setId(id);
        etConfig.setCreateTime(currentDate);
        etConfig.setCreateUser(this.getUserId());
        etConfig.setEtConfigType(request("etConfigType").stringValue());
        etConfig.setPriorityId(request("priorityId").intValue());
        String rentalIdStart = (request("rentalIdStart").stringValue() =="") ? null :request("rentalIdStart").stringValue();
        String rentalIdEnd = (request("rentalIdEnd").stringValue() =="") ? null :request("rentalIdEnd").stringValue();
        String customerRteStart = (request("customerRteStart").stringValue() =="") ? null :request("customerRteStart").stringValue();
        String customerRteEnd = (request("customerRteEnd").stringValue() =="") ? null :request("customerRteEnd").stringValue();
        String overdueDdStart = (request("overdueDdStart").stringValue() =="") ? null :request("overdueDdStart").stringValue();
        String overdueDdEnd = (request("overdueDdEnd").stringValue() =="") ? null :request("overdueDdEnd").stringValue();
        String requestStatusDsc = request("requestStatusDsc").stringValue();
        String financialProductNme = request("financialProductNme").stringValue();
        String etChargePercentage = request("etChargePercentage").stringValue();
        String remark = request("remark").stringValue();
        etConfig.setRentalIdStart(rentalIdStart==null?null:new Integer(rentalIdStart));
        etConfig.setRentalIdEnd(rentalIdEnd==null?null:new Integer(rentalIdEnd));
        etConfig.setCustomerRteStart(customerRteStart==null?null:new BigDecimal(customerRteStart));
        etConfig.setCustomerRteEnd(customerRteEnd==null?null:new BigDecimal(customerRteEnd));
        etConfig.setOverdueDdStart(overdueDdStart==null?null:new Integer(overdueDdStart));
        etConfig.setOverdueDdEnd(overdueDdEnd==null?null:new Integer(overdueDdEnd));
        etConfig.setRequestStatusDsc(requestStatusDsc);
        etConfig.setFinancialProductNme(financialProductNme);
        etConfig.setEtChargePercentage(etChargePercentage==null?null:new BigDecimal(etChargePercentage));
        etConfig.setRemark(remark);
        etConfig.setIsValid("Y");//默认有效
        HibernateTemplateEx.getInstance().save(etConfig);
        HibernateTemplateEx.getInstance().flush();
        HibernateTemplateEx.getInstance().clear();
        return actQuery();
    }

    /**
     * 删除
     * @return
     */
    public Object actRemove(){
        String userId=request("userId").stringValue();
        String id=request("id").stringValue();
        SqlBuilder sqlBuilder =  SQL.begin().sql("UPDATE CT_ET_CONFIG SET IS_VALID ='N' ,UPDATE_TIME  = CURRENT_TIMESTAMP ");
        sqlBuilder.sql(",UPDATE_USER =?",userId);
        sqlBuilder.sql("WHERE ID =?",id);
        JdbcTemplateEx.getInstance().update(sqlBuilder.end());
        return actQuery();
    }



    //编辑界面
    public Object actEdit(){
        String id=request("id").stringValue();

        EtConfig etConfig = (EtConfig) HibernateTemplateEx.getInstance().get(EtConfig.class,id);
        this.setTransientVar("etConfig",etConfig);
        return success();
    }

    //修改
    public Object actUpdate(){
        String id = request("id").stringValue();
        Date currentDate = new Date();
        EtConfig etConfig = (EtConfig)HibernateTemplateEx.getInstance().get(EtConfig.class, id);
        etConfig.setUpdateTime(currentDate);
        etConfig.setUpdateUser(this.getUserId());
        etConfig.setEtConfigType(request("etConfigType").stringValue());
        etConfig.setPriorityId(request("priorityId").intValue());
        String rentalIdStart = (request("rentalIdStart").stringValue() =="") ? null :request("rentalIdStart").stringValue();
        String rentalIdEnd = (request("rentalIdEnd").stringValue() =="") ? null :request("rentalIdEnd").stringValue();
        String customerRteStart = (request("customerRteStart").stringValue() =="") ? null :request("customerRteStart").stringValue();
        String customerRteEnd = (request("customerRteEnd").stringValue() =="") ? null :request("customerRteEnd").stringValue();
        String overdueDdStart = (request("overdueDdStart").stringValue() =="") ? null :request("overdueDdStart").stringValue();
        String overdueDdEnd = (request("overdueDdEnd").stringValue() =="") ? null :request("overdueDdEnd").stringValue();
        String requestStatusDsc = request("requestStatusDsc").stringValue();
        String financialProductNme = request("financialProductNme").stringValue();
        String etChargePercentage = request("etChargePercentage").stringValue();
        String remark = request("remark").stringValue();
        etConfig.setRentalIdStart(rentalIdStart==null?null:new Integer(rentalIdStart));
        etConfig.setRentalIdEnd(rentalIdEnd==null?null:new Integer(rentalIdEnd));
        etConfig.setCustomerRteStart(customerRteStart==null?null:new BigDecimal(customerRteStart));
        etConfig.setCustomerRteEnd(customerRteEnd==null?null:new BigDecimal(customerRteEnd));
        etConfig.setOverdueDdStart(overdueDdStart==null?null:new Integer(overdueDdStart));
        etConfig.setOverdueDdEnd(overdueDdEnd==null?null:new Integer(overdueDdEnd));
        etConfig.setRequestStatusDsc(requestStatusDsc);
        etConfig.setFinancialProductNme(financialProductNme);
        etConfig.setEtChargePercentage(etChargePercentage==null?null:new BigDecimal(etChargePercentage));
        etConfig.setRemark(remark);
        etConfig.setIsValid("Y");//默认有效
        HibernateTemplateEx.getInstance().update(etConfig);
        HibernateTemplateEx.getInstance().flush();
        HibernateTemplateEx.getInstance().clear();
        return actQuery();
    }
}
