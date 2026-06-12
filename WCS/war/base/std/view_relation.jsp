
<%@include file="/base/IncludeTop.jsp" %>
<link href="base/css/styles/style.css" rel="stylesheet" type="text/css">

<table border="0" width="100%" height="100%" cellspacing="0" cellpadding="0">
<tr>

<td width="1%"><img src="/workbench/base/images/common/titlesingle01.gif" width="12" height="21"></td>
<td width="80%" valign="bottom" background="/workbench/base/images/common/titlesinglebg.gif"><a href="<c:out value='${$engineURL.push}&objectEvent=ViewDetail&${thisObj.dsMeta.pkField}=${pkValue}' />"><c:out value="${thisObj.dsMeta.showName}:${record[thisObj.dsMeta.nameField]}" /></a>
<%@include file="relation_list.inc" %>&nbsp;	<%@include file="item_nav_bar.inc" %>
</td>
<td width="1%" align="right"><img src="/workbench/base/images/common/titlesingle02.gif" width="10" height="21"></td>
<td width="18%"></td>
</tr>

<tr height="100%">
<td colspan="4">
<table width="100%" height="100%" cellspacing="0" cellpadding="0">
<tr>
<td align="top" valign="top">
<std:urlencode var="_keyValue" value="${relatedIdValue}" />
<c:choose>
<c:when test="${empty _keyValue || _keyValue == 'Root'}">
	<fmt:message key="NoRelatied"/><c:out value='${selectedRelation.showName}' />
</c:when>
<c:when test="${selectedRelation.toOne}">
<c:choose>
<c:when test="${_keyValue == pkValue}">
<fmt:message key="NoRelatied"/><c:out value='${selectedRelation.showName}' />
</c:when>
<c:otherwise>
<iframe width="100%" height="100%" style="width:100%;height:100%" frameborder="0" marginheight="0" scrolling="auto"
     src="<c:out value='${$engineURL.engine}&objectName=${selectedRelation.relatedEntityName}&objectEvent=ViewDetail&allowEmpty=true&${selectedRelation.relatedField}=${_keyValue}&$relatedNameField=${selectedRelation.relatedNameField}&$relatedField=${selectedRelation.relatedField}&$relatedFieldValue=${relatedIdValue}'/>" >
     </iframe>
     </c:otherwise>
    </c:choose>
</c:when>
<c:when test="${selectedRelation.toMany}">
<c:choose>
<c:when test="${relation.name=='childrenPositions'}">
<iframe width="100%" height="100%" style="width:100%;height:100%" frameborder="0" marginheight="0" scrolling="auto"
	src="<c:out value='/workbench/base/std/positionList.jsp?objectName=${selectedRelation.relatedEntityName}&objectEvent=Query&queryField=${selectedRelation.relatedField}&queryValue=${_keyValue}&$relatedNameField=${selectedRelation.relatedNameField}&$relatedField=${selectedRelation.relatedField}&$relatedFieldValue=${relatedIdValue}'/>" />
</c:when>
<c:otherwise>
<iframe width="100%" height="100%" style="width:100%;height:100%" frameborder="0" marginheight="0" scrolling="auto"
	src="<c:out value='${$engineURL.engine}&objectName=${selectedRelation.relatedEntityName}&objectEvent=Query&queryField=${selectedRelation.relatedField}&queryValue=${_keyValue}&$relatedNameField=${selectedRelation.relatedNameField}&$relatedField=${selectedRelation.relatedField}&$relatedFieldValue=${relatedIdValue}'/><c:if test="${relation.name=='childrenPositions'}">&$ops=r</c:if> " />
</c:otherwise>
</c:choose>
</c:when>
<c:when test="${selectedRelation.toMapping}" >

<%@ include file="view_mapping.inc" %>

</c:when>
</c:choose>
</td>
</tr>

</table>
</td>
</tr>

</table>