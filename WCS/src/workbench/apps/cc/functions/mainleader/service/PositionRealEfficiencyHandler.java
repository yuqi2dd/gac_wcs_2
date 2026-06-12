package workbench.apps.cc.functions.mainleader.service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.log4j.Logger;
import org.apache.log4j.spi.LoggerFactory;
import org.dom4j.Element;

import workbench.app.cc.entities.generated.EfficiencyTotal;
import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import workbench.core.ext.hibernate.JdbcTemplateEx;
import workbench.core.services.EntityManager;
import workbench.core.xml.dom4j.Dom4jUtils;
import workbench.entities.generated.Position;
import workbench.utils.DateUtils;

public class PositionRealEfficiencyHandler {
	private Logger logger = Logger.getLogger(getClass());
	private String kpiModel = "GROUP";
	private static final String META_USER="EfficiencyTotalForUser";
	private static final String META_POSITION="EfficiencyTotalForPosition";
	private List propertyNames ;
	private Map<String,String> positionAndParentIdMap = new HashMap<String,String>();//key:positionId value:parent positionId of key
	private List lastSonPositionIds ;
	private Map<String, KpiHelperForPosition> lastSonpositionKpiHelperMap = new HashMap<String, KpiHelperForPosition>();
	private Map<String, KpiHelperForPosition> positionKpiHelperMap = new HashMap<String, KpiHelperForPosition>();
	private String lastPositionNoUser = "N";
	private Map<String,HashSet> lastPositionUser = new HashMap<String,HashSet>();
	private List selfUserKpiList ;
	/*** For OnlyOnePositionKPIHelper
	 *  ***/
	private boolean GroupChangeToUser=false;
	/*** LIUCHAOFAN End ***/
	
	/**
	 * 由岗位ID取其下一级别岗位的KPI信息
	 * @param positionId 待查看岗位
	 * @throws Exception 
	 */
	public List getKPIInfor(String positionId,boolean getSonPositionKpi) throws Exception {
		positionKpiHelperMap.clear();
		boolean groupKpi = false;
		if(positionId.endsWith("GROUP")){
			int i = positionId.indexOf("GROUP");
			positionId = positionId.substring(0, i-1);
			groupKpi = true;
		}
		Position position = getPosition(positionId);
		boolean haveSonPosition = haveSonPosition(position);
		if(!haveSonPosition)
			//该岗位已是最底层岗位，催收员岗
			kpiModel = "USER";
		/*** ADD BY LIUCHAOFAN ***/
		//if(GroupChangeToUser) kpiModel = "USER";
		
		return getKpiHelper(kpiModel,position,getSonPositionKpi,groupKpi);
	}
	

	
	
	/**
	 * 查看position是否有子岗位
	 * @param position
	 * @return 如果有子岗位则返回true否则false
	 */
	private boolean haveSonPosition(Position position) {
		SQL sql = SQL.begin().sql("select count(*) as count from sm_position as position where position.parent_position_id=?",position.getPositionId()).end();
		Map countMap = JdbcTemplateEx.getInstance().findFirst(sql);
		int count =(Integer) countMap.get("count");
		if(count==0)
			return false;
		else
			return true;
	}

	

