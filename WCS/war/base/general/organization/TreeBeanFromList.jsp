<%@ include file="/base/IncludeTop.jsp" %>
<link href="/base/css/styles/style.css" rel="stylesheet" type="text/css">
<script language="JavaScript" src="base/js/tree.js"></script>
<script language="JavaScript" src="base/js/orgtree_tpl.js"></script>
<script language="JavaScript">
 var isFresh=false;
 function setIsFresh(freshFlag){
   isFresh=freshFlag;
 }
 function getIsFresh(){
 return isFresh;
 }
</script>
<table width="100%" height="20" border="0" cellpadding="0" cellspacing="0">
  <tr>
    <td background="/base/images/common/navbg.gif" class="title">&nbsp;<fmt:message key="Org"/></td>
  </tr>
</table>
<table cellpadding="5" cellspacing="0" cellpadding="10" border="0" width="100%">
<tr>
	<td>
	<script language="JavaScript">
	
	<!--//
var TREE_ITEMS=[<%=request.getAttribute("TreeString")%>];                
         new tree (TREE_ITEMS, TREE_TPL);	
	//-->
	</script>
	</td>	
</tr>
</table>
<%@ include file="/base/IncludeBottom.jsp" %>