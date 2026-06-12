package net.atos.wcs.batch.outAutoAssign;

import net.atos.wcs.entity.agent.AgentInfomation;
import net.atos.wcs.entity.outsource.OutsourceCase;
import org.apache.log4j.Logger;
import workbench.core.services.EntityManager;
import workbench.entities.generated.Message;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.functions.message.MessageManager;
import workbench.utils.DateUtils;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 自动派案消息通知服务
 * 负责发送自动派案成功的系统消息通知
 */
public class AutoAssignNotificationService {

    private static Logger logger = Logger.getLogger(AutoAssignNotificationService.class);

    // 缓存管理器
    private OutAutoAssignCacheManager cacheManager;

    public AutoAssignNotificationService(OutAutoAssignCacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    /**
     * 发送自动派案成功的消息通知
     */
    public void sendAutoAssignNotifications() {
        Map<String, List<OutsourceCase>> successfulAssignments = cacheManager.getSuccessfulAssignments();

        if (successfulAssignments.isEmpty()) {
            logger.info("没有成功的派案记录，无需发送消息通知");
            return;
        }

        logger.info("开始发送自动派案成功消息通知，涉及 " + successfulAssignments.size() + " 个外包机构");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日");
        String businessDate = sdf.format(DateUtils.getBusinessDate("0001"));

        for (Map.Entry<String, List<OutsourceCase>> entry : successfulAssignments.entrySet()) {
            String positionId = entry.getKey();
            List<OutsourceCase> caseList = entry.getValue();
            int caseCount = caseList.size();

            try {
                // 从缓存中获取外包机构信息
                AgentInfomation agentInfo = cacheManager.getAgentInfomationMap().get(positionId);
                if (agentInfo == null) {
                    logger.error("未找到外包机构信息，positionId = " + positionId);
                    continue;
                }

                String agentName = agentInfo.getAgentName();

                // 获取该岗位的用户列表
                Position position = (Position) EntityManager.get(Position.class, positionId);
                if (position == null) {
                    logger.error("未找到岗位信息，positionId = " + positionId);
                    continue;
                }

                Set users = position.getUsers();
                if (users == null || users.isEmpty()) {
                    logger.error("岗位下没有用户，positionId = " + positionId);
                    continue;
                }

                Set<String> receiverIds = new HashSet<String>();
                for (Object userObj : users) {
                    User puser = (User) userObj;
                    receiverIds.add(puser.getUserId());
                }

                // 构建下载链接
                String downloadUrl = buildDownloadUrl(positionId);

                // 构建消息内容
                String messageBody = buildMessageBody(businessDate, agentName, caseCount, downloadUrl);

                // 创建消息对象
                User systemUser = (User) EntityManager.get(User.class, "SYSTEM");
                Message message = new Message();
                message.setMessageTitle("委外自动派案通知");
                message.setSender(systemUser);
                message.setMessageBody(messageBody);
                message.setCreateTime(DateUtils.getSysTimestamp());

                // 发送消息
                MessageManager.getInstance().insertMessage("SYSTEM", receiverIds, message);

                logger.info("成功发送消息通知给外包机构" + agentName + "（" + positionId + "），涉及案件 " + caseCount + " 个");

            } catch (Exception e) {
                logger.error("发送消息通知失败，positionId = " + positionId, e);
            }
        }

        logger.info("自动派案消息通知发送完成");
    }

    /**
     * 构建下载链接
     */
    private String buildDownloadUrl(String positionId) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String today = dateFormat.format(DateUtils.getBusinessDate("0001"));

        // 构建绝对路径链接，从根路径开始，避免相对路径问题
        return "../../../base/blank.jsp?objectName=OutAutoAssignLog&objectEvent=ExportFromMessage" +
                "&assignDateStart=" + today +
                "&assignDateEnd=" + today +
                "&isSuccess=1" +
                "&positionId=" + positionId;
    }

    /**
     * 构建消息内容
     */
    private String buildMessageBody(String businessDate, String agentName, int caseCount, String downloadUrl) {
        StringBuilder messageBody = new StringBuilder();
        messageBody.append(agentName).append("：")
                .append(businessDate).append("委外自动派案（合计").append(caseCount).append("个），烦请跟进！")
                .append("<br/>")
                .append("派案明细详见：<a href=\"").append(downloadUrl).append("\" target=\"_blank\">点击下载委案明细</a>");
        return messageBody.toString();
    }


}
