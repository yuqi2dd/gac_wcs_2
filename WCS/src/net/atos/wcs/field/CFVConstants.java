package net.atos.wcs.field;

public class CFVConstants {
	public final static String YES = "Y";
	public final static String NO = "N";
	public final static String DONT_KNOW = "D";//无法得知we don't know
	public final static String NO_GUARANTOR="NG";//无担保人
	
	/*电话验证效果常量*/
	public final static String PHONE_VERIFY_RSLT_1 = "1";//拨打证实电话号码正确Verified and correct
	public final static String PHONE_VERIFY_RSLT_2 = "2";//拨打证实电话号码不正确Verified and not correct
	public final static String PHONE_VERIFY_RSLT_3 = "3";//拨打电话不接don't answer
	public final static String PHONE_VERIFY_RSLT_4 = "4";//电话被设置拒接phone is set to reject
	public final static String PHONE_VERIFY_RSLT_5 = "5";//未拨打电话No verified
	public final static String PHONE_VERIFY_RSLT_6 = "6";//没有电话号码no phone number
	public final static String PHONE_VERIFY_RSLT_7 = "7";//无共申人no Co-borrower
	public final static String PHONE_VERIFY_RSLT_8 = "8";//无担保人no guarantor
	
	/*地址验证效果常量*/
	public final static String ADDR_VERIFY_RSLT_1 = "1";//确认地址真实有效confirm address valid
	public final static String ADDR_VERIFY_RSLT_2 = "2";//地址虚假fake address
	public final static String ADDR_VERIFY_RSLT_3 = "3";//地址填写不详细address fuzzy
	public final static String ADDR_VERIFY_RSLT_4 = "4";//地址失效address invalid
	public final static String ADDR_VERIFY_RSLT_5 = "5";//不确定地址真实性uncertain address true
	public final static String ADDR_VERIFY_RSLT_6 = "6";// 已离职leave office
	public final static String ADDR_VERIFY_RSLT_7 = "7";//公司已倒闭company closed
	public final static String ADDR_VERIFY_RSLT_8 = "8";//无共申人no Co-borrower
	public final static String ADDR_VERIFY_RSLT_9 = "9";//无担保人no guarantor
	
	/*地址居住状态*/
	public final static String LIVING_ADDR_1 = "1";//住在此地customer living there
	public final static String LIVING_ADDR_2 = "2";//不住此地customer don't live there
	public final static String LIVING_ADDR_3 = "3";//住在新地址new address
	public final static String LIVING_ADDR_4 = "4";//无法确认not sure
	
	/*会见情况*/
	public final static String MEETING_STATUS_1 = "1";//见到借款人 Meet borrower
	public final static String MEETING_STATUS_2 = "2";//见到所有合同当事人Meet all the parties
	public final static String MEETING_STATUS_3 = "3";//无法见到任何人Can not meet anybody
	public final static String MEETING_STATUS_4 = "4";//见到借款人父母及家人Meet borrower's parents and family members
	public final static String MEETING_STATUS_5 = "5";//见到借款人的同事朋友及邻居 Meet borrower's colleague and friends and neighbour
	public final static String MEETING_STATUS_6 = "6";//见到共申人 Meet the co-applicant
	public final static String MEETING_STATUS_7 = "7";//见到担保人 Meet the guarantor
	
	/*婚姻状况*/
	public final static String MARITAL_STATUS_1 = "1";//已婚married
	public final static String MARITAL_STATUS_2 = "2";//未婚signle
	public final static String MARITAL_STATUS_3 = "3";//已离异divorced
	public final static String MARITAL_STATUS_4 = "4";//丧偶widow
	
	/*客户状态*/
	public final static String CUSTOMER_STATUS_1 = "1";//无异常remain normal
	public final static String CUSTOMER_STATUS_2 = "2";//失联lost
	public final static String CUSTOMER_STATUS_3 = "3";//涉案involved in the case
	public final static String CUSTOMER_STATUS_4 = "4";//逃跑run away
	public final static String CUSTOMER_STATUS_5 = "5";//死亡die
	public final static String CUSTOMER_STATUS_6 = "6";//其他others
	
	/*住房状况*/
	public final static String HOUSING_STATUS_1 = "1";//自有房（无贷款）full payed house
	public final static String HOUSING_STATUS_2 = "2";//按揭自有房mortgage house
	public final static String HOUSING_STATUS_3 = "3";//租房rent
	public final static String HOUSING_STATUS_4 = "4";//住父母家parents house
	public final static String HOUSING_STATUS_5 = "5";//自建房self-constructed
	public final static String HOUSING_STATUS_6 = "6";//其他Others
	
	/*客户类型*/
	public final static String CUSTOMER_TYPE_1 = "1";//客户customer
	public final static String CUSTOMER_TYPE_2 = "2";//担保人garuantor
	public final static String CUSTOMER_TYPE_3 = "3";//共申人co-applicant
	public final static String CUSTOMER_TYPE_4 = "4";//父母parents
	public final static String CUSTOMER_TYPE_5 = "5";//其他others
	
