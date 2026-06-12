<%@ page contentType="text/html;charset=GBK"%>
<%@ include file="/base/IncludeTop.jsp"%>

<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>

<script language="javascript">
function submitform()
{
     if( Validator.Validate(form1,2))
     {
    	 form1.submit();
     }
}

</script>
<form name="form1" action="<%=basePath%>base/collectionCaseQuery/queryCaseResult.jsp?objectName=TeleCaseQuery&objectEvent=DoQuery"  method="post" onsubmit="return Validator.Validate(this,2)">
<table border="0" width="60%" align="Center" cellspacing="0" cellpadding="0">
	<tr>
		<td>
			<table width="100%" align="Center" border="0" cellspacing="0" cellpadding="0">
	  		  <tr>
         		<td width="9" align="left"><img src="<%=basePath%>base/images/common/titlesingle01.gif" width="10" height="21"></td>
         		<td valign="bottom" background="<%=basePath%>base/images/common/titlesinglebg.gif"><fmt:message key="${queryDefinition.queryName}" /></td>
         		<td width="9" align="left"><img src="<%=basePath%>base/images/common/titlesingle02.gif" width="9" height="21"></td>
        		</tr>
			</table>
		</td>
		<td width="30%" background="<%=basePath%>base/images/common/tabbg.gif"><img src="<%=basePath%>base/images/common/tabdot.gif" width="17" height="21"></td>
     	<td width="11" align="right" background="<%=basePath%>base/images/common/tabbg.gif"><img src="<%=basePath%>base/images/common/tabconer.gif" width="11" height="21"></td>
	</tr>
	<tr><td colspan="2">	
		<table width="100%" align="Center" border="0" cellpadding="2" cellspacing="1" class="tableBoder">
   		<c:forEach items="${queryDefinition.queryFields}" var="field">
			<tr class="tableContent">
				<td width="30%" class="tabletitle1 " align="right"><fmt:message key="${field.fieldName}"/></td>
				<td width="10%" class="tabletitle1 ">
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
			
		<input type="hidden" name="queryType" id="queryType" value="<c:out value="${queryType}"/>">
		</table>
		</td>
		<td width="11" background="<%=basePath%>base/images/common/titledot01.gif"><img src="<%=basePath%>base/images/common/titledot01.gif" width="11" height="4"></td>
	</tr>
	
	<tr><td colspan="2">
	<table width="100%" border="0" cellspacing="0" cellpadding="0">
		<tr> 
          <td width="14" background="<%=basePath%>base/images/common/titledot04.gif"><img src="<%=basePath%>base/images/common/titledot05.gif" width="14" height="26"></td>
          <td align="right" background="<%=basePath%>base/images/common/titledot04.gif">&nbsp;</td>
          <td width="26" align="right" background="<%=basePath%>base/images/common/titledot04.gif"><img src="<%=basePath%>base/images/common/titledot03.gif" width="16" height="26"></td>
        </tr>

	</table>
  </td>
  <td width="11"><img src="<%=basePath%>base/images/common/titledot02.gif" width="11" height="26"></td>
</tr>
</table>
<table width="60%" align="center">
	<tr >
				<td align="right"><fmt:message key='setOrderField'/></td>
				<td>
				<select name="ORDERBY_"/>" size=1 class="select">
				   <c:set var="list" value="${queryDefinition.orderByFields}"/>
				   <c:forEach items="${list}" var="orderByField">
						<option value="<c:out value="${orderByField}"/>"><fmt:message key="${orderByField}"/></option>
					</c:forEach>
				 </select>
				 <select name="ORDERSORT_">
        	       <c:forEach items="${asceDesList}" var="_sortVar">
				     <option value="<c:out value="${_sortVar.id}"/>" ><fmt:message key='${_sortVar.value}' /></option>
			       </c:forEach>
                </select>
				</td>
		<td><input type="button" width="100" value="<fmt:message key="Query"/>" class="button" onclick="submitform()"/></td>
		<td><input type="Reset" width="100" value="<fmt:message key="Reset"/>" class="button"/></td>	
	</tr>
</table>
</form>