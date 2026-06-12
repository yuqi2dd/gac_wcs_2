<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ include file="/base/Validate.jsp"%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript">
 			var TABLE_NAME = "<fmt:message key="collectionCaseQuery"/>";
function submitform()
{
     if(checkIsInt('VALUE_CaseSumNew.rentalTerms') == false){
		alert('<fmt:message key="CaseSumNew.rentalTerms"/><fmt:message key="MustInteger"/>')
		return;
	}
	if(checkIsInt('VALUE_CaseSumNew.unPaidRentals') == false){
		alert('<fmt:message key="CaseSumNew.unPaidRentals"/><fmt:message key="MustInteger"/>')
		return;
	}
	if(checkIsInt('VALUE_CaseSumNew.overdueDD') == false){
		alert('<fmt:message key="CaseSumNew.overdueDD"/><fmt:message key="MustInteger"/>')
		return;
	}
	if(checkIsInt('VALUE_CaseSumNew.overdueDD1') == false){
		alert('<fmt:message key="CaseSumNew.overdueDD1"/><fmt:message key="MustInteger"/>')
		return;
	}
	if(checkIsFloat('VALUE_CaseSumNew.residuePrincipalAmt') == false){
		alert('<fmt:message key="CaseSumNew.residuePrincipalAmt"/><fmt:message key="MustIsDigit"/>')
		return;
	}
	form1.submit();
}

function validateInt(v){
 		var id = /^[0-9]*$/;
 		if(!id.test(v)){
 			return false;
 		}
 		return true;
}
 	
function checkIsInt(inputname){
	var checkdate = $("input[name='"+inputname+"']").val();
 	 if(checkdate == ''){
		return true;
	}else if(!validateInt(checkdate)){
 	 	return false;
 	 }
 	 return true;
}

function checkIsFloat(inputname){
	var checkdate = $("input[name='"+inputname+"']").val();
	if(checkdate == ''){
		return true;
	}else if(!validateMoney(checkdate)){
 	 	return false;
 	 }
 	 return true;
}

function validateMoney(v){
 		var id = /^(\d+(\.\d{1,2})?){0,1}$/;
 		if(!id.test(v)){
 			return false;
 		}
 		return true;
 	}
 			
</script>
<form name="form1" id="form1" action="<%=basePath%>base/collectionCaseQuery/queryCaseResult.jsp?objectName=TeleCaseQuery&objectEvent=DoQuery&queryType=CollectionCase"  method="post" onsubmit="return Validator.Validate(this,2)">
<table class="dataTable table-striped table-hover table-border">
        <tr>
		<td colspan='3' align="center">
		<input type="button" width="100" value="<fmt:message key="Query"/>" class="button" onclick="submitform()"/>
		<input type="Reset" width="100" value="<fmt:message key="Reset"/>" class="button"/>
		</td>
		</tr>
   		<c:forEach items="${queryDefinition.queryFields}" var="field">
			<tr>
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
							<c:when test="${field.fieldName=='CaseSumNew.bpMain.businessPartnerNbr'}">
								maxlength="18"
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
							<c:when test="${field.fieldName=='CaseSumNew.businessPartnerName'}">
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
			<td align="right"><fmt:message key='setOrderField'/></td>
				<td>
				<select name="ORDERBY_" size="1" class="select">
				   <c:set var="list" value="${queryDefinition.orderByFields}"/>
				   <c:forEach items="${list}" var="orderByField">
						<option value="<c:out value="${orderByField}"/>"><fmt:message key="${orderByField}"/></option>
					</c:forEach>
				 </select>
				 </td>
				  <td>
				 <select name="ORDERSORT_">
        	       <c:forEach items="${asceDesList}" var="_sortVar">
				     <option value="<c:out value="${_sortVar.id}"/>" ><fmt:message key='${_sortVar.value}' /></option>
			       </c:forEach>
                </select>
				</td>
		</tr>
		<tr>
		<td colspan='3' align="center">
		<input type="button" width="100" value="<fmt:message key="Query"/>" class="button" onclick="submitform()"/>
		<input type="Reset" width="100" value="<fmt:message key="Reset"/>" class="button"/>
		</td>
		</tr>
</table>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
</form>