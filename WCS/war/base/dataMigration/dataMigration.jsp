<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 %>
<%@ include file="/basepage/module/datalist_header.jsp" %>
<%@ include file="/base/Validate.jsp"%>
<script src="<%=basePath%>base/js/cal.js" ></script>
<script language="JavaScript" src="<%=basePath%>base/js/checkId.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script type="text/javascript">
var TABLE_NAME = "<fmt:message key="dataMigration"/>";
function collectionDataMigration()
{
    var url = "<%=basePath%>base/ajaxpage.jsp?objectName=DataMigration&objectEvent=LoadCollectionData";
	var url = url + "&r="+Math.random();
	$.get(url, function(data){
	var data = eval("(" + data + ")");
	alert(data[0].result);
	 });   
}

function fileDataMigration()
{
	 var url = "<%=basePath%>base/ajaxpage.jsp?objectName=DataMigration&objectEvent=FileDataMigration";
	var url = url + "&r="+Math.random();
	$.get(url, function(data){
	var data = eval("(" + data + ")");
	alert(data[0].result);
	 });  
}

 
</script>
<div style="height:150px; width:100%;float:left;">
<form name="form1" action="<%=basePath%>base/etQuery/etQuery.jsp?objectName=ETQuery&objectEvent=View"  method="post" onsubmit="return Validator.Validate(this,2)">	
		<div style="width:100%;height:100%;text-align:center;padding-top:10%;">
			<input type="button" width="200" value="<fmt:message key="collectionDataMigration"/>" class="button" onclick="collectionDataMigration();"/>
			<input type="button" width="200" value="<fmt:message key="fileDataMigration"/>" class="button" onclick="fileDataMigration();"/>
		</div>
</form>
</div>


<%@ include file="/basepage/module/datalist_footer_nopage.jsp" %>