package net.atos.wcs.outAutoAssign.web;

import net.atos.wcs.entity.outAutoAssign.OutAutoAssignConf;
import net.atos.wcs.entity.outAutoAssign.OutAutoAssignOca;
import net.atos.wcs.entity.outAutoAssign.OutAutoAssignOcaId;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 自动派案规则配置WebAction
 */
public class OutAutoAssignConfWebAction extends DaoWebAction {

    private static final String MODEL_ID = "2000007218";
    private static final String MODEL_NAME = "外包自动派案规则";

    /**
     * 查询自动派案规则列表
     */
    public Object actQuery() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        SQL sql = new SQL("SELECT ID, OVERDUE_DD_START, OVERDUE_DD_END, " +
                "PLAC_TYPE, WEIGHT_CONDITION, WEIGHT_SCOPE, RETURN_DATE, ASSIGN_FREQUENCY, STATUS, " +
                "CREATE_BY, CREATE_TIME, UPDATE_BY, UPDATE_TIME " +
                "FROM PM_OUT_AUTOASSIGN_CONF ORDER BY OVERDUE_DD_START ASC ");
        List<?> confList = JdbcTemplateEx.getInstance().find(sql);
        this.setTransientVar("confList", confList);
        return finish();
    }

    /**
     * 新增预处理
     */
    public Object actPreAdd() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        return success();
    }

    /**
     * AJAX检查逾期阶段重叠
     */
    public Object actCheckOverdueOverlap() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        Integer overdueDdStart = request("overdueDdStart").intValue();
        Integer overdueDdEnd = request("overdueDdEnd").intValue();
        String id = request("id").stringValue(); // 编辑时传入ID，用于排除当前记录

        SQL checkSql;
        if (id != null && !id.trim().equals("")) {
            // 编辑时排除当前记录
            checkSql = SQL.begin().sql("SELECT COUNT(*) AS CNT FROM PM_OUT_AUTOASSIGN_CONF " +
                            "WHERE STATUS = '1' AND ID != ? AND " +
                            "((OVERDUE_DD_START <= ? AND OVERDUE_DD_END >= ?) OR " +
                            "(OVERDUE_DD_START <= ? AND OVERDUE_DD_END >= ?) OR " +
                            "(OVERDUE_DD_START >= ? AND OVERDUE_DD_END <= ?))",
                    id, overdueDdStart, overdueDdStart, overdueDdEnd, overdueDdEnd, overdueDdStart, overdueDdEnd).end();
        } else {
            // 新增时检查所有记录
            checkSql = SQL.begin().sql("SELECT COUNT(*) AS CNT FROM PM_OUT_AUTOASSIGN_CONF " +
                            "WHERE STATUS = '1' AND " +
                            "((OVERDUE_DD_START <= ? AND OVERDUE_DD_END >= ?) OR " +
                            "(OVERDUE_DD_START <= ? AND OVERDUE_DD_END >= ?) OR " +
                            "(OVERDUE_DD_START >= ? AND OVERDUE_DD_END <= ?))",
                    overdueDdStart, overdueDdStart, overdueDdEnd, overdueDdEnd, overdueDdStart, overdueDdEnd).end();
        }

        List<?> checkResult = JdbcTemplateEx.getInstance().find(checkSql);
        if (checkResult != null && checkResult.size() > 0) {
            Object countObj = ((java.util.Map) checkResult.get(0)).get("CNT");
            if (countObj != null && Integer.parseInt(countObj.toString()) > 0) {
                this.setTransientVar("ajaxString", "逾期阶段与现存规则有重叠，请重新设置");
                return success();
            }
        }

        this.setTransientVar("ajaxString", "Y");
        return success();
    }

    /**
     * 保存表单输入数据到transientVar，用于错误时回显
     */
    private void saveFormDataForAdd() {
        this.setTransientVar("overdueDdStart", request("overdueDdStart").stringValue());
        this.setTransientVar("overdueDdEnd", request("overdueDdEnd").stringValue());
        this.setTransientVar("placType", request("placType").stringValue());
        this.setTransientVar("weightCondition", request("weightCondition").stringValue());
        this.setTransientVar("weightScope", request("weightScope").stringValue());
        this.setTransientVar("returnDate", request("returnDate").stringValue());
        this.setTransientVar("assignFrequency", request("assignFrequency").stringValue());
    }

    /**
     * 保存表单输入数据到transientVar，用于编辑错误时回显
     */
    private void saveFormDataForEdit() {
        this.setTransientVar("id", request("id").stringValue());
        this.setTransientVar("overdueDdStart", request("overdueDdStart").stringValue());
        this.setTransientVar("overdueDdEnd", request("overdueDdEnd").stringValue());
        this.setTransientVar("placType", request("placType").stringValue());
        this.setTransientVar("weightCondition", request("weightCondition").stringValue());
        this.setTransientVar("weightScope", request("weightScope").stringValue());
        this.setTransientVar("returnDate", request("returnDate").stringValue());
        this.setTransientVar("assignFrequency", request("assignFrequency").stringValue());
    }

    /**
     * 新增自动派案规则
     */
    public Object actAdd() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        Integer overdueDdStart = request("overdueDdStart").intValue();
        Integer overdueDdEnd = request("overdueDdEnd").intValue();
        String placType = request("placType").stringValue();
        String weightCondition = request("weightCondition").stringValue();
        String weightScope = request("weightScope").stringValue();
        String returnDateStr = request("returnDate").stringValue();
        Integer assignFrequency = null;
        if (request("assignFrequency").stringValue() != null && !request("assignFrequency").stringValue().trim().equals("")) {
            assignFrequency = request("assignFrequency").intValue();
        }

        // 基本验证
        if (weightCondition == null || weightCondition.trim().equals("")) {
            this.setTransientVar("errorMsg", "权重条件不能为空");
            saveFormDataForAdd();
            return success();
        }
        if (placType == null || placType.trim().equals("")) {
            this.setTransientVar("errorMsg", "外包方式不能为空");
            saveFormDataForAdd();
            return success();
        }
        if (weightScope == null || weightScope.trim().equals("")) {
            this.setTransientVar("errorMsg", "权重口径不能为空");
            saveFormDataForAdd();
            return success();
        }
        if (overdueDdStart > overdueDdEnd) {
            this.setTransientVar("errorMsg", "逾期天数始不能大于逾期天数止");
            saveFormDataForAdd();
            return success();
        }

        OutAutoAssignConf conf = new OutAutoAssignConf();
        conf.setOverdueDdStart(overdueDdStart);
        conf.setOverdueDdEnd(overdueDdEnd);
        conf.setPlacType(placType);
        conf.setWeightCondition(weightCondition);
        conf.setWeightScope(weightScope);

        // 处理退案日期
        if (returnDateStr != null && !returnDateStr.trim().equals("")) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                conf.setReturnDate(sdf.parse(returnDateStr));
            } catch (Exception e) {
                this.setTransientVar("errorMsg", "退案日期格式不正确");
                saveFormDataForAdd();
                return success();
            }
        }

        if (assignFrequency != null) {
            conf.setAssignFrequency(assignFrequency);
        }
        conf.setStatus("1");
        conf.setCreateBy(this.getUserId());
        conf.setCreateTime(new Date());
        conf.setUpdateBy(this.getUserId());
        conf.setUpdateTime(new Date());

        HibernateTemplateEx.getInstance().save(conf);
        HibernateTemplateEx.getInstance().flush();
        HibernateTemplateEx.getInstance().clear();

        return actQuery();
    }

    /**
     * 编辑预处理
     */
    public Object actPreEdit() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String id = request("id").stringValue();
        OutAutoAssignConf conf = (OutAutoAssignConf) HibernateTemplateEx.getInstance().get(OutAutoAssignConf.class, id);
        this.setTransientVar("conf", conf);
        return success();
    }

    /**
     * 编辑自动派案规则
     */
    public Object actEdit() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String id = request("id").stringValue();
        Integer overdueDdStart = request("overdueDdStart").intValue();
        Integer overdueDdEnd = request("overdueDdEnd").intValue();
        String placType = request("placType").stringValue();
        String weightCondition = request("weightCondition").stringValue();
        String weightScope = request("weightScope").stringValue();
        String returnDateStr = request("returnDate").stringValue();
        Integer assignFrequency = null;
        if (request("assignFrequency").stringValue() != null && !request("assignFrequency").stringValue().trim().equals("")) {
            assignFrequency = request("assignFrequency").intValue();
        }

        // 基本验证
        if (weightCondition == null || weightCondition.trim().equals("")) {
            this.setTransientVar("errorMsg", "权重条件不能为空");
            saveFormDataForEdit();
            OutAutoAssignConf conf = (OutAutoAssignConf) HibernateTemplateEx.getInstance().get(OutAutoAssignConf.class, id);
            this.setTransientVar("conf", conf);
            return success();
        }
        if (placType == null || placType.trim().equals("")) {
            this.setTransientVar("errorMsg", "外包方式不能为空");
            saveFormDataForEdit();
            OutAutoAssignConf conf = (OutAutoAssignConf) HibernateTemplateEx.getInstance().get(OutAutoAssignConf.class, id);
            this.setTransientVar("conf", conf);
            return success();
        }
        if (weightScope == null || weightScope.trim().equals("")) {
            this.setTransientVar("errorMsg", "权重口径不能为空");
            saveFormDataForEdit();
            OutAutoAssignConf conf = (OutAutoAssignConf) HibernateTemplateEx.getInstance().get(OutAutoAssignConf.class, id);
            this.setTransientVar("conf", conf);
            return success();
        }
        if (overdueDdStart > overdueDdEnd) {
            this.setTransientVar("errorMsg", "逾期天数始不能大于逾期天数止");
            saveFormDataForEdit();
            OutAutoAssignConf conf = (OutAutoAssignConf) HibernateTemplateEx.getInstance().get(OutAutoAssignConf.class, id);
            this.setTransientVar("conf", conf);
            return success();
        }

        OutAutoAssignConf conf = (OutAutoAssignConf) HibernateTemplateEx.getInstance().get(OutAutoAssignConf.class, id);
        conf.setOverdueDdStart(overdueDdStart);
        conf.setOverdueDdEnd(overdueDdEnd);
        conf.setPlacType(placType);
        conf.setWeightCondition(weightCondition);
        conf.setWeightScope(weightScope);

        // 处理退案日期
        if (returnDateStr != null && !returnDateStr.trim().equals("")) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                conf.setReturnDate(sdf.parse(returnDateStr));
            } catch (Exception e) {
                this.setTransientVar("errorMsg", "退案日期格式不正确");
                saveFormDataForEdit();
                OutAutoAssignConf originalConf = (OutAutoAssignConf) HibernateTemplateEx.getInstance().get(OutAutoAssignConf.class, id);
                this.setTransientVar("conf", originalConf);
                return success();
            }
        } else {
            conf.setReturnDate(null);
        }

        if (assignFrequency != null) {
            conf.setAssignFrequency(assignFrequency);
        }
        conf.setUpdateBy(this.getUserId());
        conf.setUpdateTime(new Date());

        HibernateTemplateEx.getInstance().update(conf);
        HibernateTemplateEx.getInstance().flush();

        return actQuery();
    }

    /**
     * 删除自动派案规则
     */
    public Object actRemove() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String id = request("id").stringValue();

        // 先删除关联的OCA明细
        SQL deleteSql = SQL.begin().sql("DELETE FROM PM_OUT_AUTOASSIGN_OCA WHERE RULE_ID = ?", id).end();
        JdbcTemplateEx.getInstance().update(deleteSql);

        // 删除规则配置
        OutAutoAssignConf conf = (OutAutoAssignConf) HibernateTemplateEx.getInstance().get(OutAutoAssignConf.class, id);
        if (conf != null) {
            HibernateTemplateEx.getInstance().delete(conf);
            HibernateTemplateEx.getInstance().flush();
        }

        return actQuery();
    }

    /**
     * 查询OCA明细列表
     */
    public Object actQueryOca() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String ruleId = request("ruleId").stringValue();

        // 查询规则信息
        OutAutoAssignConf conf = (OutAutoAssignConf) HibernateTemplateEx.getInstance().get(OutAutoAssignConf.class, ruleId);
        this.setTransientVar("conf", conf);

        // 查询OCA明细
        SQL sql = SQL.begin().sql("SELECT o.RULE_ID, o.AGENT_ID, o.POSITION_ID, a.AGENT_NAME, o.WEIGHT " +
                "FROM PM_OUT_AUTOASSIGN_OCA o, BD_AGENT_INFOMATION a " +
                "WHERE o.AGENT_ID = a.AGENT_ID AND o.POSITION_ID = a.POSITION_ID AND o.RULE_ID = ? " +
                "ORDER BY o.AGENT_ID, o.POSITION_ID", ruleId).end();
        List<?> ocaList = JdbcTemplateEx.getInstance().find(sql);
        this.setTransientVar("ocaList", ocaList);
        this.setTransientVar("ruleId", ruleId);

        return success();
    }

    /**
     * OCA新增预处理
     */
    public Object actPreAddOca() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String ruleId = request("ruleId").stringValue();

        // 查询可用的外包公司和岗位（未在当前规则中配置）
        SQL sql = SQL.begin().sql("SELECT AGENT_ID, AGENT_NAME, POSITION_ID " +
                "FROM BD_AGENT_INFOMATION " +
                "WHERE PARTNER_SHIP='合作中正常派案' AND (AGENT_ID, POSITION_ID) NOT IN " +
                "(SELECT AGENT_ID, POSITION_ID FROM PM_OUT_AUTOASSIGN_OCA WHERE RULE_ID = ?) " +
                "ORDER BY AGENT_ID, POSITION_ID", ruleId).end();
        List<?> agentList = JdbcTemplateEx.getInstance().find(sql);

        this.setTransientVar("agentList", agentList);
        this.setTransientVar("ruleId", ruleId);

        return success();
    }

    /**
     * 新增OCA明细
     */
    public Object actAddOca() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String ruleId = request("ruleId").stringValue();
        String agentId = request("agentId").stringValue();
        String positionId = request("positionId").stringValue();
        Integer weight = request("weight").intValue();

        if (weight == null || weight <= 0) {
            this.setTransientVar("errorMsg", "权重必须为正整数");
            // 保存表单数据
            this.setTransientVar("selectedAgentId", agentId);
            this.setTransientVar("selectedPositionId", positionId);
            this.setTransientVar("inputWeight", request("weight").stringValue());
            return actPreAddOca(); // 返回到新增OCA页面
        }

        OutAutoAssignOcaId ocaId = new OutAutoAssignOcaId();
        ocaId.setRuleId(ruleId);
        ocaId.setAgentId(agentId);
        ocaId.setPositionId(positionId);

        OutAutoAssignOca oca = new OutAutoAssignOca();
        oca.setId(ocaId);
        oca.setWeight(weight);
        oca.setCreateBy(this.getUserId());
        oca.setCreateTime(new Date());
        oca.setUpdateBy(this.getUserId());
        oca.setUpdateTime(new Date());

        HibernateTemplateEx.getInstance().save(oca);
        HibernateTemplateEx.getInstance().flush();

        return actQueryOca();
    }

    /**
     * 删除OCA明细
     */
    public Object actRemoveOca() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String ruleId = request("ruleId").stringValue();
        String agentId = request("agentId").stringValue();
        String positionId = request("positionId").stringValue();

        OutAutoAssignOcaId ocaId = new OutAutoAssignOcaId();
        ocaId.setRuleId(ruleId);
        ocaId.setAgentId(agentId);
        ocaId.setPositionId(positionId);

        OutAutoAssignOca oca = (OutAutoAssignOca) HibernateTemplateEx.getInstance().get(OutAutoAssignOca.class, ocaId);
        if (oca != null) {
            HibernateTemplateEx.getInstance().delete(oca);
            HibernateTemplateEx.getInstance().flush();
        }

        return actQueryOca();
    }

    /**
     * OCA编辑预处理
     */
    public Object actPreEditOca() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String ruleId = request("ruleId").stringValue();
        String agentId = request("agentId").stringValue();
        String positionId = request("positionId").stringValue();

        OutAutoAssignOcaId ocaId = new OutAutoAssignOcaId();
        ocaId.setRuleId(ruleId);
        ocaId.setAgentId(agentId);
        ocaId.setPositionId(positionId);

        OutAutoAssignOca oca = (OutAutoAssignOca) HibernateTemplateEx.getInstance().get(OutAutoAssignOca.class, ocaId);
        this.setTransientVar("oca", oca);
        this.setTransientVar("ruleId", ruleId);

        return success();
    }

    /**
     * 编辑OCA明细
     */
    public Object actEditOca() {
        this.validateAuth(MODEL_ID, MODEL_NAME);
        String ruleId = request("ruleId").stringValue();
        String agentId = request("agentId").stringValue();
        String positionId = request("positionId").stringValue();
        Integer weight = request("weight").intValue();

        if (weight == null || weight <= 0) {
            this.setTransientVar("errorMsg", "权重必须为正整数");
            // 保存表单数据并重新获取原始数据
            this.setTransientVar("inputWeight", request("weight").stringValue());
            OutAutoAssignOcaId ocaId = new OutAutoAssignOcaId();
            ocaId.setRuleId(ruleId);
            ocaId.setAgentId(agentId);
            ocaId.setPositionId(positionId);
            OutAutoAssignOca oca = (OutAutoAssignOca) HibernateTemplateEx.getInstance().get(OutAutoAssignOca.class, ocaId);
            this.setTransientVar("oca", oca);
            this.setTransientVar("ruleId", ruleId);
            return success(); // 直接返回到ocaedit.jsp
        }

        OutAutoAssignOcaId ocaId = new OutAutoAssignOcaId();
        ocaId.setRuleId(ruleId);
        ocaId.setAgentId(agentId);
        ocaId.setPositionId(positionId);

        OutAutoAssignOca oca = (OutAutoAssignOca) HibernateTemplateEx.getInstance().get(OutAutoAssignOca.class, ocaId);
        oca.setWeight(weight);
        oca.setUpdateBy(this.getUserId());
        oca.setUpdateTime(new Date());

        HibernateTemplateEx.getInstance().update(oca);
        HibernateTemplateEx.getInstance().flush();

        return actQueryOca();
    }
}