package workbench.entities.constants;

import java.util.Properties;

import workbench.exceptions.global.exceptions.Exceptions;
import workbench.utils.PropertiesFileUtil;

/**
 * @author Canonical <canonical.cqh@gmail.com>
 * @since 2006-3-7
 */
public  class WfConstantsImpl implements WfConstants{
	/**
	 * 从配置文件中获取工作流的案件状态、任务状态、任务category定义、行动类型定义
	 * @param name
	 * @return
	 */
	
	private static String filename="workflowConfig.properties";
	private static Properties props;
	private static WfConstantsImpl _instance=null;
	
    public  String value(String name){
    	String value=props.getProperty(name);
     
       if(value==null)
    	   {
    	       
//    	       GenericBean g=new GenericBean(this);
//    	       //value=(String)g.getPropertyValue(name);
//    	       Set vSet=g.getConstants().getValuesForProperty(name);
//    	       value=vSet.toArray()[0].toString();
    	       value=name;
    	       
    	       props.put(name,value);
    	   }
        return value.trim();
    }
	private String getFilename(){
		return filename;
	}
	private void initProp(){
		try{
		  props=PropertiesFileUtil.loadProperties(getFilename(),5);
		}catch(Exception e){
			throw Exceptions.source(e);
		}
	}
	public WfConstantsImpl(){
		initProp();
	}
    public static String getProperty(String name){
    	return props.getProperty(name);
    }
    public static WfConstantsImpl getInstance(){
    	if(_instance==null){
    		 _instance=new WfConstantsImpl();
    	}
    	return _instance;
    }
    
     
     
     public String[] getActTaskStatusLst(){
    	String list=value(ACTIVE_TASK_STATUS_LIST);
    	return list.split(",");

     }
     public String[] getCldTaskStatusLst(){
     	String list=value(CLOSED_TASK_STATUS_LIST);
     	return list.split(",");

      }
     public String[] getActTaskStatusGen(){
     	String list=value(ACTIVE_TASK_STATUS_GEN);
     	return list.split(",");

      }
     public String getPendingTaskStatus(){
    	 return value(STATUS_ID_TASK_PENDING);
     }
     public String getUnsignTaskStatus(){
    	 return value(STATUS_ID_TASK_UNASSIGN);
     }
     
     public String getSignTaskStatus(){
    	 return value(STATUS_ID_TASK_ASSIGN);
     }
     public String getSatisfyTaskStatus(){
    	 return value(STATUS_ID_TASK_SATISFY);
     }
     public String getStatusMonitor(){
    	 return value(STATUS_ID_TASK_MONITORING);
     }
     public String getActionTypeCustom(){
    	 return value(ACTION_TYPE_ID_CUSTOM_ACTION);
     }
     public String getActionTypeAutoImport(){
    	 return value(ACTION_TYPE_ID_AUTO_IMPORT);
     }
     public String getSMSActTypeId(){
    	 return value(ACTION_TYPE_ID_SMS);
     }
     public String getLetterActTypeId(){
    	 return value(ACTION_TYPE_ID_LETTER);
     }
     public String getMailActTypeId(){
    	 return value(ACTION_TYPE_ID_MAIL);
     }
     public String getActFinishTrue(){
    	 return value(ACTION_FINISH_FLAG_TRUE);
     }
     public String getActFinishFalse(){
    	 return value(ACTION_FINISH_FLAG_FALSE);
     }
     public String getActFinishCancel(){
    	 return value(ACTION_FINISH_FLAG_CANCEL);
     }
     public String getCaseExpActTypeId(){
    	 return value(ACTION_TYPE_ID_CASE_EXPORT);
     }
     public String getActionTypeApply(){
    	 return value(ACTION_TYPE_ID_APPLY);
     }
     public String getActionTypeApprove(){
    	 return value(ACTION_TYPE_ID_APPROVE);
     }
     public String getActionTypeReject(){
    	 return value(ACTION_TYPE_ID_REJECT);
     }
     
     
      public String getAsgnStrgyCountAmountBne(){
    	  return value(ASSIGN_STRATEGY_COUNT_AMOUNT_BALANCE);
      }
      public String getAsgnStrgyAmountCountBne(){
    	  return value(ASSIGN_STRATEGY_AMOUNT_COUNT_BALANCE);
      }
      public String getAsgnStrgyProportn(){
    	  return value(ASSIGN_STRATEGY_PROPORTION);
      }
      public String getAsgnStrgyCountBne(){
    	  return value(ASSIGN_STRATEGY_COUNT_BALANCE); 
      }
      public String getAsgnMethodGroup(){
    	  return value(ASSIGN_METHOD_GROUP);
      }
      public String getAsgnMethodUser(){
    	  return value(ASSIGN_METHOD_USER);
      }
      public String getSystemUser(){
    	  return value(SYSTEM_DEFAULT_USER);
      }
      public String getTaskTypeApprove(){
    	  return value(TASK_TYPE_CASE_APPROVE);
      }
      public String getWFName(){
    	  return value(WF_NAME);
      }
      public String getDistributionMethodSystem(){
    	  return value(DISTRIBUTION_METHOD_SYSTEM);
      }
      public String getTaskCategoryInit(){
    	  return value(TASK_CATEGORY_INIT_TASK);
      }
      public String getTaskCategoryCaseApprove(){
    	  return value(TASK_CATEGORY_CASE_APPROVE);
      }
      public String getActTypeNote(){
    	  return value(ACTION_TYPE_ID_NOTE);
      }
      public String getActTypeReqReassign(){
    	  return value(ACTION_TYPE_ID_REQUEST_REASSIGN);
      }
      public String getActTypeReqTransmit(){
    	  return value(ACTION_TYPE_ID_REQUEST_TRANSMIT);
      }
      public String getActTypeBatInGroupReassign(){
    	  return value(ACTION_TYPE_ID_IN_GROUP_BATCH_REASSGIN);
      }
      public String getActTypeBatBetweenGroupReassign(){
    	  return value(ACTION_TYPE_ID_BETWEEN_GROUP_BATCH_REASSGIN);
      }
      
