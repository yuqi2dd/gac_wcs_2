<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	
	 <script> 
   var oldSelect;
    function upstatus(obj)
    {
        // alert(obj);
         obj.style.fontWeight = "bold";
         if(oldSelect !=null)
         { 
           
            oldSelect.style.fontWeight = "normal";           
         }
         oldSelect = obj;
         
    }
</script>
	
</head>

<BODY style="margin-right:0px;">
<table width="100%" height="100%">
<tr>
<TD width=25% align=left valign=top style="BORDER-RIGHT: #999999 1px dashed">
<ul id="tree" class="listUl"style="overflow:auto;">
<c:forEach var="category" items="${categoryList}">
	<li>
	<a style="font-size:12px" href="batchreassignquery.jsp?objectName=BatchTransfer&objectEvent=View&queryType=batchReAssignTaskQuery&taskCategoryId=<c:out value="${category.taskCategoryId}"/>" target="entityWin"  onclick="upstatus(this);"><c:out value="${category.taskCategoryNameCn}"/></a>
	</li>
</c:forEach>
</ul>
</TD>
<TD style="font-size:12px" align=left valign=top><IFRAME id="entityWin" name="entityWin" FRAMEBORDER=0 SCROLLING=AUTO width=100%  height=650px SRC=""></IFRAME></TD>
</tr>
</table>
</BODY>
</HTML>
