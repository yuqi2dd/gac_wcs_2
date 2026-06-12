<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>

	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" />";
</script>

<script language="javascript">
function getReturnData(){
var rules = {
 				  formName:'form1',
				  collectionCodeId:{minLength: 8,maxLength:8,type:"id"},
				  collectionCodeName:{minLength: 1,maxLength:15,type:"string"},
				  collectionCodeComment:{minLength:1,maxLength: 60,type:"string"},
				  isEffectable:{minLength: 1,maxLength:1,type:"string"},
				  isPtpAmount:{minLength: 1,maxLength:1,type:"string"},
				  appointmentDay:{minLength: 0,maxLength:3,type:"int_0"}
				  
			  };

		validateForm(rules,"net.atos.wcs.entity.collectioncode.CollectionCode","collectionCodeId");
   
}
</script>

<form name="form1" id="form1" action="collectioncodeview.jsp?objectName=CollectionCode&objectEvent=Add" method="post">

<table class="dataTable table-border">
   <tbody>
   <c:forEach items="${thisObj.dsMeta.visibleAddableFields}" var="field">
      <tr>
		<td class="tdTitle"><c:out value="${field.showName}" /></td>
		<td>
			<span class="text-muted">
			<%@ include file="/base/std/field_inputor.inc" %>
			</span>
		</td>
	  </tr>
	</c:forEach>
   <tr>
	   <td class="tdTitle"><fmt:message key="belongCaseType"/></td>
	   <td>
			<span class="text-muted" id="<c:out value='${field.name}' />">
				<input type="checkbox" name="blPhoneColl" value="Y"><fmt:message key="tfscollectiongroups.TC"/>
				<input type="checkbox" name="blFieldColl" value="Y"><fmt:message key="tfscollectiongroups.FC"/>
				<input type="checkbox" name="blOutsrColl" value="Y"><fmt:message key="outsourcing"/>
				<input type="checkbox" name="blLitigColl" value="Y"><fmt:message key="lawsuit.law"/>
				<br>
				<input type="checkbox" name="blRepossCol" value="Y"><fmt:message key="blRepossCol"/>
				<input type="checkbox" name="blInfRepair" value="Y"><fmt:message key="infoRepair"/>
				<input type="checkbox" name="blOtherBowl" value="Y"><fmt:message key="OE_Other"/>
				<input type="checkbox" name="blPreWrtoff" value="Y"><fmt:message key="pendingwriteOff"/>
			</span>
	   </td>
   </tr>
   </tbody>
</table>
<div class="form-actions nobg fluid">
   <button type="button" onclick="getReturnData()"    class="btn <%=TABLE_COLOR%>"><fmt:message key="Save"/></button>
   <button type="button" onclick="window.location.href='collectioncodelist.jsp?objectName=CollectionCode&objectEvent=Query'" class="btn default"><fmt:message key="Back"/></button>                              
</div>
</form>

<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>