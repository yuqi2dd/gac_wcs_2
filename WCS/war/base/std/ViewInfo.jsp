<%@include file="/base/IncludeTop.jsp" %>
<link href="/workbench/base/css/styles/style.css" rel="stylesheet" type="text/css">
<style>
.tableTitlegrey {
 	background-color: #F0F0F0;
 	height: 24px;
}
</style>
<%@ include file="/base/tooltips.jsp"%>
<script language="JavaScript" src="/base/js/inputType.js"></script>
<body>
<table width="100%" border="0" cellpadding="2" cellspacing="1" class="tableBoder" align="center">
<c:set var="meta" value="${thisObj.dsMeta}"/>
<c:set var="layouts" value="${meta.layouts}"/>
<c:set var="lyoNme" value="${param['lyName']}"/>
<c:set var="layout" value="${layouts[lyoNme]}"/>
<%@include file="/base/std/card_viewer.inc" %>
</table>
</body>
</html>

