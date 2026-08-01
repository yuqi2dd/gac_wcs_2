package com.worldline.wcs.web.casemanager.letter.dto;

import java.util.List;

/** 任务详情「信函」弹窗候选项。对齐旧 CCLetter.PreSendLetter。 */
public record LetterOptionsResponse(
        String taskId,
        String caseId,
        String contractNo,
        boolean noTemplate,
        boolean noAddress,
        List<LetterOptionDto> templates,
        String selectedTemplateId,
        List<LetterReceiverDto> receivers,
        String selectedReceiverKey) {}
