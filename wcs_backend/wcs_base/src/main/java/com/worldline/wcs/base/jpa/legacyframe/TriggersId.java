package com.worldline.wcs.base.jpa.legacyframe;

import java.io.Serializable;
import java.util.Objects;

public class TriggersId implements Serializable {

    private String triggerName;
    private String triggerGroup;

    public TriggersId() {
    }
    public String getTriggerName() {        return triggerName;    }    public void setTriggerName(String triggerName) {        this.triggerName = triggerName;    }    public String getTriggerGroup() {        return triggerGroup;    }    public void setTriggerGroup(String triggerGroup) {        this.triggerGroup = triggerGroup;    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TriggersId that)) {
            return false;
        }
        return Objects.equals(triggerName, that.triggerName) && Objects.equals(triggerGroup, that.triggerGroup);
    }

    @Override
    public int hashCode() {
        return Objects.hash(triggerName, triggerGroup);
    }
}
