<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="AgentRate" />";
 	function submitForm(){
 		var rules = {
 				  formName:'form1',
				  rateFirst:{minLength: 1,maxLength:5,type:"money"},
				  rateSecond:{minLength: 1,maxLength:5,type:"money"},
				  rateThird:{minLength: 1,maxLength:5,type:"money"},
				  rateFour:{minLength: 1,maxLength:5,type:"money"},
				  rateFive:{minLength: 1,maxLength:5,type:"money"},
				  rateSix:{minLength: 1,maxLength:5,type:"money"},
				  rateSeven:{minLength: 1,maxLength:5,type:"money"},
				  rateEight:{minLength: 1,maxLength:5,type:"money"}
			  };
			  //alert('sss');
		validateForm(rules,"","");
		
 	}
</script>

<form name="form1" id="form1" action="agentrateview.jsp?objectName=AgentRate&objectEvent=Update" method="post">
<input type="hidden" name="agentId" value="<c:out value="${agentRate[0].agentId}"/>" />
<table class="dataTable table-border">
   <tbody>
   	  <tr>
		<td class="tdTitle" style="width:180px;"><fmt:message key="AgentName"/></td>
		<td><c:out value="${agentRate[1]}"/></td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="rateFirst"/></td>
		<td><input type="text" id="rateFirst" name="rateFirst" value="<c:out value="${agentRate[0].rateFirst}"/>"/>%</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="rateSecond"/></td>
		<td><input type="text" id="rateSecond" name="rateSecond" value="<c:out value="${agentRate[0].rateSecond}"/>"/>%</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="rateThird"/></td>
		<td><input type="text" id="rateThird" name="rateThird" value="<c:out value="${agentRate[0].rateThird}"/>"/>%</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="rateFour"/></td>
		<td><input type="text" id="rateFour" name="rateFour" value="<c:out value="${agentRate[0].rateFour}"/>"/>%</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="rateFive"/></td>
		<td><input type="text" id="rateFive" name="rateFive" value="<c:out value="${agentRate[0].rateFive}"/>"/>%</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="rateSix"/></td>
		<td><input type="text" id="rateSix" name="rateSix" value="<c:out value="${agentRate[0].rateSix}"/>"/>%</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="rateSeven"/></td>
		<td><input type="text" id="rateSeven" name="rateSeven" value="<c:out value="${agentRate[0].rateSeven}"/>"/>%</td>
	  </tr>
	  <tr>
		<td class="tdTitle"><fmt:message key="rateEight"/></td>
		<td><input type="text" id="rateEight" name="rateEight" value="<c:out value="${agentRate[0].rateEight}"/>"/>%</td>
	  </tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="submitForm()" class="btn colors"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='agentratelist.jsp?objectName=AgentRate&objectEvent=Query'" class="btn colors"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>