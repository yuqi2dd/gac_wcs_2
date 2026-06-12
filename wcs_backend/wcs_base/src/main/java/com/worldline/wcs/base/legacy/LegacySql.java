package com.worldline.wcs.base.legacy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * SQL 片段拼装器，按追加顺序保存 SQL 文本和参数，供迁移后的 JDBC 查询复用。
 */
public class LegacySql {

    private final StringBuilder text = new StringBuilder();
    private final List<Object> params = new ArrayList<>();

    public LegacySql() {
    }

    public LegacySql(String sql, Object... params) {
        sql(sql, params);
    }

    public static LegacySql begin() {
        return new LegacySql();
    }

    public LegacySql sql(String fragment, Object... values) {
        if (!text.isEmpty()) {
            text.append(' ');
        }
        text.append(fragment);
        if (values != null) {
            Collections.addAll(params, values);
        }
        return this;
    }

    public LegacySql end() {
        return this;
    }

    public String getText() {
        return text.toString();
    }

    public Object[] getParamsArray() {
        return params.toArray();
    }

    public List<Object> getParams() {
        return List.copyOf(params);
    }

    @Override
    public String toString() {
        return getText();
    }
}
