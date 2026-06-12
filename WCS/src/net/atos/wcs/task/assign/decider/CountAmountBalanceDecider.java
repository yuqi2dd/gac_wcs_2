package net.atos.wcs.task.assign.decider;

import java.util.Iterator;
import java.util.List;

import net.atos.wcs.task.assign.CandidatePositionEntry;
import net.atos.wcs.task.assign.CandidateUserEntry;
import net.atos.wcs.task.assign.IAssigneeDecider;
import net.atos.wcs.taskstat.AbstractTaskCountCollector;
import net.atos.wcs.taskstat.StatEntry;

public class CountAmountBalanceDecider implements IAssigneeDecider{

	public String decidePosition(AbstractTaskCountCollector collector, List<CandidatePositionEntry> candidatePositions) {
		if(candidatePositions == null || candidatePositions.size() == 0)
			return null;
		CandidatePositionEntry selPositionEntry = null;
		for(Iterator<CandidatePositionEntry> it=candidatePositions.iterator();it.hasNext();){
			CandidatePositionEntry currPositionEntry = it.next();
			//如果权重为0，则跳过
			Integer power = currPositionEntry.getPower();
			if(power == 0)
				continue;
			//如果selPositionId 为空，则默认选第一个
			if(selPositionEntry == null){
				selPositionEntry = currPositionEntry;
				continue;
			}
			//如果selPosition有值，则与当前值比较
			StatEntry currStat = collector.getStatEntry(currPositionEntry.getPositionId());
			//如果当前position尚未分配，则选择它
			if(currStat == null){
				selPositionEntry = currPositionEntry;
				break;
			}else{	// 否则比较当前比重与前一个比重
				StatEntry preStat = collector.getStatEntry(selPositionEntry.getPositionId());
				if(preStat == null)
					break;
				
				float preRate = preStat.getCount()/(float)selPositionEntry.getPower();
				float currRate = currStat.getCount()/(float)currPositionEntry.getPower();
				
				if(currRate < preRate)
					selPositionEntry = currPositionEntry;
			}
		}
		if(selPositionEntry != null)
			return selPositionEntry.getPositionId();
		else
			return null;
	}

	public String decideUser(AbstractTaskCountCollector collector, List<CandidateUserEntry> candidateUsers) {
		if(candidateUsers == null || candidateUsers.size() == 0)
			return null;
		CandidateUserEntry selUserEntry = null;
		for(Iterator<CandidateUserEntry> it=candidateUsers.iterator();it.hasNext();){
			CandidateUserEntry currUserEntry = it.next();
			// 如果以后使用了用户权重，则启用这段逻辑
			//如果权重为0，则跳过
			Integer power = currUserEntry.getPower();
			if(power == 0)
				continue;
		//	currUserEntry.setPower(1);	//开始以上代码时，需屏蔽这句
			//如果selUserId 为空，则默认选第一个
			if(selUserEntry == null){
				selUserEntry = currUserEntry;
				continue;
			}
			//如果selUser有值，则与当前值比较
			StatEntry currStat = collector.getStatEntry(currUserEntry.getUserId());
			//如果当前User尚未分配，则选择它
			if(currStat == null){
				selUserEntry = currUserEntry;
				break;
			}else{	// 否则比较当前比重与前一个比重
				StatEntry preStat = collector.getStatEntry(selUserEntry.getUserId());
				if(preStat == null)
					break;
				float preRate = preStat.getCount()/(float)selUserEntry.getPower();
				float currRate = currStat.getCount()/(float)currUserEntry.getPower();
				
				if(currRate < preRate)
					selUserEntry = currUserEntry;
			}
		}
		if(selUserEntry != null)
			return selUserEntry.getUserId();
		else
			return null;
	}

}
