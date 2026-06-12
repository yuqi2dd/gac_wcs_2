package net.atos.wcs.entity.address;

public class CustomerWCSAddress implements java.io.Serializable{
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
		//地址类型
		private String addressType;
		//地址类型编号
		private String addressTypeCde;
		//地址序号
		private String addressSeq;
		//省份编号
		private String stateCde;
		//省份
		private String stateDsc;
		//城市编号
		private String cityCde;
		//城市名称
		private String cityDsc;
		
		//详细地址
		private String addressDetail;
		//数据来源如来自CMS或者WCS
		private String msgSource;
		//同步状态
		private String status;
		//邮政编码
		private String postCode;
		//电话号码是否有效
		private String validateInfo;
		//备注信息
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
		public String getAddressType() {
			return addressType;
		}
		public void setAddressType(String addressType) {
			this.addressType = addressType;
		}
		public String getAddressDetail() {
			return addressDetail;
		}
		public void setAddressDetail(String addressDetail) {
			this.addressDetail = addressDetail;
		}
		public String getMsgSource() {
			return msgSource;
		}
		public void setMsgSource(String msgSource) {
			this.msgSource = msgSource;
		}
		public String getPostCode() {
			return postCode;
		}
		public void setPostCode(String postCode) {
			this.postCode = postCode;
		}
		public String getValidateInfo() {
			return validateInfo;
		}
		public void setValidateInfo(String validateInfo) {
			this.validateInfo = validateInfo;
		}
		public String getAddressTypeCde() {
			return addressTypeCde;
		}
		public void setAddressTypeCde(String addressTypeCde) {
			this.addressTypeCde = addressTypeCde;
		}
		public String getAddressSeq() {
			return addressSeq;
		}
		public void setAddressSeq(String addressSeq) {
			this.addressSeq = addressSeq;
		}
		public String getStateCde() {
			return stateCde;
		}
		public void setStateCde(String stateCde) {
			this.stateCde = stateCde;
		}
		public String getStateDsc() {
			return stateDsc;
		}
		public void setStateDsc(String stateDsc) {
			this.stateDsc = stateDsc;
		}
		public String getCityCde() {
			return cityCde;
		}
		public void setCityCde(String cityCde) {
			this.cityCde = cityCde;
		}
		public String getCityDsc() {
			return cityDsc;
		}
		public void setCityDsc(String cityDsc) {
			this.cityDsc = cityDsc;
		}
		public String getId() {
			return id;
		}
		public void setId(String id) {
			this.id = id;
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