	/**
	 * 取与当前岗位同级的绩效信息
	 * @param kpiModel "USER"表示待查看的岗位为最底层催收员岗
	 * @throws Exception 
	 */
	private List getKpiHelper(String kpiModel,Position position,boolean getSonPositionKpi,boolean groupKpi) throws Exception {
		lastPositionNoUser = "N";
		getPropertyNames(kpiModel);
		if("USER".equals(kpiModel)){
			//如果是查看最底层催收员之间绩效则会走到这里直接从CM_EFFICIENCY_TOTAL取出当天催收绩效
			List list = getUserKpiInfor(position.getPositionId());
			EfficiencyTotal efficiencyTotal = getKpiInfor4Group(position.getPositionId());
			if(efficiencyTotal!=null){
				efficiencyTotal.setUserId(position.getPositionId()+"_GROUP");
				list.add(efficiencyTotal);
			}
			return getUserModelKpiList(list,false,position.getPositionId());
		}
		else{
			/**
			 * 因为主管等有可能也会处理案件，此时如果主管查看绩效信息并且点击其本身或与该岗位同级的岗位时，页面应该跳转到被点击岗的下属岗KPI信息列表以及其
			 * 本身岗位下用户的KPI信息
			 * modify by SongChaoqun 20100910
			 */
			if(getSonPositionKpi){
				List userKpiInfor = getUserKpiInfor(position.getPositionId());
				selfUserKpiList = getUserModelKpiList(userKpiInfor, false, position.getPositionId());
			}
			/**
			 * END
			 */
			List<String> parentList = new ArrayList<String>();
			String parentPositionId = null;
			if(getSonPositionKpi){
				parentPositionId = position.getPositionId();
				parentList.add(parentPositionId);
			}
			else{
				Position parentPosition = position.getParentPosition();
				parentPositionId = parentPosition.getPositionId();
				parentList.add(parentPositionId);
			}
			boolean stop0 = false;
			if(lastSonPositionIds!=null)
				lastSonPositionIds.clear();
			while(!stop0){
				List returnList = checkSonPosition(parentList);
				if(returnList!=null&&returnList.size()>0)
					parentList = returnList;
				else
					stop0 = true;
				}
			/*
			 * 将底层催收员的催收绩效按POSITIONID汇总 之后放到KpiHelperForPosition
			 */
			if(lastSonPositionIds.size()>0){
				List addSonPositionId = new ArrayList();
				SQL sql = SQL.begin().sql("select count(*) as sonCount,position_id as positionId from sm_user_position where position_id ").in(lastSonPositionIds)
							.sql(" group by position_id").end();
				List sonCountList = JdbcTemplateEx.getInstance().find(sql);
				Map<String,Integer> sonCountMap = new HashMap<String,Integer>();
				for(Iterator it = sonCountList.iterator();it.hasNext();){
					Map map = (Map)it.next();
					int sonCount = (Integer)map.get("sonCount");
					String positionId = (String)map.get("positionId");
					sonCountMap.put(positionId, sonCount);
				}
				for(Iterator<String> it = lastSonPositionIds.iterator();it.hasNext();){
					String lastSonPositionId = it.next();
					List list = getUserKpiInfor(lastSonPositionId);
					List userKpiHelperList = getUserModelKpiList(list,false,lastSonPositionId);

					int sonCount = 0;
					if(sonCountMap.containsKey(lastSonPositionId)){
						sonCount = sonCountMap.get(lastSonPositionId);
					}
					
					KpiHelperForPosition kpiHelperPosition = getPositionModelKpiList(userKpiHelperList,lastSonPositionId,sonCount);
					lastSonpositionKpiHelperMap.put(lastSonPositionId, kpiHelperPosition);
					positionKpiHelperMap.put(lastSonPositionId, kpiHelperPosition);
					int count = getGroupCaseCountByPiD(lastSonPositionId);
					if(count>0){
						EfficiencyTotal efficiencyTotal = getKpiInfor4Group(lastSonPositionId);
						if(efficiencyTotal!=null){
							list.clear();
							list.add(efficiencyTotal);
							userKpiHelperList = getUserModelKpiList(list,true,null);
							KpiHelperForPosition kpiHelperPositionNoUserId = getPositionModelKpiList(userKpiHelperList,lastSonPositionId+"_GROUP",sonCount);
							lastSonpositionKpiHelperMap.put(lastSonPositionId+"_GROUP", kpiHelperPositionNoUserId);
							positionKpiHelperMap.put(lastSonPositionId+"_GROUP", kpiHelperPositionNoUserId);
							addSonPositionId.add(lastSonPositionId+"_GROUP");
						}
					}
				}
				if(addSonPositionId.size()>0)
					lastSonPositionIds.addAll(addSonPositionId);
			}
			else{
				throw new Exception("lastSonPositionIds was null");
			}
			boolean stop1 = false;
			
			Set<String> sonPositionIds = new HashSet<String>();
			sonPositionIds.addAll(lastSonPositionIds);
			
			
			//added by mazheng 20101011 start
			Node node=new Node();
			node.setId(parentPositionId);
			node.setParent(node);
			Tree tree=new Tree(node);
			travelTree(node);	
			/*while(!stop1){
				Set<String> set = sumAllKpiHelperForPosition(sonPositionIds);
				if(set!=null&&set.size()>0){
					sonPositionIds = set ;
				}
				else{
					stop1 = true;
				}
			}*/
			//end
			List kpi4PositionHelperList = new ArrayList();
			SQL sql = SQL.begin().sql("select position_id as positionId from sm_position where " +
					"parent_position_id = ? and position_id != parent_position_id ",parentPositionId).end();
//			SQL sql = SQL.begin().sql("select positionId from Position where parentPosition.positionId=?",parentPosition.getPositionId()).end();
			List list = JdbcTemplateEx.getInstance().find(sql);
			for(Iterator it = list.iterator();it.hasNext();){
				Map object = (Map)it.next();
				String id = object.get("positionId").toString();
				if(!groupKpi&&!getSonPositionKpi){//用户模式，且点击功能菜单进入的分支
					kpi4PositionHelperList.add(positionKpiHelperMap.get(id));
				}
				else if(!groupKpi&&getSonPositionKpi){//用户模式，且点击页面岗位链接进入的分支
					kpi4PositionHelperList.add(positionKpiHelperMap.get(id));
					continue;
				}
				if(positionKpiHelperMap.containsKey(id+"_GROUP")){
					kpi4PositionHelperList.add(positionKpiHelperMap.get(id+"_GROUP"));
					if(groupKpi&&lastSonPositionIds.contains(id+"_GROUP")){
						lastPositionNoUser = "Y";
					}
				}
					
			}
//			
			return kpi4PositionHelperList;
		}
	}
	
