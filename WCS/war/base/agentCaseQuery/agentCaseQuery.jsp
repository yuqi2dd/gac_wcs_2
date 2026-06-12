<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%--@ include file="/base/Validate.jsp"--%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="JavaScript" src="<%=basePath%>ui/scripts/validation/validateInput.js"></script>
<script type="text/javascript">
	var TABLE_NAME = "<fmt:message key="agentCaseQuery"/>";
</script>
<form name="form1" id="form1" action="<%=basePath%>base/agentCaseQuery/queryAgentCaseResult.jsp?objectName=AgentCaseQuery&objectEvent=DoQuery&queryType=AgentCase"  method="post">
<table class="dataTable table-striped table-hover table-border">
   		<c:forEach items="${queryDefinition.queryFields}" var="field">
			<tr >
				<td width="30%"  align="right"><fmt:message key="${field.fieldName}"/></td>
				<td width="10%" >
				<select name="OP_<c:out value="${field.fieldName}"/>" style="width:50" size=1 class="select">
				   <c:set var="list" value="${field.operatorList}"/>
				   <c:forEach items="${list}" var="operator">
						<option value="<c:out value="${operator}"/>"><c:out value="${operator}"/></option>
					</c:forEach>
				 </select>
				</td>
				<td>
				<c:choose>
					<c:when test="${empty field.enumName}">
					<input  name="VALUE_<c:out value="${field.fieldName}"/>" value=""
						<c:choose>
							<c:when test="${field.fieldName=='CaseSumNew.contractNo'}">
								maxlength="10"
								onblur="validInput_CharAndNum(this)"
							</c:when>
							<c:when test="${field.fieldName=='CaseSumNew.vehicleRegNbr'}">
								maxlength="9"
								onblur="validInput_CharAndNum(this)"
							</c:when>
							<c:when test="${field.fieldName=='GacBpPhone.phoneNbr'}">
								maxlength="11"
								onblur="validInput_Num(this)"
							</c:when>
							<c:when test="${field.fieldName=='BdWcsCustomerPhoneInfo.phoneNbr'}">
								maxlength="11"
								onblur="validInput_Num(this)"
							</c:when>
							<c:when test="${field.fieldName=='GacContractBp.bpMain.businessPartnerNme'}">
								maxlength="20"
								onblur="validInput_GbkAndChar(this)"
							</c:when>
							<c:otherwise>
							</c:otherwise>
						</c:choose>
						<c:if test="${not empty field.dataType}">
					     <c:choose>
					     <c:when test="${field.dataType=='DateTime'}">
					     dataType="DateTime"
					     format="ymd hms"
					     class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>',dateFmt:'yyyy-MM-dd HH:mm:ss'})"
					     </c:when>
					     <c:when test="${field.dataType=='Date'}">
					     class="Wdate" type="text" onFocus="WdatePicker({lang:'<c:out value="${sessionScope.language}"/>'})"
					     </c:when>
					     <c:otherwise>
					     </c:otherwise>
					     </c:choose>
					     </c:if>
					/>
					</c:when>
					<c:when test="${field.tempEnum}">
					<select name="VALUE_<c:out value="${field.fieldName}"/>" size=1 class="select">
					   <option value=""></option>
					   <c:set var="list" value="${selectionMap[field.enumName]}"/>
					   <c:forEach items="${list}" var="codelist">
									<option value="<c:out value="${codelist['id']}"/>">
									<c:out value="${codelist['value']}" /></option>
						</c:forEach>
					 </select>
					 
					</c:when>
					<c:otherwise>
					<select name="VALUE_<c:out value="${field.fieldName}"/>" size=1 class="select">
					   <option value=""></option>
					   <c:set var="list" value="${field.enumDataList}"/>
					   <c:forEach items="${list}" var="codelist">
									<option value="<c:out value="${codelist['id']}"/>">
									<c:out value="${codelist['value']}" /></option>
						</c:forEach>
					 </select>
					 </c:otherwise>
				</c:choose>
				</td>
			</tr>
		</c:forEach>
		<tr>
		<td colspan='3' align="center">
		<input type="button" width="100" value="<fmt:message key="Query"/>" class="button" onclick="submitform()"/>
		<input type="Reset" width="100" value="<fmt:message key="Reset"/>" class="button"/>
		</td>
		</tr>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
</form>
<script type="text/javascript">
	function submitform()
	{	
		$("input[name='VALUE_CaseSumNew.rentalTerms']").attr("id","rentalTerms");
		$("input[name='VALUE_CaseSumNew.unPaidRentals']").attr("id","unPaidRentals");
		$("input[name='VALUE_CaseSumNew.overdueDD']").attr("id","overdueDD");
		$("input[name='VALUE_CaseSumNew.overdueDD1']").attr("id","overdueDD1");
		$("input[name='VALUE_CaseSumNew.totalPaidAmt']").attr("id","totalPaidAmt");
		
		var rules = {
			formName:'form1',
  			rentalTerms:{minLength:0,maxLength:10,type:"int"},
  			unPaidRentals:{minLength:0,maxLength:10,type:"int"},
			overdueDD:{minLength:0,maxLength:10,type:"int"},
			overdueDD1:{minLength:0,maxLength:10,type:"int"},
			totalPaidAmt:{minLength:0,maxLength:10,type:"money"}
  		};
  		
		validateForm(rules);
	} 
</script>	