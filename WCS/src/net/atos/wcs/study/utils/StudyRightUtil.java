package net.atos.wcs.study.utils;

import workbench.core.db.SQL;
import workbench.core.db.SqlBuilder;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.entities.generated.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 功能：学习模块权限工具类
 * @author linjl
 * @date 2025/8/12
 */
public class StudyRightUtil {


    private static User map2User(Map map) {
        User user = new User();
        user.setUserId((String)map.get("user_id"));
        return user;
    }

    private static List<User> maps2Users(List<Map> maps) {
        if(maps == null) {
            return null;
        }
        List<User> users = new ArrayList<User>();
        for(Map map : maps) {
            users.add(map2User(map));
        }
        return users;
    }

    public static List<User> getOutUsers() {
       SqlBuilder sql = SQL.begin().sql("select * from SM_USER where");
       sql.sql(" user_id in ( select P.user_Id from  SM_USER_POSITION  P inner join BD_AGENT_INFOMATION I ON P.POSITION_ID = I.POSITION_ID)");
       return maps2Users (JdbcTemplateEx.getInstance().find(sql.end()));
    }

    public static List<User> getInUsers() {
        SqlBuilder sql = SQL.begin().sql("select * from SM_USER where");
        sql.sql(" user_id not in ( select P.user_Id from  SM_USER_POSITION  P inner join BD_AGENT_INFOMATION I ON P.POSITION_ID = I.POSITION_ID)");
        return maps2Users (JdbcTemplateEx.getInstance().find(sql.end()));
    }


    public static boolean isOutUser(String userId) {
        SqlBuilder sql = SQL.begin().sql("select * from SM_USER where");
        sql.sql(" user_id = ? ", userId);
        sql.sql(" and user_id in ( select P.user_Id from  SM_USER_POSITION  P inner join BD_AGENT_INFOMATION I ON P.POSITION_ID = I.POSITION_ID)");
        return JdbcTemplateEx.getInstance().exists(sql.end());
    }

    public static boolean isInUser(String userId) {
        SqlBuilder sql = SQL.begin().sql("select * from SM_USER where");
        sql.sql(" user_id = ? ", userId);
        sql.sql(" and user_id not in ( select P.user_Id from  SM_USER_POSITION  P inner join BD_AGENT_INFOMATION I ON P.POSITION_ID = I.POSITION_ID)");
        return JdbcTemplateEx.getInstance().exists(sql.end());
    }

    public static Map<String,Object> getUserOrgName (String userId) {
        SqlBuilder sql = SQL.begin().sql(
        " SELECT " +
                "    u.user_id," +
                "    u.user_name_cn," +
                "    CASE " +
                "        WHEN r.user_id IS NOT NULL THEN r.org_name" +
                "        ELSE '资产管理组'" +
                "    END AS org_name" +
                "    ," +
                "     CASE " +
                "        WHEN r.user_id IS NOT NULL THEN 1" +
                "        ELSE 2" +
                "     END AS user_type" +
                " FROM " +
                "    sm_user u" +
                " LEFT JOIN (" +
                "    select P.user_Id as user_id, I.AGENT_NAME as org_name from  SM_USER_POSITION  P inner join BD_AGENT_INFOMATION I ON P.POSITION_ID = I.POSITION_ID " +
                " ) r ON u.user_id = r.user_id  ) ");
        sql.sql(" where u.user_id = ?" , userId);
        return null;
    }


}