	private int getGroupCaseCountByPiD(String lastSonPositionId) {
		SQL sql = SQL.begin().sql("select count(*) from CaseSum as caseSum where caseSum.currUserId is null and caseSum.currPositionId=?",lastSonPositionId)
								.sql(" and caseSum.myCase.closeDate is null").end();
		int count = (Integer)HibernateTemplateEx.getInstance().findOneByHql(sql);
		return count;
	}
	public List checkSonPosition(List<String>  parentPositionIds){
		List haveSonPositionList = new ArrayList();
		List<String> returnPositionId = new ArrayList<String>();
		SQL sql = getSonPositionSQL(parentPositionIds);
		List list = HibernateTemplateEx.getInstance().findByHQL(sql);
		for(Iterator it = list.iterator();it.hasNext();){
			Object[] object = (Object[])it.next();
			Object parentId = object[1];
			if(parentPositionIds.contains(parentId)&&!parentId.equals(object[0])){
				haveSonPositionList.add(parentId);
				positionAndParentIdMap.put(object[0].toString(), object[1].toString());
				positionAndParentIdMap.put(object[0].toString()+"_GROUP", object[1].toString()+"_GROUP");
				returnPositionId.add(object[0].toString());
			}
			else{
				positionAndParentIdMap.put(object[0].toString(), object[1].toString());
				positionAndParentIdMap.put(object[0].toString()+"_GROUP", object[1].toString()+"_GROUP");
			}
		}
		parentPositionIds.removeAll(haveSonPositionList);
		if(parentPositionIds.size()>0){
			if(lastSonPositionIds==null)
				lastSonPositionIds = new ArrayList();
			for(Iterator<String> it = parentPositionIds.iterator();it.hasNext();){
				lastSonPositionIds.add(it.next());
			}
		}
		return returnPositionId;
	}
	//added by mazheng 20101011 start
	 public  void travelTree(Node root) {
	    	List<Node> sonList=root.getSonList();
	    	if(sonList==null||sonList.size()==0) {
	    		vist(root);
	    		return;
	    	}
	    	for(Iterator<Node> it=sonList.iterator();it.hasNext();) {
	    		Node temp=it.next();
	    		travelTree(temp);
	    	}
	    	vist(root);
	    	return;
	    }
	 public void vist(Node root) {
		 if(positionKpiHelperMap.containsKey(root.getId())){
			logger.info(root.getId()+"----------------------------kpi has been inited----------------------------");
		 }
		 else{
			 KpiHelperForPosition kpiHelperForPosition = new KpiHelperForPosition();
			 kpiHelperForPosition.setPositionId(root.getId());
			 List userKpiList = getUserKpiInfor(root.getId());
			 List userKpiHelperList = getUserModelKpiList(userKpiList, false, root.getId());
			 KpiHelperForPosition positionKpiHelperList = getPositionModelKpiList(userKpiHelperList, root.getId(), userKpiList.size());
			 sumKpiPositionHelper(kpiHelperForPosition,positionKpiHelperList);
			 for(Iterator<Node> it=root.getSonList().iterator();it.hasNext();) {
				 Node son=it.next();
				 KpiHelperForPosition fromKpiHelper = positionKpiHelperMap.get(son.getId());
				 if(fromKpiHelper!=null){
					 sumKpiPositionHelper(kpiHelperForPosition,fromKpiHelper);
				 }
			 }
			 positionKpiHelperMap.put(root.getId(), kpiHelperForPosition);
		 }
	 }
	//end
	public Set<String> sumAllKpiHelperForPosition(Set positionIds){
		Set<String> parentPositionList = new HashSet<String>();
		for(Iterator<String> it = positionIds.iterator();it.hasNext();){
			String sonPositionId = it.next();
			String parentIdOfSonPosition = positionAndParentIdMap.get(sonPositionId);
			if(parentIdOfSonPosition!=null&&!"".equals(parentIdOfSonPosition)&&!sonPositionId.equals(parentIdOfSonPosition)){
				parentPositionList.add(parentIdOfSonPosition);
			}
			else
				return null;//should use key words continue;				
			if(positionKpiHelperMap.containsKey(parentIdOfSonPosition)){
				KpiHelperForPosition kpiHelperForPosition = positionKpiHelperMap.get(parentIdOfSonPosition);
				KpiHelperForPosition fromKpiHelper = positionKpiHelperMap.get(sonPositionId);
				if(fromKpiHelper!=null)
					sumKpiPositionHelper(kpiHelperForPosition,fromKpiHelper);
			}
			else{
				KpiHelperForPosition kpiHelperForPosition = new KpiHelperForPosition();
				kpiHelperForPosition.setPositionId(parentIdOfSonPosition);
				positionKpiHelperMap.put(parentIdOfSonPosition, kpiHelperForPosition);
				KpiHelperForPosition fromKpiHelper = positionKpiHelperMap.get(sonPositionId);
				if(fromKpiHelper!=null){
					sumKpiPositionHelper(kpiHelperForPosition,fromKpiHelper);
				}
				List userKpiList = getUserKpiInfor(parentIdOfSonPosition);
				List userKpiHelperList = getUserModelKpiList(userKpiList, false, parentIdOfSonPosition);
				KpiHelperForPosition positionKpiHelperList = getPositionModelKpiList(userKpiHelperList, parentIdOfSonPosition, userKpiList.size());
				sumKpiPositionHelper(kpiHelperForPosition,positionKpiHelperList);
			}
		}
		return parentPositionList;
	}
	
