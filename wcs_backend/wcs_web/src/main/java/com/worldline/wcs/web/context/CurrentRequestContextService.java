package com.worldline.wcs.web.context;

import com.worldline.wcs.base.model.WcsException;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CurrentRequestContextService {

    public Optional<String> findCurrentUserId() {
        return CurrentRequestContext.userId();
    }

    public Optional<String> findCurrentPositionId() {
        return CurrentRequestContext.positionId();
    }

    public String currentUserId() {
        return findCurrentUserId()
                .orElseThrow(() -> new WcsException("REQUEST_USER_CONTEXT_MISSING", "当前登录用户不存在"));
    }

    public String currentUserIdOrSystem() {
        return findCurrentUserId().orElse("SYSTEM");
    }

    public String currentPositionId() {
        return findCurrentPositionId()
                .orElseThrow(() -> new WcsException("REQUEST_POSITION_CONTEXT_MISSING", "X-Position-Id 不能为空"));
    }

    public CurrentRequestContextSnapshot current() {
        return new CurrentRequestContextSnapshot(currentUserId(), currentPositionId());
    }
}
