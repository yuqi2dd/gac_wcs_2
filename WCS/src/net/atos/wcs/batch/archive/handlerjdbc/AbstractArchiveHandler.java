package net.atos.wcs.batch.archive.handlerjdbc;

import workbench.core.ext.hibernate.JdbcTemplateEx;

import javax.sql.DataSource;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 双端搬运处理器基类。
 * 负责：
 * 1. 查询表结构元数据；
 * 2. 按条件读取源表数据；
 * 3. 基于主键向目标库插入/更新；
 * 4. 手工控制单库事务。
 */
public abstract class AbstractArchiveHandler extends net.atos.wcs.batch.archive.handler.AbstractArchiveHandler {

    // 表结构在一次任务中会被多次访问，按表名缓存可减少反复读取 metadata 的开销。
    private static final Map<String, TableMeta> TABLE_META_CACHE = new HashMap<String, TableMeta>();

    /**
     * 生产库连接。
     */
    protected JdbcTemplateEx getProductionJdbcTemplate() {
        return JdbcTemplateEx.getInstance();
    }

    /**
     * 归档库连接。
     */
    protected JdbcTemplateEx getArchiveJdbcTemplate() {
        return JdbcTemplateEx.getInstance4SecondDB();
    }

    /**
     * 以“列名 -> 值”的形式读取结果集，避免依赖 Hibernate 实体映射。
     */
    protected List<Map<String, Object>> queryRows(JdbcTemplateEx template, String sql, Object[] params) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();
        try {
            conn = template.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setFetchSize(DATA_BATCH_SIZE);
            bindParameters(ps, params);
            rs = ps.executeQuery();
            int columnCount = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<String, Object>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(rs.getMetaData().getColumnName(i), rs.getObject(i));
                }
                rows.add(row);
            }
            return rows;
        } catch (SQLException e) {
            throw new RuntimeException("查询数据失败: " + sql, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            closeQuietly(conn);
        }
    }

    protected Set<String> queryExistingKeys(JdbcTemplateEx template, TableMeta tableMeta,
                                            String tableName, String whereClause, Object[] params) {
        if (tableMeta.getPrimaryKeys().isEmpty()) {
            return new HashSet<String>();
        }

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ");
        appendColumns(sql, tableMeta.getPrimaryKeys());
        sql.append(" FROM ").append(tableName).append(" WHERE ").append(whereClause);

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        Set<String> keys = new HashSet<String>();
        try {
            conn = template.getDataSource().getConnection();
            ps = conn.prepareStatement(sql.toString());
            bindParameters(ps, params);
            rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> keyRow = new LinkedHashMap<String, Object>();
                for (int i = 0; i < tableMeta.getPrimaryKeys().size(); i++) {
                    String column = (String) tableMeta.getPrimaryKeys().get(i);
                    keyRow.put(column, rs.getObject(i + 1));
                }
                keys.add(buildRowKey(keyRow, tableMeta.getPrimaryKeys()));
            }
            return keys;
        } catch (SQLException e) {
            throw new RuntimeException("查询目标主键失败: " + tableName, e);
        } finally {
            closeQuietly(rs);
            closeQuietly(ps);
            closeQuietly(conn);
        }
    }

    protected TableMeta getTableMeta(JdbcTemplateEx template, String tableName) {
        String cacheKey = tableName.toUpperCase();
        synchronized (TABLE_META_CACHE) {
            if (TABLE_META_CACHE.containsKey(cacheKey)) {
                return (TableMeta) TABLE_META_CACHE.get(cacheKey);
            }
        }

        Connection conn = null;
        ResultSet columnsRs = null;
        ResultSet pkRs = null;
        try {
            conn = template.getDataSource().getConnection();
            DatabaseMetaData metaData = conn.getMetaData();

            List<ColumnMeta> columns = new ArrayList<ColumnMeta>();
            columnsRs = metaData.getColumns(null, null, tableName.toUpperCase(), null);
            while (columnsRs.next()) {
                columns.add(new ColumnMeta(columnsRs.getInt("ORDINAL_POSITION"), columnsRs.getString("COLUMN_NAME")));
            }
            Collections.sort(columns, new Comparator<ColumnMeta>() {
                public int compare(ColumnMeta o1, ColumnMeta o2) {
                    return o1.ordinalPosition - o2.ordinalPosition;
                }
            });

            Map<Integer, String> pkMap = new HashMap<Integer, String>();
            pkRs = metaData.getPrimaryKeys(null, null, tableName.toUpperCase());
            while (pkRs.next()) {
                pkMap.put(new Integer(pkRs.getInt("KEY_SEQ")), pkRs.getString("COLUMN_NAME"));
            }

            List<String> orderedColumns = new ArrayList<String>();
            for (int i = 0; i < columns.size(); i++) {
                orderedColumns.add(((ColumnMeta) columns.get(i)).columnName);
            }

            List<Integer> pkSeqs = new ArrayList<Integer>(pkMap.keySet());
            Collections.sort(pkSeqs);
            List<String> primaryKeys = new ArrayList<String>();
            for (int i = 0; i < pkSeqs.size(); i++) {
                primaryKeys.add((String) pkMap.get(pkSeqs.get(i)));
            }

            TableMeta tableMeta = new TableMeta(tableName.toUpperCase(), orderedColumns, primaryKeys);
            synchronized (TABLE_META_CACHE) {
                TABLE_META_CACHE.put(cacheKey, tableMeta);
            }
            return tableMeta;
        } catch (SQLException e) {
            throw new RuntimeException("读取表元数据失败: " + tableName, e);
        } finally {
            closeQuietly(columnsRs);
            closeQuietly(pkRs);
            closeQuietly(conn);
        }
    }

    protected void executeInTransaction(JdbcTemplateEx template, ConnectionWork work) {
        Connection conn = null;
        boolean originalAutoCommit = true;
        try {
            DataSource dataSource = template.getDataSource();
            conn = dataSource.getConnection();
            originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            work.execute(conn);
            conn.commit();
        } catch (Exception e) {
            rollbackQuietly(conn);
            throw new RuntimeException("执行 事务失败", e);
        } finally {
            resetAutoCommitQuietly(conn, originalAutoCommit);
            closeQuietly(conn);
        }
    }

    protected void upsertRows(Connection conn, TableMeta tableMeta, List<Map<String, Object>> rows,
                              Set<String> existingKeys, boolean updateExisting) throws SQLException {
        if (rows == null || rows.isEmpty()) {
            return;
        }
        PreparedStatement insertPs = null;
        PreparedStatement updatePs = null;
        try {
            insertPs = conn.prepareStatement(tableMeta.getInsertSql());
            if (updateExisting && tableMeta.hasUpdatableColumns()) {
                updatePs = conn.prepareStatement(tableMeta.getUpdateSql());
            }

            for (int i = 0; i < rows.size(); i++) {
                Map<String, Object> row = (Map<String, Object>) rows.get(i);
                String rowKey = buildRowKey(row, tableMeta.getPrimaryKeys());
                boolean exists = existingKeys.contains(rowKey);
                if (exists) {
                    // 归档阶段允许覆盖旧数据；恢复阶段通常只补缺，不主动覆盖生产库现有数据。
                    if (updateExisting && updatePs != null) {
                        bindUpdateStatement(updatePs, tableMeta, row);
                        updatePs.executeUpdate();
                    }
                } else {
                    bindInsertStatement(insertPs, tableMeta, row);
                    insertPs.executeUpdate();
                }
            }
        } finally {
            closeQuietly(updatePs);
            closeQuietly(insertPs);
        }
    }

    protected int executeUpdate(Connection conn, String sql, Object[] params) throws SQLException {
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            bindParameters(ps, params);
            return ps.executeUpdate();
        } finally {
            closeQuietly(ps);
        }
    }

    protected String buildEqualsWhereClause(String columnName) {
        return columnName + " = ?";
    }

    private void bindInsertStatement(PreparedStatement ps, TableMeta tableMeta, Map<String, Object> row)
            throws SQLException {
        List<String> columns = tableMeta.getColumns();
        for (int i = 0; i < columns.size(); i++) {
            ps.setObject(i + 1, row.get(columns.get(i)));
        }
    }

    private void bindUpdateStatement(PreparedStatement ps, TableMeta tableMeta, Map<String, Object> row)
            throws SQLException {
        int index = 1;
        List<String> updatableColumns = tableMeta.getUpdatableColumns();
        for (int i = 0; i < updatableColumns.size(); i++) {
            ps.setObject(index++, row.get(updatableColumns.get(i)));
        }
        List<String> primaryKeys = tableMeta.getPrimaryKeys();
        for (int i = 0; i < primaryKeys.size(); i++) {
            ps.setObject(index++, row.get(primaryKeys.get(i)));
        }
    }

    private void bindParameters(PreparedStatement ps, Object[] params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }

    private String buildRowKey(Map<String, Object> row, List<String> primaryKeys) {
        if (primaryKeys == null || primaryKeys.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < primaryKeys.size(); i++) {
            if (i > 0) {
                sb.append('|');
            }
            Object value = row.get(primaryKeys.get(i));
            sb.append(value == null ? "NULL" : String.valueOf(value));
        }
        return sb.toString();
    }

    private void appendColumns(StringBuilder sql, List<String> columns) {
        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append(columns.get(i));
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException ignore) {
        }
    }

    private void resetAutoCommitQuietly(Connection conn, boolean autoCommit) {
        if (conn == null) {
            return;
        }
        try {
            conn.setAutoCommit(autoCommit);
        } catch (SQLException ignore) {
        }
    }

    private void closeQuietly(ResultSet rs) {
        if (rs == null) {
            return;
        }
        try {
            rs.close();
        } catch (SQLException ignore) {
        }
    }

    private void closeQuietly(PreparedStatement ps) {
        if (ps == null) {
            return;
        }
        try {
            ps.close();
        } catch (SQLException ignore) {
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.close();
        } catch (SQLException ignore) {
        }
    }

    protected interface ConnectionWork {
        void execute(Connection conn) throws Exception;
    }

    protected static class TableMeta {
        private final String tableName;
        private final List<String> columns;
        private final List<String> primaryKeys;
        private final List<String> updatableColumns;
        private final String insertSql;
        private final String updateSql;

        TableMeta(String tableName, List<String> columns, List<String> primaryKeys) {
            this.tableName = tableName;
            this.columns = columns;
            this.primaryKeys = primaryKeys;
            this.updatableColumns = new ArrayList<String>();
            for (int i = 0; i < columns.size(); i++) {
                String column = (String) columns.get(i);
                if (!primaryKeys.contains(column)) {
                    this.updatableColumns.add(column);
                }
            }
            this.insertSql = buildInsertSql();
            this.updateSql = buildUpdateSql();
        }

        public String getTableName() {
            return tableName;
        }

        public List<String> getColumns() {
            return columns;
        }

        public List<String> getPrimaryKeys() {
            return primaryKeys;
        }

        public List<String> getUpdatableColumns() {
            return updatableColumns;
        }

        public boolean hasUpdatableColumns() {
            return !updatableColumns.isEmpty() && !primaryKeys.isEmpty();
        }

        public String getInsertSql() {
            return insertSql;
        }

        public String getUpdateSql() {
            return updateSql;
        }

        private String buildInsertSql() {
            StringBuilder columnsSql = new StringBuilder();
            StringBuilder valuesSql = new StringBuilder();
            for (int i = 0; i < columns.size(); i++) {
                if (i > 0) {
                    columnsSql.append(", ");
                    valuesSql.append(", ");
                }
                columnsSql.append(columns.get(i));
                valuesSql.append("?");
            }
            return "INSERT INTO " + tableName + " (" + columnsSql + ") VALUES (" + valuesSql + ")";
        }

        private String buildUpdateSql() {
            if (updatableColumns.isEmpty() || primaryKeys.isEmpty()) {
                return null;
            }
            StringBuilder setSql = new StringBuilder();
            for (int i = 0; i < updatableColumns.size(); i++) {
                if (i > 0) {
                    setSql.append(", ");
                }
                setSql.append(updatableColumns.get(i)).append(" = ?");
            }
            StringBuilder whereSql = new StringBuilder();
            for (int i = 0; i < primaryKeys.size(); i++) {
                if (i > 0) {
                    whereSql.append(" AND ");
                }
                whereSql.append(primaryKeys.get(i)).append(" = ?");
            }
            return "UPDATE " + tableName + " SET " + setSql + " WHERE " + whereSql;
        }
    }

    private static class ColumnMeta {
        private final int ordinalPosition;
        private final String columnName;

        private ColumnMeta(int ordinalPosition, String columnName) {
            this.ordinalPosition = ordinalPosition;
            this.columnName = columnName;
        }
    }

    @Override
    protected List<?> findArchiveDataByCase(String caseId, String contractNo, String contractId) {
        throw new UnsupportedOperationException("处理器不使用 Hibernate 查询");
    }

    @Override
    protected List<?> findRestoreDataByCase(String caseId, String contractNo, String contractId) {
        throw new UnsupportedOperationException("处理器不使用 Hibernate 查询");
    }

    @Override
    protected Object createArchiveCopy(Object original) {
        throw new UnsupportedOperationException("处理器不使用实体拷贝");
    }

    @Override
    protected Object createRestoreCopy(Object archived) {
        throw new UnsupportedOperationException("处理器不使用实体拷贝");
    }

    @Override
    protected void saveToArchiveDatabase(Object entity) {
        throw new UnsupportedOperationException("处理器不使用 Hibernate 保存");
    }

    @Override
    protected void saveToProductionDatabase(Object entity) {
        throw new UnsupportedOperationException("处理器不使用 Hibernate 保存");
    }

    @Override
    protected Serializable getEntityId(Object entity) {
        return null;
    }
}