	/**
	 * @param tokpiHelperForPosition 汇总到帮助类
	 * @param fromkpiHelperPosition  来源帮助类
	 */
	public void sumKpiPositionHelper(KpiHelperForPosition tokpiHelperForPosition,KpiHelperForPosition fromkpiHelperPosition){
		tokpiHelperForPosition.setPositionId(tokpiHelperForPosition.getPositionId());
		tokpiHelperForPosition.addSonPositionCount(fromkpiHelperPosition.getSonPositionCount());
		int integerSonPositionCount = fromkpiHelperPosition.getSonPositionCount();
		if(integerSonPositionCount==0)
			integerSonPositionCount = 1;
		BigDecimal bigDecimalPositionCount = new BigDecimal(integerSonPositionCount);
		tokpiHelperForPosition.addCaseAmount(fromkpiHelperPosition.getCaseAmount());
		tokpiHelperForPosition.addDealCount(fromkpiHelperPosition.getDealCount());//getDealCountByPercapita().multiply(bigDecimalPositionCount)
		tokpiHelperForPosition.addDealAmount(fromkpiHelperPosition.getDealAmountByPercapita().multiply(bigDecimalPositionCount));
		tokpiHelperForPosition.addUnDealCount(fromkpiHelperPosition.getUnDealCount());//.multiply(bigDecimalPositionCount)); //mod by Jenny
		tokpiHelperForPosition.addUnDealAmount(fromkpiHelperPosition.getUnDealAmount());//.multiply(bigDecimalPositionCount));
		tokpiHelperForPosition.addEffectableCount(fromkpiHelperPosition.getEffectableCountByPercapita().multiply(bigDecimalPositionCount));
		tokpiHelperForPosition.addUnEffectableCount(fromkpiHelperPosition.getUnEffectableCountByPercapita().multiply(bigDecimalPositionCount));
		tokpiHelperForPosition.addDealEffectableAmount(fromkpiHelperPosition.getDealEffectableAmountByPercapita().multiply(bigDecimalPositionCount));
		tokpiHelperForPosition.addDealNoneffectiveAmount(fromkpiHelperPosition.getDealNoneffectiveAmountByPercapita().multiply(bigDecimalPositionCount));
		
		/**
		 * 绩效信息查看页面新增字段
		 * 20100909 BY SongChaoqun
		 */
		tokpiHelperForPosition.addAccountCount(fromkpiHelperPosition.getAccountCount());
//		tokpiHelperForPosition.addAcctCount(fromkpiHelperPosition.getAccountCount());
		tokpiHelperForPosition.addCaseCount(fromkpiHelperPosition.getCaseCount());
		tokpiHelperForPosition.addDealAcctCount(fromkpiHelperPosition.getDealAcctCount());
		tokpiHelperForPosition.addDealAcctAmount(fromkpiHelperPosition.getDealAcctAmount());
//		tokpiHelperForPosition.addDealCaseAmount(fromkpiHelperPosition.getDealCaseAmount());
		//tokpiHelperForPosition.addDealAcctAmount(fromkpiHelperPosition.getDealAcctAmount());
		tokpiHelperForPosition.addNoDealAcctCount(fromkpiHelperPosition.getNoDealAcctCount());
		tokpiHelperForPosition.addNoDealAcctAmount(fromkpiHelperPosition.getNoDealAcctAmount());
		/**
		 * END
		 */
		tokpiHelperForPosition.init();
	}
	
