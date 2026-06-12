package net.atos.wcs.batch.archive.handlerjdbc;

import net.atos.wcs.batch.archive.handler.ArchiveHandlerRegistry;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * 版归档处理器初始化器。
 * 统一维护“哪些表参与归档/恢复”以及每张表的筛选条件。
 */
public class ArchiveHandlerInitializer {

    private static final Log logger = LogFactory.getLog(ArchiveHandlerInitializer.class);

    private static boolean initialized = false;

    public static synchronized void initializeHandlers() {
        if (initialized) {
            logger.info("归档处理器已经初始化过，跳过重复初始化");
            return;
        }

        try {
            logger.info("开始初始化 归档处理器...");
            ArchiveHandlerRegistry registry = ArchiveHandlerRegistry.getInstance();
            registry.clearAll();

            registerArchiveAndRestoreHandlers();
            registerArchiveOnlyHandlers();

            logger.info("归档处理器配置完成");
            logger.info("归档处理器初始化完成，注册数量: " + registry.getHandlerCount());
            initialized = true;
        } catch (Exception e) {
            logger.error("初始化 归档处理器失败", e);
            throw new RuntimeException("初始化 归档处理器失败", e);
        }
    }

    public static synchronized void reset() {
        initialized = false;
        ArchiveHandlerRegistry.getInstance().clearAll();
        logger.info("归档处理器初始化状态已重置");
    }

    /**
     * 注册支持归档和恢复的处理器。
     */
    private static void registerArchiveAndRestoreHandlers() {
        new CollectionArchiveHandler();
        GenericArchiveHandler.create("BD_CASE_MEMO", "CASE_ID = :caseId");
        GenericArchiveHandler.create("BD_CAR_INFO", "CASE_ID = :caseId");
        GenericArchiveHandler.create("BD_CAR_INFO_MAIN", "CASE_ID = :caseId");
        GenericArchiveHandler.create("BD_REPOSS_ENTRY", "CASE_ID = :caseId");
        GenericArchiveHandler.create("BD_TELNBR_MEMO", "CONTRACT_ID = :contractId");
        GenericArchiveHandler.create("CM_CONTRACT_SUM", "CASE_ID = :caseId");
        GenericArchiveHandler.create("BD_STRAW_BUYER", "CASE_ID = :caseId");
        GenericArchiveHandler.create("BD_REPAY_ENTRY", "CASE_ID = :caseId");
        GenericArchiveHandler.create("BD_ASSESS_ESTIMATE", "CASE_ID = :caseId");
        GenericArchiveHandler.create("BD_REPOSS_MEMO", "CASE_ID = :caseId");
        GenericArchiveHandler.create("BD_VEHICLE_PUT", "CASE_ID = :caseId");
        GenericArchiveHandler.create("BD_WCS_CUSTOMER_ADDRESS_INFO", "CONTRACT_ID = :contractId");
        GenericArchiveHandler.create("BD_WCS_CUSTOMER_PHONE_INFO", "CONTRACT_ID = :contractId");
        GenericArchiveHandler.create("CFV_PORTFOLIO", "CASE_ID = :caseId");
        GenericArchiveHandler.create("CFV_RECORD", "CASE_ID = :caseId");
        GenericArchiveHandler.create("CT_INFO_REPAIR_ADDRESS", "CASE_ID = :caseId");
        GenericArchiveHandler.create("CT_INFO_REPAIR_CAR", "CASE_ID = :caseId");
        GenericArchiveHandler.create("CT_INFO_REPAIR_PHONE", "CASE_ID = :caseId");
        GenericArchiveHandler.create("OUTSRC_PORTFOLIO", "CASE_ID = :caseId");
    }

    /**
     * 注册仅归档、不开放恢复的处理器。
     */
    private static void registerArchiveOnlyHandlers() {
        new ChannelRecordArchiveHandler(false);
        GenericArchiveHandler.createArchiveOnly("BD_REMIND_INFO", "CASE_ID = :caseId");
        GenericArchiveHandler.createArchiveOnly("CM_LETTER_CONTENT", "CASE_ID = :caseId");
    }
}
