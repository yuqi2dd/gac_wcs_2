package net.atos.wcs.dealer.web;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.web.DaoWebAction;
import workbench.exceptions.global.exceptions.Exceptions;

import java.io.IOException;
import java.util.List;

public class DealerWebAction extends DaoWebAction {


    public Object actPreUpdate() {
        this.validateAuth();
        return super.actPreUpdate();
    }


    public Object actViewDetail() {
        this.validateAuth();
        return super.actViewDetail();
    }

    private void validateAuth(){
        SQL validSql = SQL.begin().sql("SELECT model_id FROM SM_ROLE_MODEL srm ,SM_ROLE_POSITION srp WHERE srm.ROLE_ID = srp.ROLE_ID AND srp.POSITION_ID = ? and srm.model_id = '2000000109' ", this.getPositionId()).end();
        List validList = JdbcTemplateEx.getInstance().find(validSql);
        if(validList != null && validList.size()>0){

        }else{
            try {
                this.getResponse().getWriter().print("<b><font color='#FF0000'>警告：禁止越权访问[经销商信息维护]</font></b>");
                throw Exceptions.code("越权访问-[经销商信息维护]！");
            } catch (IOException e) {
                e.printStackTrace();
                success();
            }
        }

    }
}
