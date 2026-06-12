package com.worldline.wcs.base.security;

import java.util.List;

public record UserPrincipal(String userId, String username, List<String> roles) {
}
