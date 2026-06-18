package com.worldline.wcs.web.system.base.dto;

public record QuietLoginResultDto(
        String actionResult,
        String actionType,
        String actionMessage,
        String userId,
        String positionId,
        String accessToken,
        String host,
        String entId,
        String loginKey,
        String productId) {

    public static QuietLoginResultDto failure(String actionType, String actionMessage) {
        return new QuietLoginResultDto("failure", actionType, actionMessage, null, null, null, null, null, null, null);
    }
}
