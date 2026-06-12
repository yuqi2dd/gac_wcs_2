<%@include file="/base/web_engine.jsp" %>
<fmt:setLocale value='${sessionScope.language }'/>
<%@page contentType="text/html;charset=GBK" %>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
	<title>Workbench Collection System Home</title>
	<%@ include file="/basepage/header.jsp" %>
<script language="javascript">
function getReturnData(){

/*     var memo=$("#memo").val();
    if (memo.length==0){
      	alert("Please add collection memo!");
    	return false;
    } 
    if (memo.replace(/[^\x00-\xff]/g, '__').length>600){
    
      	alert("Memo cannot more than 300 Chinese character");
    	return false;
    } 
	form1.submit();
	return null; */
	var rules = {
 				  formName:'form1',
				  memo:{minLength:1,maxLength: 300,type:"string"}
				  

				 
			  };
		validateForm(rules);
		if(!validateForm())return false;{
		form1.submit();
		rDiag.type="SUBMIT"; 
		}
	
}
</script>
</head>
  
  <body>
   <br> 
&nbsp;&nbsp;&nbsp;&nbsp;<fmt:message key= 'MemoContent'/>
  <br>


<form name="form1" id="form1" action="<%=basePath%>base/caseinfo/casememo.jsp?objectName=CaseMemo&objectEvent=Save" method="post">
<input type="hidden" id="caseId" name="caseId" value="<c:out value="${caseId}"/>"/>
<input type="hidden" id="taskId" name="taskId" value="<c:out value="${taskId}"/>"/>

 &nbsp;&nbsp;&nbsp;&nbsp;  <textarea name="memo" rows="12" cols="70" id="memo"></textarea> 
</form>
<script>
      jQuery(document).ready(function() {    
         var t = "<c:out value="${type}"/>";
         if(t=="saved"){
         	parent.closeDialog();
         	parent.parent.handleReturn("Refresh");
         }
      });
    </script>
  </body>
</html>
