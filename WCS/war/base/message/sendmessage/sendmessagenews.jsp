<%
 	String TABLE_COLOR= "blue"; //green red blue yellow purple 
 	String PAGE_TITLE = "Model Type";
 	
 %>
 <%@page contentType="text/html;charset=GBK" %>
<%@ include file="/base/message/message_header.jsp" %>
<script type="text/javascript" src="<%=basePath%>base/js/prototype.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/inputType.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/encode.js"></script>
<script type="text/javascript" src="<%=basePath%>base/js/showOrHide.js"></script>
<script>
 	
</script>
<script>
	var TABLE_NAME = "<fmt:message key="SendMessage" />";
	function selAll(a,Obj)
	{
	  var collid = document.getElementById(a);
 	  var coll = document.getElementsByName(Obj);
  	  if (collid.checked){
      for(var i = 0; i < coll.length; i++)
        coll[i].checked = true;
  	 }else{
       for(var i = 0; i < coll.length; i++)
         coll[i].checked = false;
  	  }
   	
	}	
	function changeConsumer(con)
	{
	    var frm = $("form1");
		if(con=="position")
		{
			$("positionDiv").style.display="block";
			$("userDiv").style.display="none";
			
		}
		else
		{
			$("positionDiv").style.display="none";
			$("userDiv").style.display="block";
		}
		
	}
    function getRadioValue(radioName)
    {
       var radioArr=document.getElementsByName(radioName);
       for(var i=0;i<radioArr.length;i++)
       {
           if(radioArr[i].checked)
           {
             return radioArr[i].value;
           }
       }
    }
	function validate()
	{ 
      var title = document.getElementById("title").value;
    var body = document.getElementById("body").value;
     var positiondiv=document.getElementById("c1");
    var userdiv=document.getElementById("c2");
    var allBox=document.getElementById("a1");
    var allBox2=document.getElementById("a2");
    var position = document.getElementsByName("positions");
     var user = document.getElementsByName("users");
     if(title == "" || body == ""){
        alert("is empty");
     	return false;
     } else if(body.length > 150){ 
         alert("body is too long!"+body.length);
         return false;
         }else if(positiondiv.checked){
             var yes=false;
             if(!allBox.checked){
             	for(var i = 0; i < position.length ; i++){
             		if(position[i].checked){
             			yes=true;
             			//break;
             		}
                }  
             }else{
               yes=true;
             } 
              if(!yes){
             	 alert("you do not select consumer");
             	 return false;
             }else{return true;}
          } else if(userdiv.checked){
             var yes=false;
             if(!allBox2.checked){
             	for(var i = 0; i < user.length ; i++){
             	//alert(user.length);
             		if(user[i].checked){
             			yes=true;
             			//break;
             		}
                }  
             }else{
               yes=true;
             } 
              if(!yes){
             	 alert("you do not select consumer");
             	 return false;
             }else{return true;}
          }else{
     			 return true;} 
	}


	
</script>
<html>
<body>
<form name="form1" id="form1" action="sendmessagelist.jsp?objectName=Message&objectEvent=Add" onsubmit="return validate()" method="post">
<table  class="dataTable table-border">

    <tr >
      <td width="10%"  class="tdTitle"  align="right"><fmt:message key="MessageTitle"/>&nbsp;</td>
      <td><input type="text" style="width:380px;" name="title" maxlength="30" id="title" value=""></td>
    </tr>
   <tr  >
      <td class="tdTitle" align="right"><fmt:message key="Content"/>&nbsp;</td>
      <td><textarea name="body" cols="80" rows="6" id="body" value=""></textarea></td>
    </tr>
    <tr  >
      <td class="tdTitle" align="right"><fmt:message key="SendMethod"/>&nbsp;</td>
      <td><input type="radio" class="noborder" name="consumerType" id="c1" value="position" onclick="changeConsumer('position')" checked>
        <fmt:message key="Position"/>
          <input type="radio" class="noborder" name="consumerType" id="c2" value="user" onclick="changeConsumer('user')">
      <fmt:message key="Personal"/></td>
    </tr>
    <tr  >
      <td class="tdTitle" align="right">是否推送消息&nbsp;</td>
      <td>
      <input type="radio" class="noborder" name="isPushMessage" id="isPushMessage1" value="N"  checked>否
      <input type="radio" class="noborder" name="isPushMessage" id="isPushMessage2" value="Y" >是
      </td>
    </tr>
    <tr  >
      <td class="tdTitle" align="right"><fmt:message key="Sendto"/>&nbsp;</td>
      <td>
      	<div id="positionDiv">
	  		<input type="checkBox" class="noborder" name="allBox" id="a1" onClick="selAll('a1','positions')" ><fmt:message key="SelectAll"/>
	  	<br>
	  		<c:forEach items="${positions}" var="p" varStatus="status">
	  			<c:if test="${status.count%5==0}"><br></c:if>
	  			<input type="checkbox" class="noborder" name="positions" id="p" value="<c:out value="${p.positionId}"/>"><c:out value="${p.positionNameI18N}"/>&nbsp;&nbsp;
	  			
	 		</c:forEach>
	  	</div>
	  	<div id="userDiv" style="display:none;">
	  		
	  				<input type="checkBox" class="noborder" name="allBox2" id="a2" onClick="selAll('a2','users')"><fmt:message key="SelectAll"/>
	  				<br>
	  				<c:forEach items="${users}" var="u" varStatus="status">
	  					<c:if test="${status.count%8==0}"><br></c:if>
	  					<input type="checkbox" class="noborder" name="users" id="u" value="<c:out value="${u.userId}"/>"><c:out value="${u.userNameI18N}"/>&nbsp;&nbsp;
	  
	  				</c:forEach>
	  				
	  	</div>
	  </td>
    </tr>
    <tr  >
      <td colspan="2" align="center">
      	<button type="submit" class="btn blue" ><fmt:message key="Save"/></button>
		<button type="button" onclick="window.location.href='sendmessagelist.jsp?objectName=Message&objectEvent=QuerySend&userId=<c:out value="${username}"/>'"  class="btn default"><fmt:message key="Back"/></button>
		
    </tr>
    <c:if test="${result=='success'}">
        <tr  >
      <td colspan="2" align="center">
        <font color="red"><fmt:message key='Operation_Success'/></font>
      </td>
    </tr>
    </c:if>
  </table>
</form>

</body>
</html>
