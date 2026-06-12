package com.worldline.wcs.base.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "wcs.datasource")
public class WcsDataSourceProperties {

    private Database primary = new Database();
    private Database archive = new Database();
    private Database wcsMd = new Database();
    private Database wcsMdArchive = new Database();

    public Database getPrimary() {
        return primary;
    }

    public void setPrimary(Database primary) {
        this.primary = primary;
    }

    public Database getArchive() {
        return archive;
    }

    public void setArchive(Database archive) {
        this.archive = archive;
    }

    public Database getWcsMd() {
        return wcsMd;
    }

    public void setWcsMd(Database wcsMd) {
        this.wcsMd = wcsMd;
    }

    public Database getWcsMdArchive() {
        return wcsMdArchive;
    }

    public void setWcsMdArchive(Database wcsMdArchive) {
        this.wcsMdArchive = wcsMdArchive;
    }

    public static class Database {
        private String jdbcUrl;
        private String username;
        private String password;
        private String driverClassName = "oracle.jdbc.OracleDriver";
        private int maximumPoolSize = 20;
        private int minimumIdle = 2;
        private long initializationFailTimeout = -1;
        private String poolName;

        public String getJdbcUrl() {
            return jdbcUrl;
        }

        public void setJdbcUrl(String jdbcUrl) {
            this.jdbcUrl = jdbcUrl;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getDriverClassName() {
            return driverClassName;
        }

        public void setDriverClassName(String driverClassName) {
            this.driverClassName = driverClassName;
        }

        public int getMaximumPoolSize() {
            return maximumPoolSize;
        }

        public void setMaximumPoolSize(int maximumPoolSize) {
            this.maximumPoolSize = maximumPoolSize;
        }

        public int getMinimumIdle() {
            return minimumIdle;
        }

        public void setMinimumIdle(int minimumIdle) {
            this.minimumIdle = minimumIdle;
        }

        public long getInitializationFailTimeout() {
            return initializationFailTimeout;
        }

        public void setInitializationFailTimeout(long initializationFailTimeout) {
            this.initializationFailTimeout = initializationFailTimeout;
        }

        public String getPoolName() {
            return poolName;
        }

        public void setPoolName(String poolName) {
            this.poolName = poolName;
        }
    }
}
