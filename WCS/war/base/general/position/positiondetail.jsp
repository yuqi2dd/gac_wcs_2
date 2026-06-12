<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${position.positionId}" />";
 	function submitForm(){
 		var rules = {
 				  formName:'form1',
				  positionName:{minLength:1,maxLength: 30,type:"string"},
				  positionNameEn:{minLength:1,maxLength: 30,type:"string"}
			  };
		validateForm(rules,"","");
 	}
</script>
<form name="form1" id="form1" action="positionview.jsp?objectName=Position&objectEvent=Update" method="post">
<input type="hidden" name="positionId"
   value="<c:out value="${position.positionId}"/>" />
<table class="dataTable table-border">
   <tbody>
   <tr>
		<td class="tdTitle"></font><fmt:message key="PositionId"/></td>
		<td>
		<c:out value="${position.positionId}"/>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"></font><fmt:message key="PositionName"/></td>
		<td>
		<c:out value="${position.positionName}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"></font><fmt:message key="PositionNameEn"/></td>
		<td>
		<c:out value="${position.positionNameEn}"/>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"></font><fmt:message key="PositionDescription"/></td>
		<td>
		<c:out value="${position.positionDesc}"/>
		</td>
	</tr>
	<tr>
		<td class="tdTitle"></font><fmt:message key="ParentPosition"/></td>
		<td>
		<c:out value="${position.parentPosition.positionName}"/>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"></font><fmt:message key="isOutsource"/></td>
		<td>
		<c:if test="${position.isOutsource=='N'||position.isOutsource==null||position.isOutsource==''}">
			<fmt:message key="No"/>
		</c:if>
		<c:if test="${position.isOutsource=='Y'}">
			<fmt:message key="Yes"/>
		</c:if>
		</td>
	</tr>
   </tbody>
</table>
<div class="form-actions">
   <button type="button" onclick="window.location.href='positionview.jsp?objectName=Position&objectEvent=ViewDetail&positionId=<c:out value='${pkValue}' />'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>