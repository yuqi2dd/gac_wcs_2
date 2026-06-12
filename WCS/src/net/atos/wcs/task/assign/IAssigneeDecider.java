package net.atos.wcs.task.assign;

import java.util.List;

import net.atos.wcs.taskstat.AbstractTaskCountCollector;

public interface IAssigneeDecider {

	String decidePosition(AbstractTaskCountCollector collector, List<CandidatePositionEntry> candidatePositions);
	String decideUser(AbstractTaskCountCollector collector, List<CandidateUserEntry> candidateUsers);
}
