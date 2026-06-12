<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${position.positionId}" />";
 	function submitForm(){
 		
		var positionNameEn=document.getElementById("positionNameEn").value;
 		if(escape(positionNameEn).indexOf("%u")>=0){  
            alert("<fmt:message key='contentChineseError'/>");  
            return;
        }
 		var rules = {
 				  formName:'form1',
				  positionName:{minLength:1,maxLength: 30,type:"string"},
				  positionNameEn:{minLength:1,maxLength: 60,type:"string"},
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
		<input type="text"  name="positionName" id="positionName" value="<c:out value="${position.positionName}"/>">
		</td>
	</tr>
	<tr>
		<td class="tdTitle"></font><fmt:message key="PositionNameEn"/></td>
		<td>
		<input type="text"  name="positionNameEn" id="positionNameEn" value="<c:out value="${position.positionNameEn}"/>">
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"></font><fmt:message key="PositionDescription"/></td>
		<td>
		<input type="text"  name="positionDesc" id="positionDesc" value="<c:out value="${position.positionDesc}"/>">
		</td>
	</tr>
	<tr>
		<td class="tdTitle"></font><fmt:message key="ParentPosition"/></td>
		<td>
		<select style="width:160px" id="parentPosition" name="parentPosition" size=1 class="select">
			<option value="<c:out value="${position.parentPosition.positionId}"/>"><c:out value="${position.parentPosition.positionName}"/></option>
			<c:forEach items="${parentPostion}" var="pPostion">
				<option value="<c:out value="${pPostion.id}"/>"><c:out value="${pPostion.value}"/></option>
			</c:forEach>
		</select>
		</td>
	</tr>
	 <tr>
		<td class="tdTitle"></font><fmt:message key="isOutsource"/></td>
		<td>
		<select name="isOutsource">
			<option value="Y" <c:if test="${position.isOutsource=='Y'}">selected</c:if>><fmt:message key="Yes"/></option>
			<option value="N" <c:if test="${position.isOutsource=='N'||position.isOutsource==null||position.isOutsource==''}">selected</c:if>><fmt:message key="No"/></option>
			
		</select>
		</td>
	</tr>
   </tbody>
</table>
<div class="form-actions">
   <button type="button" onclick="submitForm()"  class="btn colors"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='positionview.jsp?objectName=Position&objectEvent=ViewDetail&positionId=<c:out value='${pkValue}' />'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>