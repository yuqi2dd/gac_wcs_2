<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<fmt:message key="CsUserArea" />";
</script>

<form name="form1" method="post" action="">
<table class="dataTable table-border">
   <tbody>
   <tr>
      <td class="tdTitle"><fmt:message key="CSUser" /></td>
      <td><c:out value="${userId}"/></td>
   </tr>
   <tr>
		<td class="tdTitle"><fmt:message key="CSUserType"/></td>
		<td>
				<c:if test='${taskCategory=="OUTSR_COLL"}'> <fmt:message key="CSOutsource"/> </c:if>
				<c:if test='${taskCategory=="LITIG_COLL"}'> <fmt:message key="CSLitigation"/> </c:if>
				<c:if test='${taskCategory=="FIELD_COLL"}'> <fmt:message key="SCFVC"/> </c:if>
		</td>
	</tr>
     <tr>
		<td class="tdTitle"><fmt:message key="PositionName"/></td>
		<td>
			<c:out value="${positionName}"/>
		</td>
	</tr>
	<tr>
	   <td class="tdTitle"><fmt:message key="CityRegion"/></td>
		<td>
				<c:out value="${regionName}"/>
		</td>
	</tr>
	<tr>
	   <td class="tdTitle"><fmt:message key="Type"/></td>
		<td> <c:if test="${type == 'Y'}">SME</c:if><c:if test="${type == 'N'}"><fmt:message key="retail"/></c:if>
		</td>
	</tr>
   <tr>
	   <td class="tdTitle"><fmt:message key="outsourceLitigaFlag"/></td>
	   <td>
		   <c:out value="${outsourceLitigaFlag}"/>
	   </td>
   </tr>
	<tr>
	   <td class="tdTitle"><font color="red">*</font><fmt:message key="overdueDD"/></td>
		<td>
			<input type="text" id="odDaysStart" name="odDaysStart" maxLength="8"> - <input type="text" id="odDaysEnd" name="odDaysEnd" maxLength="8">
		</td>
	</tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">   
	<button type="button" onclick="save()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   	<button type="button" onclick="window.location.href='csarealist.jsp?objectName=CsUserArea&objectEvent=ListCsUser'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>
<script language = "javascript">
function save(){	
 	var rules={
		   odDaysStart:{minLength: 1,maxLength:8,type:"int"},
		   odDaysEnd:{minLength: 1,maxLength:8,type:"int"}
		};
		
	if(!validateField(rules)){
	   return false;
	}
 	var odDaysStart = $("#odDaysStart").val();
 	var odDaysEnd = $("#odDaysEnd").val();
 	
 	if(parseInt(odDaysStart)>=parseInt(odDaysEnd)){
 	   alert("<fmt:message key="odStartMustLessThanODEnd"/>");
	   return false;
 	}
 	
 	var formaction='csarealist.jsp?objectName=CsUserArea&objectEvent=UpdateCsuserarea';
 	
 	var userId='<c:out value="${userId}"/>';
 	var areaCode='<c:out value="${areaCode}"/>';
 	var taskCategory='<c:out value="${taskCategory}"/>';
 	var positionId='<c:out value="${positionId}"/>';
 	var type='<c:out value="${type}"/>';
	var outsourceLitigaFlag='<c:out value="${outsourceLitigaFlag}"/>';
 	form1.action = formaction + "&userId="+userId+"&areaCode="+areaCode+"&taskCategory="+taskCategory+"&positionId="+positionId+"&type="+type+"&outsourceLitigaFlag="+outsourceLitigaFlag;
	form1.submit();
 }
</script>