      public String getValueByName(String name){
    	  return value(name);
      }
      public String getStatusIdCaseOpen(){
    	  return value(STATUS_ID_CASE_OPEN);
      }
      public String getActTypeAutoMail(){
    	  return value(ACTION_TYPE_ID_AUTO_MAIL);
      }
      public String getActTypeAutoSMS(){
    	  return value(ACTION_TYPE_ID_AUTO_SMS);
      }
      public String getActTypeAutoLetter(){
    	  return value(ACTION_TYPE_ID_AUTO_LETTER);
      }
      public String getStatusIdTaskApprove(){
    	  return value(STATUS_ID_TASK_OPER_APPROVE);
      }
      public String getStatusIdTaskAssign(){
    	  return value(STATUS_ID_TASK_ASSIGN);
      }
      public String getActTypeCustomizeField(){
    	  return value(ACTION_TYPE_ID_CUSTOMIZEFIELD);
      }
      public String getActTypeTriggerTransmit(){
    	  return value(ACTION_TYPE_ID_TRIGGER_TRANSMIT);
      }
      public String getActTypeCustInfoChange(){
    	  return value(ACTION_TYPE_ID_CUSTINFO_CHANGE);
      }
      public String getTaskCategoryHangCase(){
    	  return value(TASK_CATEGORY_HANG_COLLECTION);
      }
      
      //2010-6-23 add
      public String getTaskCategoryChefCase(){
    	  return value(TASK_CATEGORY_CHEF_COLLECTION);
      }
      
      public String getActTypeCloseCase(){
    	 return value(ACTION_TYPE_ID_CLOSE_SATISFY_ACTION);
      }
      public String getActTypePtpFinish(){
    	  return value(ACTION_TYPE_ID_PTP_FINISHED);
      }
      
      public String getTaskCategoryEndCollection(){
    	  return value(TASK_CATEGORY_END_COLLECTION);
      }
      public String getTaskTypeSatisfy(){
    	  return value(TASK_TYPE_CASE_SATISFY);
      }
      public String getDefaultCaseTypeId(){
    	  return value(DEFAULT_CASE_TYPE_ID);
      }
      public String getDefaultTaskTypeId(){
    	  return value(DEFAULT_TASK_TYPE_ID);
      }
      
      public String getAgentDefaultTaskTypeId(){
    	  return value(DEFAULT_AGENT_TASK_TYPE_ID);
      }
      public String getDefaultPositionId(){
    	  return value(DEFAULT_POSITION_ID);
      }
      public String getDefaultUserId(){
    	  return value(DEFAULT_USER_ID);
      }
      public String getStatusIdCaseSatisfy(){
    	  return value(STATUS_ID_CASE_CLOSE);
      }
      
      // GDB METHOD FOR AGENT MODEL
      public String getAgentCategory() {
    	  return value(TASK_CATEGORY_AGENT);
      }
      
      /**
     * @return 暂不外包队列ID
     */
    public String getAgentHangTaskTYpeId() {
    	  return value(AG_HANGTMP);
      }
  
    /**
     * @return 终止外包ActionTypeId
     */
    public String getTerminateOutSourcing () {
    	return value(ACTION_TERMINATE_AGENT);
    }
    
    /**
     * @return 申请外包ActionTypeId
     */
    public String getAgentingApplyActionTypeId() {
    	return value(ACTION_TYPE_ID_AGENTING_REQUEST);
    }
}
