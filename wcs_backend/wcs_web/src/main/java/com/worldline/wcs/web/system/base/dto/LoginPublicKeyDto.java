package com.worldline.wcs.web.system.base.dto;

public record LoginPublicKeyDto(String algorithm, String publicKey, String cipherTextPrefix) {
}
