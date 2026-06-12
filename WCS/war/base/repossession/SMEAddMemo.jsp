<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
	<script language="JavaScript" src="<%=basePath%>base/js/datePicker/WdatePicker.js"></script>
<script>
	var TABLE_NAME = "<fmt:message key='AddRepossessionMemo'/>";
	
	 jQuery(document).ready(function() {    
	      
         $("#table_title").text(TABLE_NAME);
      });
</script>

<script language="javascript">
	function getReturnData(rDiag){
		/*	var rules = {
 				  formName:'form1',
				  repossMemo:	{minLength:0,maxLength: 500,type:"string"}
			  };
		validateForm(rules);
		if(!validateForm())return false;{*/
		try{
			form1.submit();
		}catch(e){
			alert(e.name+":"+e.message);
		}
		//rDiag.type="SUBMIT"; 
		//}

	}
</script>
</head>
<body>
<form id="form1" name="form1" action="<%=basePath%>base/repossession/SMEAddMemo.jsp?objectName=SMEReposs&objectEvent=AddMemo" method="post">
	<input type="hidden" name="caseId" value="<c:out value="${caseId }"></c:out>"/>
	<input type="hidden" name="contractNo" value="<c:out value="${contractNo }"></c:out>"/>
	
		  <br> <div>&nbsp;&nbsp;<fmt:message key='RepossessionMemo'/> </div>
	    <div>&nbsp;&nbsp;  <textarea name="repossMemo" rows="12" cols="70" id="repossMemo"  onpropertychange="if(value.length>500) value=value.substr(0,500)"></textarea></div>
</form>
<script>
      jQuery(document).ready(function() {    

         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.handleReturn("Refresh");
         }
      });
    </script> 
</body>
</html>