	public List getUserModelKpiList(List list,boolean isGroup,String positionId){
		List helperList = new ArrayList(list.size());
		Map caseCountAndAmountMap = new HashMap();
		Map noDealCountAndAmountMap = new HashMap();
		Map<String,Integer> acctCountMap = new HashMap<String,Integer>();
		Map<String,Integer> noDealAcctCountMap = new HashMap<String,Integer>();
		if(!isGroup){
//			for(Iterator<String> it = lastPositionUser.keySet().iterator();it.hasNext();){
//				String key = it.next();
				HashSet userIds = lastPositionUser.get(positionId);
				if(userIds!=null&&userIds.size()>0){
					caseCountAndAmountMap = getCaseAndAmountCount(userIds,positionId);
					noDealCountAndAmountMap = getNoDealCountAndAmount(userIds,positionId);
					acctCountMap = getAcctCount(userIds, positionId);
					noDealAcctCountMap = getNoDealAcct(userIds, positionId);
				}
		}
		else{
				caseCountAndAmountMap = getCaseCountAmountGroup(positionId);
				noDealCountAndAmountMap = getCaseCountAmountGroup(positionId);
				acctCountMap = getCaseCountAmountGroup(positionId);
				caseCountAndAmountMap = getCaseCountAmountGroup(positionId);
		}
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMM");
		String month = simpleDateFormat.format(DateUtils.getBusinessDate("0001"));
		for(Iterator it = list.iterator();it.hasNext();){
			//同岗位同用户可能多个队列，因此可能多个efficiency， 用户的案件层总数，总金额，账户层总数，总金额只需统计一次
			//用户的案件层未处理总数，总金额，账户层未处理总数，总金额只需统计一次
			EfficiencyTotal efficiency = (EfficiencyTotal)it.next();
			String userId = efficiency.getUserId();
			KpiHelperForUser kpiHelperForUser;
			kpiHelperForUser=getKpiHelperForUser(helperList,userId);
			if(kpiHelperForUser==null) {
			   kpiHelperForUser= new KpiHelperForUser();
			   if(caseCountAndAmountMap.containsKey(userId)){
					Map caseCountAndAmount = (Map)caseCountAndAmountMap.get(userId);
					if(caseCountAndAmount.containsKey("caseCount"))
						kpiHelperForUser.setCaseCount((Integer)caseCountAndAmount.get("caseCount"));
					else
						kpiHelperForUser.setCaseCount(0);
					if(caseCountAndAmount.containsKey("currBalance"))
						kpiHelperForUser.setCaseAmount((BigDecimal)caseCountAndAmount.get("currBalance"));
					else
						kpiHelperForUser.setCaseAmount(BigDecimal.ZERO);
				}
				if(noDealCountAndAmountMap.containsKey(userId)){
					Map noDealCountAndAmount = (Map)noDealCountAndAmountMap.get(userId);
					if(noDealCountAndAmount.containsKey("noDealCount"))
						kpiHelperForUser.setUnDealCount((Integer)noDealCountAndAmount.get("noDealCount"));
					else
						kpiHelperForUser.setUnDealCount(0);
					if(noDealCountAndAmount.containsKey("currBalance"))
						kpiHelperForUser.setUnDealAmount((BigDecimal)noDealCountAndAmount.get("currBalance"));
					else
						kpiHelperForUser.setUnDealAmount(BigDecimal.ZERO);
				}
				kpiHelperForUser.setUserId(userId);
				kpiHelperForUser.setPositionId(efficiency.getPositionId());
				
				//账户层
				int accountCount = 0;
				if(acctCountMap.containsKey(userId))
					accountCount = acctCountMap.get(userId);
				kpiHelperForUser.setAccountCount(accountCount);
				
				int noDealAcctCount = 0;
				if(noDealAcctCountMap.containsKey(userId))
					noDealAcctCount = noDealAcctCountMap.get(userId);
				kpiHelperForUser.setNoDealAcctCount(noDealAcctCount);
				
				kpiHelperForUser.setNoDealAcctAmount(kpiHelperForUser.getUnDealAmount());
				//当月案件层信息
				Object[] object = null;
				if(userId!=null&&!"".equals(userId)){
					object = getKpiThisMonth4User(userId,efficiency.getPositionId(),month);
				}
				if(object!=null&&object.length>0){
					if(object[0]!=null)
						kpiHelperForUser.addDealAmountOfMonth((BigDecimal)object[0]);
					if(object[1]!=null)
						kpiHelperForUser.addDealCountOfMonth((Integer)object[1]);
					if(object[2]!=null)
						kpiHelperForUser.setEffectableCaseCountOfMonth((Integer)object[2]);
					if(object[3]!=null)
						kpiHelperForUser.setPayAmountOfMonth((BigDecimal)object[3]);
					if(object[4]!=null)
						kpiHelperForUser.setPayCountOfMonth((Integer)object[4]);
				}
				//当月账户层信息
				if(object!=null){
					if(object[5]!=null)
						kpiHelperForUser.setDealAcctCountOfMonth((Integer)object[5]);
					if(object[6]!=null)
						kpiHelperForUser.setDealAcctAmountOfMonth((BigDecimal)object[6]);
					if(object[7]!=null)
						kpiHelperForUser.setEffectableAcctCountOfMonth((Integer)object[7]);
					if(object[8]!=null)
						kpiHelperForUser.setPayAcctCountOfMonth((Integer)object[8]);
					if(object[9]!=null)
						kpiHelperForUser.setPayAcctAmountOfMonth((BigDecimal)object[9]);
				}
				helperList.add(kpiHelperForUser);
			}
			//已处理案件层数量金额， 总的，有效的，及无效的
			kpiHelperForUser.setDealAmount(kpiHelperForUser.getDealAmount().add(efficiency.getDealAmount()));
			kpiHelperForUser.setDealCount(kpiHelperForUser.getDealCount()+efficiency.getDealCount());
//			kpiHelperForUser.setUnDealCount(efficiency.getUnsettledCount());
//			kpiHelperForUser.setUnDealAmount(efficiency.getUnsettledAmount());
			/*
			 * 组模式需用到字段
			 */
			kpiHelperForUser.setEffectableCount(kpiHelperForUser.getEffectableCount()+efficiency.getEffectableCount());
			kpiHelperForUser.setNoneffectiveCount(kpiHelperForUser.getNoneffectiveCount()+efficiency.getNoneffectiveCount());
			kpiHelperForUser.setDealEffectableAmount(kpiHelperForUser.getDealEffectableAmount().add(efficiency.getDealEffectableAmount()));
			kpiHelperForUser.setDealNoneffectiveAmount(kpiHelperForUser.getDealNoneffectiveAmount().add(efficiency.getDealNoneffectiveAmount()));
			
			
			/**
			 * 20100909绩效信息查看新增字段
			 */
		    //已处理账户层数量，金额
			kpiHelperForUser.setDealAcctCount(kpiHelperForUser.getDealAcctCount()+efficiency.getDealAcctCount());
			kpiHelperForUser.setDealAcctAmount(kpiHelperForUser.getDealAcctAmount().add(efficiency.getDealAcctAmount()));
			

			
		}
		return helperList;
	}
	
