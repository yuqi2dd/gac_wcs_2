<link href="/workbench/styles/xp/style.css" rel="stylesheet" type="text/css" />
<table align="top" width="60%" border="0" cellpadding="2" cellspacing="1" class="tableBoder">
<tr class="tableTitle1 "><td width="50%" align="center"><fmt:message key="ID"/></td>
<td width="50%" align="center"><fmt:message key="name"/></td>
</tr>
<c:forEach var="_x" items="${relatedValues}" >
<tr class="tableContent"><td align="center"><c:out value='${_x[selectedRelation.relatedField]}' /></td>
<td align="center"><c:out value='${_x[selectedRelation.relatedNameField]}' /></td>
</tr>
</c:forEach>
<tr class="tableContent"><td colspan="2" align="center">
<std:urlencode var="_value" value="${pkValue}" />
<input type="button" value="<fmt:message key='Update'/>" class="button" onclick="window.location='<c:out value='${$engineURL.push}&objectEvent=PreSetMapping&${thisObj.dsMeta.pkField}=${_value}&relation=${relation.name}' />'" />
</td>
</tr>
</table>