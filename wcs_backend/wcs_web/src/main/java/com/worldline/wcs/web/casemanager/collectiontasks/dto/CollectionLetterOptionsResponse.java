package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

/** 任务详情「信函」弹窗候选项。对齐旧 CCLetter.PreSendLetter。 */
public record CollectionLetterOptionsResponse(
        String taskId,
        String caseId,
        String contractNo,
        boolean noTemplate,
        boolean noAddress,
        List<CollectionLetterOptionDto> templates,
        String selectedTemplateId,
        List<CollectionLetterReceiverDto> receivers,
        String selectedReceiverKey) {}