	/*车子状况*/
	public final static String CAR_STATUS_1 = "1";//无异常 remain normal
	public final static String CAR_STATUS_2 = "2";//保险事故 insurance accident
	public final static String CAR_STATUS_3 = "3";//第三方控制 controlled by third-party
	public final static String CAR_STATUS_4 = "4";//失踪 lost
	public final static String CAR_STATUS_5 = "5";//代购 Straw Buyer
	
	/*车子评估分数， 1-3分， 1分最佳*/
	public final static String CAR_EVAL_MARK_1 = "1";//1
	public final static String CAR_EVAL_MARK_2 = "2";//2
	public final static String CAR_EVAL_MARK_3 = "3";//3
	
	/*没还款(逾期)原因*/
	public final static String REASON_NOT_PAY_1 = "1";//欺诈 fraud
	public final static String REASON_NOT_PAY_2 = "2";//现金流问题 cash-flow issues
	public final static String REASON_NOT_PAY_3 = "3";//车被第三方控制 Car Controlled by a third party
	public final static String REASON_NOT_PAY_4 = "4";//涉案 Involved in the case
	public final static String REASON_NOT_PAY_5 = "5";//欠高利贷 Owe the usury
	public final static String REASON_NOT_PAY_6 = "6";//忘记还款 Forget to pay
	public final static String REASON_NOT_PAY_7 = "7";//车辆质量问题Car quality problem
	public final static String REASON_NOT_PAY_8 = "8";//客户失联customer lost
	public final static String REASON_NOT_PAY_9 = "9";//车辆事故 Car accident
	public final static String REASON_NOT_PAY_10 = "10";//其他 Others
	
	/*欺诈类型*/
	public final static String FRAUD_TYPE_1 = "1";//身份盗用 ID fraud
	public final static String FRAUD_TYPE_2 = "2";//虚假交易 Fake transaction
	public final static String FRAUD_TYPE_3 = "3";//抵押欺诈 Mortgage fraud
	public final static String FRAUD_TYPE_4 = "4";//虚假抵押 Fake green book
	public final static String FRAUD_TYPE_5 = "5";//虚假签名 Fake signature
	public final static String FRAUD_TYPE_6 = "6";//欺诈购买意图 Fraud purpose
	public final static String FRAUD_TYPE_7 = "7";//代购 Straw Buyer
	public final static String FRAUD_TYPE_8 = "8";//虚假证明材料 Fake document
	public final static String FRAUD_TYPE_9 = "9";//其他 Others
	
	/*欺诈的主体*/
	public final static String FRAUD_OBJ_0 = "0";//无
	public final static String FRAUD_OBJ_1 = "1";//客户 Customer
	public final static String FRAUD_OBJ_2 = "2";//经销商 Dealer
	public final static String FRAUD_OBJ_3 = "3";//FA FC
	public final static String FRAUD_OBJ_4 = "4";//销售人员 Saler
	public final static String FRAUD_OBJ_5 = "5";//第三方中介 Third-party agency
	
	/*对客户未来还款信心程度 1--3, 1最高*/
	public final static String CONFIDENCE_LVL_1 = "1";//1
	public final static String CONFIDENCE_LVL_2 = "2";//2
	public final static String CONFIDENCE_LVL_3 = "3";//3
	
	/*案件紧急程度*/
	public final static String EMERGENCY_LVL_1 = "1";//极高very high
	public final static String EMERGENCY_LVL_2 = "2";//高high
	public final static String EMERGENCY_LVL_3 = "3";//中middle
	public final static String EMERGENCY_LVL_4 = "4";//低low
	
	/*家访地址类型*/
	public final static String VISIT_ADDR_TYPE_1 = "1";//申请人家庭住址
	public final static String VISIT_ADDR_TYPE_2 = "2";//申请人工作单位
	public final static String VISIT_ADDR_TYPE_3 = "3";//共申人家庭住址
	public final static String VISIT_ADDR_TYPE_4 = "4";//共申人工作单位
	public final static String VISIT_ADDR_TYPE_5 = "5";//担保人家庭住址
	public final static String VISIT_ADDR_TYPE_6 = "6";//担保人工作单位
	public final static String VISIT_ADDR_TYPE_7 = "7";//申请人父母家庭住址
	public final static String VISIT_ADDR_TYPE_8 = "8";//申请人父母工作单位
	public final static String VISIT_ADDR_TYPE_9 = "9";//共申人父母家庭住址
	public final static String VISIT_ADDR_TYPE_10 = "10";//共申人父母工作单位
	
	/*下一步行动建议*/
	public final static String NEXT_ACTION_1 = "1";//转OCA transfer to OCA
	public final static String NEXT_ACTION_2 = "2";//转ORA transfer to ORA
	public final static String NEXT_ACTION_3 = "3";//转诉讼或仲裁 transfer to court process
	public final static String NEXT_ACTION_4 = "4";//继续实地催收keep field visit
	public final static String NEXT_ACTION_5 = "5";//其他others
}
