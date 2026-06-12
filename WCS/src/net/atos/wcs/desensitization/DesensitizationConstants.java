package net.atos.wcs.desensitization;

/**
 * 脱敏功能相关常量
 */
public final class DesensitizationConstants {

    /**
     * 审批状态枚举
     */
    public enum ApprovalStatus {
        /**
         * 待审批
         */
        PENDING("PENDING", "待审批"),

        /**
         * 审批通过
         */
        APPROVED("APPROVED", "审批通过"),

        /**
         * 拒绝
         */
        REJECTED("REJECTED", "拒绝");

        private final String code;
        private final String description;

        ApprovalStatus(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        /**
         * 根据代码获取枚举
         */
        public static ApprovalStatus fromCode(String code) {
            if (code == null) {
                return null;
            }
            for (ApprovalStatus status : values()) {
                if (status.code.equals(code)) {
                    return status;
                }
            }
            return null;
        }

        /**
         * 判断是否为指定状态
         */
        public boolean is(String code) {
            return this.code.equals(code);
        }

        @Override
        public String toString() {
            return code;
        }
    }

    /**
     * 查看类型枚举
     */
    public enum ViewType {
        /**
         * 白名单用户查看
         */
        WHITELIST("WHITELIST", "白名单"),

        /**
         * 审批通过后查看
         */
        APPROVED("APPROVED", "审批通过");

        private final String code;
        private final String description;

        ViewType(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        /**
         * 根据代码获取枚举
         */
        public static ViewType fromCode(String code) {
            if (code == null) {
                return null;
            }
            for (ViewType type : values()) {
                if (type.code.equals(code)) {
                    return type;
                }
            }
            return null;
        }

        /**
         * 判断是否为指定类型
         */
        public boolean is(String code) {
            return this.code.equals(code);
        }

        @Override
        public String toString() {
            return code;
        }
    }

    /**
     * 系统参数名称常量
     */
    public static final class ParamNames {
        /**
         * 脱敏功能开关
         */
        public static final String DESENSITIZATION_ENABLED = "DESEN_ENABLED";

        /**
         * 脱敏审批功能开关
         */
        public static final String DESENSITIZATION_APPROVAL_ENABLED = "DESEN_APPROVAL_ENAB";

        /**
         * 脱敏白名单用户
         */
        public static final String DESENSITIZATION_WHITELIST = "DESEN_WHITELIST";

        /**
         * 脱敏查看时效（分钟）
         */
        public static final String DESENSITIZATION_VIEW_DURATION = "DESEN_VIEW_DURATION";
    }

    /**
     * 默认值常量
     */
    public static final class DefaultValues {
        /**
         * 默认查看时效（分钟）
         */
        public static final int DEFAULT_VIEW_DURATION = 5;
    }

    // 防止实例化
    private DesensitizationConstants() {
        throw new AssertionError("Cannot instantiate constants class");
    }
}
