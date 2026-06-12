<%@page contentType="text/html;charset=GBK" %>
<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
var TABLE_NAME =  "<fmt:message key="commissionRate"/>";

function submitForm(){
	var placType = $("#placType").val();
	var overdueMin = $("#overdueMin").val();
	var overdueMax = $("#overdueMax").val();
	var repossMax = $("#repossMax").val();
	var repossMin = $("#repossMin").val();
	var commissionRate = $("#commissionRate").val();
	if(isNaN(parseFloat(overdueMin))){
		alert("<fmt:message key="CommissionRate.overdue"/><fmt:message key="MustIsDigit"/>");
		return;
    }
	if(isNaN(parseFloat(overdueMax))){
		alert("<fmt:message key="CommissionRate.overdue"/><fmt:message key="MustIsDigit"/>");
		return;
    }
	if(isNaN(parseFloat(repossMin))){
		alert("<fmt:message key="CommissionRate.reposs"/><fmt:message key="MustIsDigit"/>");
		return;
    }
	if(isNaN(parseFloat(repossMax))){
		alert("<fmt:message key="CommissionRate.reposs"/><fmt:message key="MustIsDigit"/>");
		return;
    }
	if(isNaN(parseFloat(commissionRate))){
			alert("<fmt:message key="AgentRate"/><fmt:message key="MustIsDigit"/>");
			return;
	}
	if(parseFloat(commissionRate) < 0){
			alert("<fmt:message key="AgentRate"/><fmt:message key="MustOverZero"/>");
			return;
	}
	$("#form1").submit();
	
}
</script>

<form name="form1" id="form1"   action="<%=basePath%>collection/agentcommission/commissionRateList.jsp?objectName=CommissionRate&objectEvent=Update" method="post">

<table class="dataTable table-border">
   <tbody>
	   <tr>
		   <td class="tdTitle"><font color="red">*</font><fmt:message key="Agent"/></td>
		   <td>
			   <select id="agentId" name ="agentId">
				   <c:forEach var="agent" items="${agentList}" varStatus="vt">
					   <option value="<c:out value="${agent.id}"/>" <c:if test="${agent.id==agentId}">selected</c:if>><c:out value="${agent.value}"/></option>
				   </c:forEach>
			   </select>
		   </td>
	   </tr>
      <tr>
		<td class="tdTitle"><font color="red">*</font><fmt:message key="AgentType"/></td>
		<td>
		    <input type="hidden" name="id" value="<c:out value="${commissionRate.id}"/>">
			<select id="placType" name ="placType">
				<option <c:if test="${commissionRate.placType=='A'}">selected="selected"</c:if> value="A" text="外包收全款" >外包收全款</option>
				<option <c:if test="${commissionRate.placType=='C'}">selected="selected"</c:if> value="C" text="外包收车" >外包收车</option>
				<option <c:if test="${commissionRate.placType=='O'}">selected="selected"</c:if> value="O" text="外包收逾期款" >外包收逾期款</option>
			</select>

		</td>
	</tr>
	   <tr>
		<td class="tdTitle"><font color="red">*</font><fmt:message key="CommissionRate.overdue"/></td>
		<td>
			<input type="text"   name="overdueMin" id="overdueMin" value="<c:out value="${commissionRate.overdueMin}"/>" >至<input type="text"  name="overdueMax" id="overdueMax" value="<c:out value="${commissionRate.overdueMax}"/>">天
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><font color="red">*</font><fmt:message key="CommissionRate.reposs"/></td>
		<td>
			<input type="text"  name="repossMin" id="repossMin" value="<c:out value='${commissionRate.repossMin}' />">至<input type="text"  name="repossMax" id="repossMax" value="<c:out value="${commissionRate.repossMax}"/>">天
		</td>
	</tr>
	<tr>
		<td class="tdTitle"><font color="red">*</font><fmt:message key="AgentRate"/></td>
		<td>
			<input type="text"   name="commissionRate" id="commissionRate" value="<c:out value="${commissionRate.commissionRate}"/>">%
		</td>
	</tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitForm()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='commissionRateList.jsp?objectName=CommissionRate&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>