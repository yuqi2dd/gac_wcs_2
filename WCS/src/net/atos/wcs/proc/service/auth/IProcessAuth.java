package net.atos.wcs.proc.service.auth;

import java.util.List;
import java.util.Map;

import net.atos.wcs.entity.proc.NodeDef;

public interface IProcessAuth {
	/**
	 * 
	 * @param node
	 * @param historicalUser key: nodeDefKey, value: userId
	 * @return
	 */
	List getAuthList(NodeDef node, String procInstId, String currentUser);
}
