package net.atos.wcs.agent;

import net.atos.wcs.agent.command.LitigationCommand;
import net.atos.wcs.agent.command.OutsourceCommand;


public class AgentCommandBuilder {
	
	public static IAgentCommand newCommand(String type){
		IAgentCommand command = null;
		if(type.equals(AgentHelper.ASSIGN_OUTSOURCE))
			command = new OutsourceCommand();
		else if(type.equals(AgentHelper.ASSIGN_LITIGA))
			command = new LitigationCommand();
		return command;
	}
	
}