	/**
	 * @param list
	 * @param userId
	 * @return
	 */
	public KpiHelperForUser getKpiHelperForUser(List list, String userId) {
		KpiHelperForUser kpiHelperForUser;
		for(Iterator it=list.iterator();it.hasNext();) {
			kpiHelperForUser=(KpiHelperForUser)it.next();
			if(kpiHelperForUser.getUserId().equals(userId)) {
				return kpiHelperForUser;
			}
		}
		return null;
	}
	/**
	 * 
	 * @param positionId
	 * @return
	 */
	public Map getCaseCountAmountGroup(String positionId){
		Map<String, Map> groupKpiInfo = new HashMap<String, Map>();
		String userId = positionId+"_GROUP";
		SQL sql = SQL.begin().sql("select count(*),sum(currBalance) from CaseSum where currUserId is null and currPositionId=?",positionId)
							.sql(" and updateFlag!=?","D").end();
		Object[] caseCountAmount = (Object[])HibernateTemplateEx.getInstance().findOneByHql(sql);
		Map map = new HashMap();
		map.put("caseCount", caseCountAmount[0]);
		map.put("currBalance", caseCountAmount[1]);
		groupKpiInfo.put(userId, map);
		return groupKpiInfo;
	}
	public Map getAcctCountGroup(String positionId){
		Map returnMap = new HashMap();
		SQL sql2 = SQL.begin().sql("select count(*) from Account as account where ")
		 .sql(" account.caseSum.currPositionId=?",positionId)
		.sql(" and account.updflag!=?","D").end();
		int acctCount = (Integer)HibernateTemplateEx.getInstance().findOneByHql(sql2);
		Map map2 = new HashMap();
		map2.put("acctCount", acctCount);
		returnMap.put(positionId+"_GROUP", map2);
		return returnMap;
	}
	public Map getNoDealCaseGroup(String positionId){
		Map returnMap = new HashMap();
		Date nowBussinessDate = DateUtils.getBusinessDate("0001");
		SQL sql3 = SQL.begin().sql("select count(*) as noDealCount,sum(caseSum.TOTAL_OD_AMT) as currBalance, " +
				" caseSum.curr_user_id as userId from cm_case_sum as caseSum " +
		"where caseSum.curr_user_id is null")
		    .sql(" and caseSum.UPDATE_FLAG <> ?","D")
			.sql(" and caseSum.curr_Position_Id =?",positionId)
			.sql(" and (caseSum.act_To_Work_Date<=?",nowBussinessDate)
			.sql(" or caseSum.act_to_work_date is null)").end();
		List list = JdbcTemplateEx.getInstance().find(sql3);
		if(list!=null){
			Map resultMap = (Map)list.get(0);
			Map map3 = new HashMap();
			map3.put("noDealCount", resultMap.get("noDealCount"));
			map3.put("currBalance", resultMap.get("currBalance"));
			returnMap.put(positionId+"_GROUP", map3);
		}
		return returnMap;
	}
	public Map getNoDealAcctGroup(String positionId){
		Date nowBussinessDate = DateUtils.getBusinessDate("0001");
		Map returnMap = new HashMap();
		SQL sql = SQL.begin().sql("select count(account.acctEntityId) from Account as account where ")
		  .sql(" account.caseSum.currPositionId=?",positionId).sql(" and (account.caseSum.actToWorkDate<=?",nowBussinessDate)
		  .sql(" or account.caseSum.actToWorkDate is null) and account.caseSum.currUserId is null")
		  .sql(" account.updflag!=?","D").end();
		Integer noDealAcctCount = (Integer)HibernateTemplateEx.getInstance().findOneByHql(sql);
		Map map = new HashMap();
		map.put("noDealAcctCount", noDealAcctCount);
		returnMap.put(positionId, map);
		return returnMap;
	}
	
