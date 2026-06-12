<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${position.positionId}" />";
 	function submitForm(){
 		var positionNameEn=document.getElementById("positionNameEn").value;
 		if(escape(positionNameEn).indexOf("%u")>=0){  
            alert("<fmt:message key='contentChineseError'/>");  
            return;
        }
 		var rules = {
 				  formName:'form1',
				  positionId:{minLength: 10,maxLength:10,type:"id"},
				  positionName:{minLength:1,maxLength: 30,type:"string"},
				  positionNameEn:{minLength:1,maxLength: 60,type:"string"},
			  };
		validateForm(rules,"workbench.entities.generated.Position","positionId");
 	}
</script>
<form name="form1" id="form1" action="positionview.jsp?objectName=Position&objectEvent=Add"  method="post">
<input type="hidden" name="parentPosition" value="<c:out value='${positionId}' />"/>

<table class="dataTable table-border">
  <tbody>
  <c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
      <tr>
		<td style="width:180px;"><c:out value="${field.showName}" /></td>
		<td>
			<span class="text-muted">
			<%@ include file="/base/std/field_inputor.inc" %>
			</span>
		</td>
	  </tr>
	</c:forEach>
</tbody>
</table>
<div class="form-actions">
   <button type="button" onclick="submitForm()" class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='positionview.jsp?objectName=Position&objectEvent=ViewDetail&positionId=<c:out value='${positionId}' />'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>
<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>

