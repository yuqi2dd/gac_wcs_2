package com.worldline.wcs.web.system.dto;

public record LoginPublicKeyDto(String algorithm, String publicKey, String cipherTextPrefix) {
}
