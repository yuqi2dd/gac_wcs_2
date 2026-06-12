package net.atos.wcs.batch.archive.handler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.apache.log4j.Logger;

/**
 * 归档处理器注册器
 * 使用单例模式管理所有归档处理器的注册和执行
 */
public class ArchiveHandlerRegistry {

    private static final Logger logger = Logger.getLogger(ArchiveHandlerRegistry.class);

    private static ArchiveHandlerRegistry instance;
    private Map<String, ArchiveHandler> handlers = new LinkedHashMap<String, ArchiveHandler>();
    private List<ArchiveHandler> orderedHandlers = new ArrayList<ArchiveHandler>();
    private String currentBatchId;
    private String archiveType = "BATCH";
    private String restoreType = "BATCH";

    private ArchiveHandlerRegistry() {
    }

    /**
     * 获取单例实例
     */
    public static synchronized ArchiveHandlerRegistry getInstance() {
        if (instance == null) {
            instance = new ArchiveHandlerRegistry();
        }
        return instance;
    }

    /**
     * 注册归档处理器
     */
    public synchronized void registerHandler(ArchiveHandler handler) {
        if (handler == null) {
            logger.warn("尝试注册空的归档处理器");
            return;
        }

        String handlerName = handler.getHandlerName();

        if (handlers.containsKey(handlerName)) {
            logger.warn("归档处理器已存在，将被替换: " + handlerName);
        }

        handlers.put(handlerName, handler);

        // 重新构建有序列表
        rebuildOrderedHandlers();
    }

    /**
     * 获取指定名称的处理器
     */
    public ArchiveHandler getHandler(String handlerName) {
        return handlers.get(handlerName);
    }

    /**
     * 获取所有处理器（按顺序）
     */
    public List<ArchiveHandler> getAllHandlers() {
        return new ArrayList<ArchiveHandler>(orderedHandlers);
    }

    /**
     * 设置当前批次ID
     */
    public void setCurrentBatchId(String batchId) {
        this.currentBatchId = batchId;

        // 为所有处理器设置批次ID
        for (ArchiveHandler handler : handlers.values()) {
            handler.setCurrentBatchId(batchId);
        }
    }

    public void setArchiveType(String archiveType) {
        if (archiveType != null) {
            this.archiveType = archiveType;
        }
    }

    public void setRestoreType(String restoreType) {
        if (restoreType != null) {
            this.restoreType = restoreType;
        }
    }

