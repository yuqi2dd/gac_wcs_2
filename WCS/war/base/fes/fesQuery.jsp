<%@ include file="/basepage/module/datalist_header.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<script>
	var CATEGORY_T = "<c:out value="${thisObj.dsMeta.showName}" />";
 	var TABLE_NAME = "<fmt:message key='FESSearch'/>"
</script>

<body>
<form id="form1" name="form1" method="post" action="fesQuery.jsp?objectName=Fes&objectEvent=Query">
<table border="0">
  <tr>
    <td><fmt:message key='CaseSumNew.businessPartnerName'/></td>
    <td><input type="text" name="payerName" id="payerName" value="<c:out value="${payerName}"/>" maxlength="20" onblur="validInput_GbkAndChar(this)"/></td>
    <td><fmt:message key='FinancedAmt'/></td>
    <td><input type="text" name="amount" id="amount" value="<c:out value="${amount}"/>"/></td>
    <td><fmt:message key='payeracct'/></td>
    <td><input type="text" name="payerAcct" id="payerAcct" value="<c:out value="${payerAcct}"/>"/></td>
    <td>&nbsp;&nbsp;<input type="submit" value="<fmt:message key='Query'/>"/>&nbsp;&nbsp;<input type="reset" value="<fmt:message key='Cancel'/>"/></td>
  </tr>
</table>
</form>
<br/>
<table class="dataTable table-striped table-hover table-border">
	<thead>
		<tr>
		    <c:set var="_fields" value="${thisObj.dsMeta.visibleListableFields}" />
		    <c:forEach var="_hdr" items="${_fields}">
				<th><c:out value="${_hdr.showName}" /></th>
			</c:forEach>
		</tr>
	</thead>
	<tbody>
	<c:forEach var="_row" items="${thisObj.pager.pageData}" varStatus="vt">
		<tr>
			<c:forEach var="_hdr" items="${_fields}">
				<td NOWRAP="true">
					<c:out value="${_row[_hdr.name]}" />
				</td>
			</c:forEach>
		</tr>
	</c:forEach>
</tbody>
</table>
<%@ include file="/basepage/module/datalist_footer.jsp" %>
<script>
	      jQuery(document).ready(function() {    
	         var t = "<c:out value="${type}"/>";
	         if(t=="save"){
	         	parent.closeDialog();
	         }
	      });
</script>
</body>
</html>