	/**
	 * 取案件数、案件总金额
	 * @param userIds
	 * @param key
	 * @return
	 */
	public Map getCaseAndAmountCount(HashSet userIds,String key){
		Map caseCountAndAmountMap = new HashMap();
		SQL sql = SQL.begin().sql("select count(caseSum.case_id) as caseCount,sum(caseSum.TOTAL_OD_AMT) as currBalance," +
				"caseSum.curr_user_id as userId " +
				" from cm_case_sum as caseSum where " +
				"caseSum.curr_user_id ").in(userIds)
				.sql(" and caseSum.curr_Position_Id =?",key)
				.sql(" and caseSum.UPDATE_FLAG <> ?","D")
				.sql(" group by caseSum.curr_user_id").end();
		List caseCountAndAmount = JdbcTemplateEx.getInstance().find(sql);
		for(Iterator it1 = caseCountAndAmount.iterator();it1.hasNext();){
			Map map =(Map) it1.next();
			String userId = (String)map.get("userId");
			Map map1 = new HashMap (2);
			map1.put("caseCount", map.get("caseCount"));
			map1.put("currBalance", map.get("currBalance"));
			caseCountAndAmountMap.put(userId, map1);
		}
		return caseCountAndAmountMap;
	}
	/**
	 * 取账户数
	 * @param userIds 用户ID
	 * @param positionId	岗位ID
	 * @return
	 */
	public Map<String,Integer> getAcctCount(HashSet userIds,String positionId){
		Map<String,Integer> acctCountMap = new HashMap<String, Integer>();
		SQL sql = SQL.begin().sql("select count(acct_entity_id) as acctCount,curr_user_id as userId from ")
							 .sql(" (select acct_entity_id,case_id from cm_account)  account left join ")
							 .sql("(select case_id,curr_user_id ,update_flag from cm_case_sum ")
							 .sql("where curr_user_id ").in(userIds)							 
							 .sql(" and curr_position_id =?",positionId).sql(") caseSum")
							 .sql(" on (account.case_id = caseSum.case_id) where caseSum.case_id is not null ")
							 .sql(" and caseSum.UPDATE_FLAG <> ?","D")
							 .sql("group by curr_user_id").end();
		List acctCountAndAmount = JdbcTemplateEx.getInstance().find(sql);
		for(Iterator it = acctCountAndAmount.iterator();it.hasNext();){
			Map map =(Map) it.next();
			String userId = (String)map.get("userId");
			Integer acctCount = (Integer)map.get("acctCount");
			acctCountMap.put(userId, acctCount);
		}
		return acctCountMap;
	}
	/**
	 * 取未被处理案件数、案件金额
	 * @param userIds
	 * @param key
	 * @return
	 */
	public Map getNoDealCountAndAmount(HashSet userIds,String key){
		Map noDealCountAndAmountMap = new HashMap();
		Date nowBussinessDate = DateUtils.getBusinessDate("0001");
		SQL sql1 = SQL.begin().sql("select count(caseSum.case_id) as noDealCount,sum(caseSum.TOTAL_OD_AMT) as currBalance, " +
				" caseSum.curr_user_id as userId from cm_case_sum as caseSum " +
				"where caseSum.curr_user_id ").in(userIds)
				            .sql(" and caseSum.UPDATE_FLAG <> ?","D")
							.sql(" and caseSum.curr_Position_Id =?",key)
							.sql(" and (caseSum.act_To_Work_Date<=?",nowBussinessDate)
							.sql(" or caseSum.act_to_work_date is null) group by caseSum.curr_user_id").end();
		List noDealCountAndAmounts = JdbcTemplateEx.getInstance().find(sql1);

		for(Iterator it2 = noDealCountAndAmounts.iterator();it2.hasNext();){
			Map map =(Map) it2.next();
			String userId = (String)map.get("userId");
			Map map1 = new HashMap (2);
			map1.put("noDealCount", map.get("noDealCount"));
			map1.put("currBalance", map.get("currBalance"));
			noDealCountAndAmountMap.put(userId, map1);
		}
		return noDealCountAndAmountMap;
	}
	/**
	 * 取未被处理账户数、账户金额
	 * @param userIds
	 * @param key
	 */
	public Map<String,Integer> getNoDealAcct(HashSet userIds,String positionId){
		Map<String,Integer> noDealAcctCountAndMap = new HashMap<String, Integer>();
		Date nowBussinessDate = DateUtils.getBusinessDate("0001");
		SQL sql = SQL.begin().sql("select count(acct_entity_id) as acctCount,curr_user_id as userId from ")
		 .sql(" (select acct_entity_id,case_id from cm_account)  account left join ")
		 .sql("(select case_id,curr_user_id ,update_flag from cm_case_sum ")
		 .sql("where curr_user_id ").in(userIds)
		 .sql(" and curr_position_id =?",positionId)
		 .sql(" and (act_To_Work_Date<=?",nowBussinessDate)
		 .sql(" or act_to_work_date is null)")
		 .sql(") caseSum")
		 .sql(" on (account.case_id = caseSum.case_id) where caseSum.case_id is not null ")
		 .sql(" and caseSum.UPDATE_FLAG <> ?","D")
		 .sql("group by curr_user_id").end();
		List acctCountAndAmount = JdbcTemplateEx.getInstance().find(sql);
		for(Iterator it = acctCountAndAmount.iterator();it.hasNext();){
			Map map =(Map) it.next();
			String userId = (String)map.get("userId");
			noDealAcctCountAndMap.put(userId, (Integer)map.get("acctCount"));
		}
		return noDealAcctCountAndMap;
	}
	public KpiHelperForPosition getPositionModelKpiList(List userKpiList,String positionId,int sonCount){
		KpiHelperForPosition kpiHelperPosition = new KpiHelperForPosition();
		kpiHelperPosition.setSonPositionCount(sonCount);
		kpiHelperPosition.setPositionId(positionId);
		for(Iterator it = userKpiList.iterator();it.hasNext();){
			KpiHelperForUser kpiHelperForUser = (KpiHelperForUser)it.next();
			kpiHelperPosition.addCaseAmount(kpiHelperForUser.getCaseAmount());
			kpiHelperPosition.addDealCount(new BigDecimal(kpiHelperForUser.getDealCount()));
			kpiHelperPosition.addDealAmount(kpiHelperForUser.getDealAmount());
			kpiHelperPosition.addUnDealCount(new BigDecimal(kpiHelperForUser.getUnDealCount()));
			kpiHelperPosition.addUnDealAmount(kpiHelperForUser.getUnDealAmount());
			kpiHelperPosition.addEffectableCount(new BigDecimal(kpiHelperForUser.getEffectableCount()));
			kpiHelperPosition.addUnEffectableCount(new BigDecimal(kpiHelperForUser.getNoneffectiveCount()));
			kpiHelperPosition.addDealEffectableAmount(kpiHelperForUser.getDealEffectableAmount());
			kpiHelperPosition.addDealNoneffectiveAmount(kpiHelperForUser.getDealNoneffectiveAmount());
			/**
			 * 绩效信息查看页面新增字段
			 * 20100909 by SongChaoqun
			 */
			kpiHelperPosition.addAccountCount(kpiHelperForUser.getAccountCount());
			kpiHelperPosition.addCaseCount(kpiHelperForUser.getCaseCount());
			kpiHelperPosition.addDealAcctCount(kpiHelperForUser.getDealAcctCount());
			kpiHelperPosition.addDealAcctAmount(kpiHelperForUser.getDealAcctAmount());
//			kpiHelperPosition.addDealCaseAmount(kpiHelperForUser.getDealAmount());
			//kpiHelperPosition.addDealAcctAmount(kpiHelperForUser.getDealAcctAmount());
			kpiHelperPosition.addNoDealAcctCount(kpiHelperForUser.getNoDealAcctCount());
			kpiHelperPosition.addNoDealAcctAmount(kpiHelperForUser.getNoDealAcctAmount());
			/**
			 * end
			 */
		}
		kpiHelperPosition.init();
		return kpiHelperPosition;
	}

	public void getPropertyNames(String kpiModel) {
		if(propertyNames==null)
			propertyNames = new ArrayList();
		else
			propertyNames.clear();
		String name = META_POSITION;
		if("USER".equals(kpiModel)){
			name = META_USER;
		}
		String path = "/resource/MetaData/" + name + "new.xml";
		Element node = Dom4jUtils.loadFromClassPath(path);
		Element fields = node.element("fields");
		List children = fields.elements();
		for(Iterator it = children.iterator();it.hasNext();){
			Element field = (Element) it.next();
			String propertyName = field.attributeValue("name");
			propertyNames.add(propertyName);
		}
	}

