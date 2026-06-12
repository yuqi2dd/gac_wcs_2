package workbench.functions.channel.services;



public class ChannelTemplateKey {
			
	    	private String caseTypeId;
	    	
			private String channelType;
			
			private String templateId;

			
			public ChannelTemplateKey(String caseTypeId,String templateId,String channelType) {
				
				this.caseTypeId=caseTypeId;
				this.channelType=channelType;
				this.templateId=templateId;
			}

			
			
			public String getCaseTypeId() {
				return caseTypeId;
			}



			public void setCaseTypeId(String caseTypeId) {
				this.caseTypeId = caseTypeId;
			}



			public String getChannelType() {
				return channelType;
			}



			public void setChannelType(String channelType) {
				this.channelType = channelType;
			}



			public String getTemplateId() {
				return templateId;
			}



			public void setTemplateId(String templateId) {
				this.templateId = templateId;
			}



			public boolean equals(Object anObject) {
				try {
					ChannelTemplateKey key = (ChannelTemplateKey) anObject;
					return key.getTemplateId().equals(this.templateId) && key.getChannelType().equals(this.channelType)&&key.getCaseTypeId().equals(this.caseTypeId);
				} catch (Exception e) {
					e.printStackTrace();
					return false;
				}
			}
			
		    public int hashCode() {
		    	return this.templateId.hashCode();
		    }



		
	
}
