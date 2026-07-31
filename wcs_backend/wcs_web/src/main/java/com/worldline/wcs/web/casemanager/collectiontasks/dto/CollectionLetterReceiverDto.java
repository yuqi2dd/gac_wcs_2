package com.worldline.wcs.web.casemanager.collectiontasks.dto;

/**
 * 信函地址收件人。
 * receiverKey 对齐旧 JSP：roleCode,roleDsc,bpId,bpName,country,province,city,building,postalCde,addressType
 */
public record CollectionLetterReceiverDto(
        String receiverKey,
        String roleCode,
        String roleDsc,
        String bpId,
        String bpName,
        String province,
        String city,
        String building,
        String postalCde,
        String label) {}