	private Object[] getKpiThisMonth4User(String userId,String positionId,String month) {
		SQL sql = SQL.begin().sql("select sum(dealAmount),sum(dealCount)," +
				"sum(effectableCount),sum(payAmount),sum(payCount)" )
				.sql(" ,sum(dealAcctCount), sum(dealAcctAmount), sum(effectableAcctCount) ,sum(payAcctCount)")
				.sql(" ,sum(payAcctAmount)")
				.sql(" from EfficiencyTotal" +
				" where periodSign=?",month).end();
		if(userId==null){
			sql = sql.extend().sql(" and userId is null and positionId = ?",positionId).end();
		}
		else{
			sql = sql.extend().sql(" and positionId = ?",positionId).sql(" and userId=?",userId).end();
		}
		Object[] object = (Object[])HibernateTemplateEx.getInstance().findOneByHql(sql);
		return object;
	}

	private List getUserKpiInfor(String positionId){
		SQL sql = SQL.begin().sql("from EfficiencyTotal as et where et.positionId=?",positionId).sql(" and et.userId is not null and " +
				"et.userId!='' and et.statDate = ?",DateUtils.getBusinessDate("0001")).end();
		List<EfficiencyTotal> list = HibernateTemplateEx.getInstance().findByHQL(sql);
		SQL sql2 = SQL.begin().sql("select up.user.userId from UserPosition as up where up.position.positionId = ?",positionId).end();
		List list2 = HibernateTemplateEx.getInstance().findByHQL(sql2);
		for(Iterator it = list.iterator();it.hasNext();){
			EfficiencyTotal efficiencyTotal = (EfficiencyTotal)it.next();
			if(lastPositionUser.containsKey(efficiencyTotal.getPositionId())){
				HashSet set = lastPositionUser.get(efficiencyTotal.getPositionId());
				if(efficiencyTotal.getUserId()==null||"".equals(efficiencyTotal.getUserId().trim()))
					continue;
				set.add(efficiencyTotal.getUserId());
			}
			else{
				HashSet set = new HashSet();
				set.add(efficiencyTotal.getUserId());
				lastPositionUser.put(efficiencyTotal.getPositionId(), set);
			}
			list2.remove(efficiencyTotal.getUserId());
		}
		for(Iterator it = list2.iterator();it.hasNext();){
			String userId = (String)it.next();
			
			EfficiencyTotal efficiencyTotal = new EfficiencyTotal();
			efficiencyTotal.setUserId(userId);
			efficiencyTotal.setPositionId(positionId);
			list.add(efficiencyTotal);
			if(lastPositionUser.containsKey(efficiencyTotal.getPositionId())){
				HashSet set = lastPositionUser.get(efficiencyTotal.getPositionId());
				if(efficiencyTotal.getUserId()==null||"".equals(efficiencyTotal.getUserId().trim()))
					continue;
				set.add(efficiencyTotal.getUserId());
			}
			else{
				HashSet set = new HashSet();
				set.add(efficiencyTotal.getUserId());
				lastPositionUser.put(efficiencyTotal.getPositionId(), set);
			}
		}
		return list;
	}
	
	private EfficiencyTotal getKpiInfor4Group(String positionId) {
		SQL sql = SQL.begin().sql("from EfficiencyTotal as et where et.positionId=?",positionId).sql(" and (et.userId is null or " +
		"et.userId='') ").end();
		EfficiencyTotal efficiencyTotal = (EfficiencyTotal)HibernateTemplateEx.getInstance().findOneByHql(sql);
		return efficiencyTotal;
	}
	
	private SQL getSonPositionSQL(List positionIds){
		SQL sql = SQL.begin().sql("select position.positionId,position.parentPosition.positionId" +
				" from Position as position where position.parentPosition.positionId ")
		.in(positionIds).end();
		return sql;
	}
	
	/**
	 * 通过参数岗位ID查找其实体
	 * @param positionId
	 * @return
	 */
	public Position getPosition(String positionId){
		Position position = (Position)EntityManager.get(Position.class, positionId);
		return position;
	}


	public void clear(){
		if(positionAndParentIdMap!=null&&positionAndParentIdMap.size()>0)
			positionAndParentIdMap.clear();
		if(lastSonpositionKpiHelperMap!=null&&lastSonpositionKpiHelperMap.size()>0)
			lastSonpositionKpiHelperMap.clear();
		if(propertyNames!=null&&propertyNames.size()>0)
			propertyNames.clear();
		if(lastSonPositionIds!=null&&lastSonPositionIds.size()>0)
			lastSonPositionIds.clear();
		if(positionKpiHelperMap!=null&&positionKpiHelperMap.size()>0){
			positionKpiHelperMap.clear();
		}
		if(lastPositionUser!=null&&lastPositionUser.size()>0){
			lastPositionUser.clear();
		}
		if(selfUserKpiList!=null&&selfUserKpiList.size()>0)
			selfUserKpiList.clear();
		kpiModel = "GROUP";
	}
	
	public String getKpiModel() {
		return kpiModel;
	}

	public List getPropertyNames() {
		return propertyNames;
	}
	public String getLastPositionNoUser() {
		return lastPositionNoUser;
	}
	public void setLastPositionNoUser(String lastPositionNoUser) {
		this.lastPositionNoUser = lastPositionNoUser;
	}
	public List getSelfUserKpiList() {
		return selfUserKpiList;
	}

	public boolean isGroupChangeToUser() {
		return GroupChangeToUser;
	}

	public void setGroupChangeToUser(boolean groupChangeToUser) {
		GroupChangeToUser = groupChangeToUser;
	}



}
