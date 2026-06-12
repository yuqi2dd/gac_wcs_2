package net.atos.wcs.entity.email;

public class CustomerWCSEmail implements java.io.Serializable{
	// Fields
			private String id;
			//合同ID
			private String contractId;
			//客户ID
			private String bpId;
			//客户姓名、
			private String bpName;
			//客户角色
			private String bpRole;
			//客户角色编号
			private String bpRoleCde;
			//email地址
			private String emailDetail;
			//email地址类型
			private String emailTypeCde;
			//email序号
			private String emailSeq;
			//数据来源如来自CMS或者WCS
			private String msgSource;
			//是否有效
			private String validateInfo;
			//同步状态
			private String status;
			//备注
			private String comment;
			public String getContractId() {
				return contractId;
			}
			public void setContractId(String contractId) {
				this.contractId = contractId;
			}
			public String getBpId() {
				return bpId;
			}
			public void setBpId(String bpId) {
				this.bpId = bpId;
			}
			public String getBpName() {
				return bpName;
			}
			public void setBpName(String bpName) {
				this.bpName = bpName;
			}
			public String getBpRole() {
				return bpRole;
			}
			public void setBpRole(String bpRole) {
				this.bpRole = bpRole;
			}
			public String getBpRoleCde() {
				return bpRoleCde;
			}
			public void setBpRoleCde(String bpRoleCde) {
				this.bpRoleCde = bpRoleCde;
			}
			
			public String getEmailDetail() {
				return emailDetail;
			}
			public void setEmailDetail(String emailDetail) {
				this.emailDetail = emailDetail;
			}
			public String getMsgSource() {
				return msgSource;
			}
			public void setMsgSource(String msgSource) {
				this.msgSource = msgSource;
			}
			public String getValidateInfo() {
				return validateInfo;
			}
			public void setValidateInfo(String validateInfo) {
				this.validateInfo = validateInfo;
			}
			public String getEmailSeq() {
				return emailSeq;
			}
			public void setEmailSeq(String emailSeq) {
				this.emailSeq = emailSeq;
			}
			public String getId() {
				return id;
			}
			public void setId(String id) {
				this.id = id;
			}
			public String getEmailTypeCde() {
				return emailTypeCde;
			}
			public void setEmailTypeCde(String emailTypeCde) {
				this.emailTypeCde = emailTypeCde;
			}
			public String getStatus() {
				return status;
			}
			public void setStatus(String status) {
				this.status = status;
			}
			public String getComment() {
				return comment;
			}
			public void setComment(String comment) {
				this.comment = comment;
			}
			
		
			
			
			
}
