package com.worldline.wcs.web.system.maintainhistory.logger;

import com.worldline.wcs.web.system.maintainhistory.entity.MaintainHistory;
import com.worldline.wcs.web.system.maintainhistory.repository.MaintainHistoryRepository;
import java.util.Date;
import org.springframework.stereotype.Component;

@Component
public class MaintainLoggerSupport {

    private final MaintainHistoryRepository maintainHistoryRepository;

    public MaintainLoggerSupport(MaintainHistoryRepository maintainHistoryRepository) {
        this.maintainHistoryRepository = maintainHistoryRepository;
    }

    public void save(MaintainHistory history) {
        maintainHistoryRepository.save(history);
    }

    public Date now() {
        return new Date();
    }
}
