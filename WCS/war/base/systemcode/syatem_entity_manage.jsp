<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<HTML>
 <HEAD>
  <TITLE> ZTREE DEMO </TITLE>
  <%@ include file="/basepage/header.jsp" %>
  <style>
	body {
	background-color: white;
	margin:0; padding:0;
	text-align: center;
	}
	div, p, table, th, td {
		list-style:none;
		margin:0; padding:0;
		color:#333; font-size:12px;
		font-family:dotum, Verdana, Arial, Helvetica, AppleGothic, sans-serif;
	}
	#orgIframe {margin-left: 10px;}
  </style>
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
 </HEAD>

<BODY style="margin-right:30px;">
<table width="100%" height="100%">
<tr>
<TD width:150px; align=left valign=top style="BORDER-RIGHT: #999999 1px dashed">

<ul id="tree" class="listUl" style=" overflow:auto;">
	<li>
	<a style="font-size: 14px" href="attachmenttype/attachmenttypelist.jsp?objectName=AttachmentType&objectEvent=Query" target="entityWin"  onclick="upstatus(this);"> &nbsp;&nbsp;&nbsp;<fmt:message key="Attachment.Type"/></a>
	</li>
	<li>
	<a style="font-size: 14px" href="cityregion/cityregionlist.jsp?objectName=CityRegion&objectEvent=Query" target="entityWin"  onclick="upstatus(this);"> &nbsp;&nbsp;&nbsp;<fmt:message key="CityRegion"/></a>
	</li>
	<li>
	<a style="font-size: 14px" href="fraudcode/fraudcodelist.jsp?objectName=FraudFlag&objectEvent=Query" target="entityWin"  onclick="upstatus(this);"> &nbsp;&nbsp;&nbsp;<fmt:message key="fraudCode"/></a>
	</li>
	<li>
	<a style="font-size: 14px" href="clientgroupcode/clientgroupcodelist.jsp?objectName=ClientGroupCode&objectEvent=Query" target="entityWin"  onclick="upstatus(this);"> &nbsp;&nbsp;&nbsp;<fmt:message key="ClientGroupCode"/></a>
	</li>
</ul>
</TD>
<TD style="font-size: 14px" width=85% align=left valign=top><IFRAME id="entityWin" name="entityWin" FRAMEBORDER=0 SCROLLING=AUTO width=100%  height=600px SRC=""></IFRAME></TD>
</tr>
</table>
</BODY>
</HTML>
