package workbench.functions.message.web;

import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import workbench.core.services.EntityManager;
import workbench.core.web.WebContext;
import workbench.entities.constants.CaseConstants;
import workbench.entities.generated.Message;
import workbench.entities.generated.Position;
import workbench.entities.generated.User;
import workbench.functions.message.MessageManager;
import workbench.utils.DateUtils;

/**
 * 
 * @author Tao Rong
 *
 */

public class PublishMessageWebAction extends WebContext {
	//static MessageManager messageManager;
	//PositionService ps = (PositionService) getBean("positionService");
	/*public MessageManager getMessageManager()
	 {
	 if(messageManager==null)
	 messageManager=(MessageManager)BeanLoader.getBean(MessageManager.class);
	 return messageManager;
	 }*/
	public Object actPublishMessage() {
		//checkAuth();
		saveMessage();
		setParams();
		setTransientVar("result", "success");
		return success();
	}

	public void setParams() {
		String userId = getUserId();
		Set availablePositions = getManagedPositions(userId);
		Set users = getManagedUsers(availablePositions);
		setTransientVar("positions", availablePositions);
		setTransientVar("users", users);
	}

	public Object actPrePublishMessage() {
		setParams();
		return success();
		//return forward("/base/general/message/PublishMessage.jsp");
	}

	/*
	 public ActionForward execute(ActionMapping mapping, ActionForm form,
	 HttpServletRequest request, HttpServletResponse response)
	 throws Exception
	 {
	 checkAuth((request));
	 String operation = request.getParameter("operation");
	 
	 if("save".equals(operation))
	 {
	 saveMessage(request);
	 return new ActionForward("/WEB-INF/jsp/struts/default/Success.jsp");
	 }
	 String userId = getUserId(request);
	 Set availablePositions = getManagedPositions(userId);
	 Set users = getManagedUsers(availablePositions);
	 request.setAttribute("positions",availablePositions);
	 request.setAttribute("users",users);
	 return new ActionForward("/WEB-INF/jsp/struts/default/PublishMessage.jsp");
	 }
	 */
	//TODO just test
	/*
	 * Get the positions for whom the message will send to.
	 * @param userId, current user
	 * @return
	 * */
	private Set getManagedPositions(String userId) {
		User user = (User) EntityManager.get(User.class, userId);
		Set positionSet = user.getPositions();
		Set allPositionSet = new HashSet();

		Iterator it = positionSet.iterator();
		while (it.hasNext()) {
			Position position = (Position) it.next();
			allPositionSet.add(position);
			addPositions(allPositionSet, position);
		}

		return allPositionSet;
	}

	/*
	 * recursive get the position and all it's children position list
	 * @param set to store the positon, parent position.
	 * @return
	 * */
	private void addPositions(Set set, Position position) {
		Iterator iter = position.getChildrenPositions().iterator();
		
		while (iter.hasNext()) {
			Position childPosition = (Position) iter.next();

			if (!childPosition.getPositionId().equals(
					childPosition.getParentPosition().getPositionId())) {
				set.add(childPosition);
				addPositions(set, childPosition);
			}
		}
	}

	private Set getManagedUsers(Collection positions) {
		Set users = new HashSet();
		for (Iterator it = positions.iterator(); it.hasNext();) {
			Position p = (Position) it.next();
			users.addAll(p.getUsers());
		}
		return users;
	}

	//modified by likun
	private void saveMessage() {
		// TODO Auto-generated method stub
		String title = request("title").stripedStringValue();
		String body = request("body").stripedStringValue();
		String consumerType = request("consumerType").stripedStringValue();
		String[] receiverIds = new String[0];
		
		if (consumerType.equals(CaseConstants.TYPE_TO_POSITION)){
			String[] selectedPositionIds = request("positions").stringArrayValue();
			Set selectedPositions = new HashSet();
			for(String positionId: selectedPositionIds){
				Position position = (Position) EntityManager.get(Position.class, positionId);
				selectedPositions.add(position);
			}
			Set users = getManagedUsers(selectedPositions);
			String[]userIds = new String[users.size()];
			int i=0;
			for(Object u: users){
				userIds[i++]=((User)u).getUserId();
			}
			
			receiverIds = userIds;
			
		}
		else
			receiverIds = request("users").stringArrayValue();
		
		Set<String> uniqueReceiverIds = new HashSet<String>();
		for(String receiverId : receiverIds)
			uniqueReceiverIds.add(receiverId);

		String senderId = getUserId();
		
		Message m = new Message();
		m.setMessageTitle(title);
		m.setMessageBody(body);
		m.setCreateTime(DateUtils.getSysTimestamp());
		
		MessageManager.getInstance().insertMessage(senderId, uniqueReceiverIds,m);
		
	}

}