    /**
     * 按单个案件执行所有处理器的归档操作（线程池并发执行）
     */
    public ArchiveResult executeArchiveBySingleCase(final String caseId, final String contractNo, final String contractId) {
        logger.info("开始执行单案件归档: " + caseId + ", 处理器数量: " + orderedHandlers.size());

        ArchiveResult result = new ArchiveResult();
        ExecutorService executor = Executors.newFixedThreadPool(5);
        List<Future<HandlerExecutionResult>> futures = new ArrayList<Future<HandlerExecutionResult>>();

        for (final ArchiveHandler handler : orderedHandlers) {
            futures.add(executor.submit(new Callable<HandlerExecutionResult>() {
                public HandlerExecutionResult call() {
                    AbstractArchiveHandler.setArchiveType(archiveType);
                    try {
                        boolean success = handler.archiveBySingleCase(caseId, contractNo, contractId);
                        return new HandlerExecutionResult(handler, success, null);
                    } catch (Exception e) {
                        return new HandlerExecutionResult(handler, false, e);
                    } finally {
                        AbstractArchiveHandler.clearArchiveType();
                    }
                }
            }));
        }

        for (Future<HandlerExecutionResult> future : futures) {
            try {
                HandlerExecutionResult executionResult = future.get();
                if (executionResult.success) {
                    result.addSuccessHandler(executionResult.handler.getHandlerName(), executionResult.handler.getTableName());
                } else {
                    String errorMsg = executionResult.exception != null ? executionResult.exception.getMessage() : "归档处理返回失败";
                    result.addFailureHandler(executionResult.handler.getHandlerName(), executionResult.handler.getTableName(), errorMsg);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("等待归档线程完成时被中断", e);
                result.addFailureHandler("UNKNOWN", "UNKNOWN", "线程被中断");
            } catch (ExecutionException e) {
                logger.error("归档线程执行异常", e);
                result.addFailureHandler("UNKNOWN", "UNKNOWN", e.getMessage());
            }
        }

        executor.shutdown();

        logger.info("单案件归档完成 - 成功: " + result.getSuccessCount() + ", 失败: " + result.getFailureCount());
        return result;
    }

    /**
     * 执行单案件恢复操作
     */
    public RestoreResult executeRestoreBySingleCase(final String caseId, final String contractNo, final String contractId) {
        logger.info("开始执行单案件恢复: " + caseId + ", 处理器数量: " + orderedHandlers.size());

        RestoreResult result = new RestoreResult();

        ExecutorService executor = Executors.newFixedThreadPool(5);
        List<Future<HandlerExecutionResult>> futures = new ArrayList<Future<HandlerExecutionResult>>();

        for (final ArchiveHandler handler : orderedHandlers) {
            futures.add(executor.submit(new Callable<HandlerExecutionResult>() {
                public HandlerExecutionResult call() {
                    AbstractArchiveHandler.setRestoreType(restoreType);
                    try {
                        boolean success = handler.restoreBySingleCase(caseId, contractNo, contractId);
                        return new HandlerExecutionResult(handler, success, null);
                    } catch (Exception e) {
                        return new HandlerExecutionResult(handler, false, e);
                    } finally {
                        AbstractArchiveHandler.clearRestoreType();
                    }
                }
            }));
        }

        for (Future<HandlerExecutionResult> future : futures) {
            try {
                HandlerExecutionResult executionResult = future.get();
                if (executionResult.success) {
                    result.addSuccess(executionResult.handler);
                } else {
                    result.addFailure(executionResult.handler, executionResult.exception);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("等待恢复线程完成时被中断", e);
                result.addFailure(null, e);
            } catch (ExecutionException e) {
                logger.error("恢复线程执行异常", e);
                result.addFailure(null, e);
            }
        }

        executor.shutdown();

        logger.info("单案件恢复完成 - 成功: " + result.getSuccessCount() + ", 失败: " + result.getFailureCount());
        return result;
    }

    /**
     * 重新构建有序处理器列表
     */
    private void rebuildOrderedHandlers() {
        orderedHandlers.clear();
        orderedHandlers.addAll(handlers.values());
        logger.debug("重新构建处理器注册顺序，数量: " + orderedHandlers.size());
    }

    /**
     * 获取注册的处理器数量
     */
    public int getHandlerCount() {
        return handlers.size();
    }

    /**
     * 清除所有注册的处理器（主要用于测试）
     */
    public synchronized void clearAll() {
        handlers.clear();
        orderedHandlers.clear();
        logger.info("清除所有注册的处理器");
    }

    /**
     * 归档操作结果类
     */
    public static class ArchiveResult {
        private List<HandlerResult> successResults = new ArrayList<HandlerResult>();
        private List<HandlerResult> failureResults = new ArrayList<HandlerResult>();

        public void addSuccessHandler(String handlerName, String tableName) {
            successResults.add(new HandlerResult(handlerName, tableName, null));
        }

        public void addFailureHandler(String handlerName, String tableName, String errorMsg) {
            failureResults.add(new HandlerResult(handlerName, tableName, errorMsg));
        }

        public int getSuccessCount() {
            return successResults.size();
        }

        public int getFailureCount() {
            return failureResults.size();
        }

        public boolean isAllSuccess() {
            return failureResults.isEmpty();
        }

        public List<HandlerResult> getSuccessResults() {
            return successResults;
        }

        public List<HandlerResult> getFailureResults() {
            return failureResults;
        }

        @Override
        public String toString() {
            return "ArchiveResult[成功: " + getSuccessCount() + ", 失败: " + getFailureCount() + "]";
        }
    }

    /**
     * 处理器结果类
     */
    public static class HandlerResult {
        private String handlerName;
        private String tableName;
        private String errorMsg;

        public HandlerResult(String handlerName, String tableName, String errorMsg) {
            this.handlerName = handlerName;
            this.tableName = tableName;
            this.errorMsg = errorMsg;
        }

        public String getHandlerName() {
            return handlerName;
        }

        public String getTableName() {
            return tableName;
        }

        public String getErrorMsg() {
            return errorMsg;
        }

        @Override
        public String toString() {
            return "HandlerResult[" + handlerName + ", " + tableName +
                    (errorMsg != null ? ", 错误: " + errorMsg : "") + "]";
        }
    }


    /**
     * 恢复结果类
     */
    public static class RestoreResult {
        private List<ArchiveHandler> successHandlers = new ArrayList<ArchiveHandler>();
        private List<ArchiveHandler> failureHandlers = new ArrayList<ArchiveHandler>();
        private Map<ArchiveHandler, Exception> exceptions = new HashMap<ArchiveHandler, Exception>();

        public void addSuccess(ArchiveHandler handler) {
            successHandlers.add(handler);
        }

        public void addFailure(ArchiveHandler handler, Exception e) {
            failureHandlers.add(handler);
            if (e != null) {
                exceptions.put(handler, e);
            }
        }

        public boolean isAllSuccess() {
            return failureHandlers.isEmpty();
        }

        public int getSuccessCount() {
            return successHandlers.size();
        }

        public int getFailureCount() {
            return failureHandlers.size();
        }

        public List<ArchiveHandler> getFailureHandlers() {
            return failureHandlers;
        }

        public Map<ArchiveHandler, Exception> getExceptions() {
            return exceptions;
        }

        @Override
        public String toString() {
            return "RestoreResult{" +
                    "成功=" + successHandlers.size() +
                    ", 失败=" + failureHandlers.size() +
                    '}';
        }
    }

    private static class HandlerExecutionResult {
        private final ArchiveHandler handler;
        private final boolean success;
        private final Exception exception;

        private HandlerExecutionResult(ArchiveHandler handler, boolean success, Exception exception) {
            this.handler = handler;
            this.success = success;
            this.exception = exception;
        }
    }
}
