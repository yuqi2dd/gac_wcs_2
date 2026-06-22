package com.worldline.wcs.base.jpa.inforepairdata;

import com.worldline.wcs.base.jpa.inforepairdata.InfoRepairFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface InfoRepairFeedbackRepository extends JpaRepository<InfoRepairFeedback, String>, JpaSpecificationExecutor<InfoRepairFeedback> {

    java.util.List<InfoRepairFeedback> findByFeedbackIdAndFeedbackTypeOrderByUpdateTimeDesc(
            String feedbackId, String feedbackType);
}
