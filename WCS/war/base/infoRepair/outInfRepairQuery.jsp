<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<script>
var TABLE_NAME = "<fmt:message key="collectionCaseQuery"/>";
</script>
<%@ include file="/base/Validate.jsp"%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script language="JavaScript" src="<%=basePath%>base/js/getFieldsRules.js"></script>
<script type="text/javascript">
function submitform()
{
	/* var area = document.getElementById("VALUE_CaseSumNew.regionCde").value;	
	if(area == ''){
		alert('<fmt:message key="areaCodeNull"/>');
		return;
	} */
      var rules = getOurSourceFieldRules();
	  validateForm(rules,"","");
}

function getOurSourceFieldRules(){
	var rules = {
			  formName:'form1',
			  FIELD_0:{minLength:0,maxLength:1000,type:"string"},
			  FIELD_1:{minLength:0,maxLength:1000,type:"string"},
			  FIELD_2:{minLength:0,maxLength:1000,type:"string"},
			  FIELD_3:{minLength:0,maxLength:1000,type:"string"},
			  FIELD_4:{minLength:0,maxLength:1000,type:"string"},
			  FIELD_5:{minLength:0,maxLength:1000,type:"string"}
		  };
	return rules;
}	
</script>
<form name="form1" id="form1" action="<%=basePath%>/base/infoRepair/queryOutInfRepairResult.jsp?objectName=OutInfoRepair&objectEvent=DoQuery&queryType=OutInfCase"  method="post" onsubmit="return Validator.Validate(this,2)">

<table class="dataTable table-striped table-hover table-border">
   		<c:forEach items="${queryDefinition.queryFields}" var="field" varStatus="status">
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
					<input  name="VALUE_<c:out value="${field.fieldName}"/>" value="" id="FIELD_<c:out value="${status.index}"/>"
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
					<select name="VALUE_<c:out value="${field.fieldName}"/>" id="VALUE_<c:out value="${field.fieldName}"/>" size=1 class="select">
					   <option value=""></option>
					   <c:set var="list" value="${selectionMap[field.enumName]}"/>
					   <c:forEach items="${list}" var="codelist">
									<option value="<c:out value="${codelist['id']}"/>">
									<c:out value="${codelist['value']}" /></option>
						</c:forEach>
					 </select>
					 
					</c:when>
					<c:otherwise>
					<select name="VALUE_<c:out value="${field.fieldName}"/>" id="VALUE_<c:out value="${field.fieldName}"/>" size=1 class="select">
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
	<tr >
				<td align="right"><fmt:message key='setOrderField'/></td>
				<td>
				<select name="ORDERBY_"/>" size=1 class="select">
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
<script>
var notCSarea = '<c:out value="${csArea}"/>';
function resetRegionCde(){

	var s=notCSarea.split(";")
	for(var t=0;t<s.length;t++){
		$("select[name='VALUE_CaseSumNew.regionCde'] option[value='"+s[t]+"']").remove();
	}
}

var userId = '<c:out value="${userId}"/>';
var positionId = '<c:out value="${positionId}"/>';
function initReadonlyFields(){
    $("input[name='VALUE_CsUserArea.id.userId']").attr("value", userId);
   $("input[name='VALUE_CsUserArea.id.userId']").attr("readonly", "true");
   
    $("input[name='VALUE_CsUserArea.id.positionId']").attr("value", positionId)
   $("input[name='VALUE_CsUserArea.id.positionId']").attr("readonly", "true");
}

jQuery(document).ready(function() {
      //	resetRegionCde();
      	initReadonlyFields();
});
</script>