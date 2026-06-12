<%@include file="/base/web_engine.jsp"%>
<fmt:setLocale value='${sessionScope.language }' />
<%@page contentType="text/html;charset=GBK"%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01//EN" "http://www.w3.org/TR/html4/strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<title>Workbench Collection System Home</title>
<%@ include file="/basepage/header.jsp"%>
<script>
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
	$(document).ready(function () {
		var user = "<c:out value="${param.users}"/>";
		var postion = $("#postion").val();
		var url = "<%=basePath%>base/ajaxpage.jsp?objectName=TaskMonitor&objectEvent=PostionUser&postion="+postion;
 		$.get(url, function(data){
 			if(data!=null){
 				var testJson = eval("(" + data + ")");
 	 			if(testJson.length>0){
 	 				$("#u").empty();
 	 				$("#u").append("<input type='checkBox' class='noborder' name='allBox' id='a1' onClick='selAll(\"a1\",\"userid\")' ><fmt:message key='SelectAll'/>");
 	 				var k =0;
 	 				for ( var i = 0; i < testJson.length; i++) {
 	 					var arrayUser = user.split(",");
 	 					var flag = true;
 	 					for(var j=0;j<arrayUser.length;j++){
 	 						if(arrayUser[j]==testJson[i].userId){
 	 							flag = false;
 	 						}
 	 					}
 	 					if(flag){
 	 						if(k%4==0){
 	 					    	$("#u").append("<br>");
	 	 					}
	 	 					k++;
	 	 					$("#u").append("<input type='checkbox' id='userid' name='userid' value='"+testJson[i].userId+"'/>"+testJson[i].userId+"&nbsp;&nbsp;");
	 	 				}
					}
 	 			}
 			}
 	 	});
		$("#categoryList").hover(function() {
			$(this).addClass("selected");
			$(this).children("a:eq(0)").addClass("h2-tit");
			$(this).children("ul").show();
		}, function() {
			$(this).removeClass("selected");
			$(this).children(".tit").removeClass("h2-tit");
			$(this).children("ul").hide();
		})
		
		$("#postion").change(function(){
			var postion = $("#postion").val();
			var url = "<%=basePath%>base/ajaxpage.jsp?objectName=TaskMonitor&objectEvent=PostionUser&postion="+postion;
	 		$.get(url, function(data){
	 			if(data!=null){
	 			    if(data.length==5){
	 			      $("#u").empty();
	 			    }else{
	 			    	var testJson = eval("(" + data + ")");
	 				    if(testJson.length>0){
	 	 					$("#u").empty();
	 	 					$("#u").append("<input type='checkBox' class='noborder' name='allBox' id='a1' onClick='selAll(\"a1\",\"userid\")' ><fmt:message key='SelectAll'/>");
	 	 	 				var k =0;
	 	 					for ( var i = 0; i < testJson.length; i++) {
	 	 						var arrayUser = user.split(",");
	 	 						var flag = true;
	 	 						for(var j=0;j<arrayUser.length;j++){
	 	 							if(arrayUser[j]==testJson[i].userId){
	 	 								flag = false;
	 	 							}
	 	 						}
	 	 						if(flag){
	 	 					   		if(k%4==0){
	 	 					    		$("#u").append("<br>");
	 	 					    	}
	 	 					   		k++;
	 	 					   		$("#u").append("<input type='checkbox' id='userid'name='userid' value='"+testJson[i].userId+"'/>"+testJson[i].userId+"&nbsp;&nbsp;");
	 	 						}
							}
	 	 				}
	 	 			}
	 			}
	 	 	});
		})
	});
	
	function getReturnData(rDiag){
	    var days=$("#days").val();
	    //var userid=$("#userid").val();
	    var userid = document.getElementsByName("userid");
        var userchack=false;
        for(var i = 0; i < userid.length ; i++){
           if(userid[i].checked){
           	userchack=true;
           }
        }  
        var remark=$("#remark").val();
	    var users=$("#users").val();
	    if (!userchack){
	      	alert("Please chose user!");
	    	return false;
	    }
	    if (days.length==0){
	      	alert("Please add collection days!");
	    	return false;
	    }else{
	    	var reg = new RegExp("^[0-9]*$");
	    	if(!reg.test(days)){
	    	      alert("Please input number!");
	    	      return false;
	    	}
	    }
	    if (remark.replace(/[^\x00-\xff]/g, '__').length>600){
	      	alert("remark cannot more than 300 Chinese character");
	    	return false;
	    }
		form1.submit();
		rDiag.type="SUBMIT";
	}
	
</script>
</head>
<!-- END HEAD -->
<!-- BEGIN BODY -->
<body>
	<div class="page-content" style="padding:0px;">
		<!-- BEGIN portlet -->
		<div class="portlet colors">
			<!-- BEGIN Category Title-->

			<!-- END Category Title-->
			<div class="portlet-row">
				<!-- TASK LIST BEGIN -->
<div id="test"></div>
				<form id="form1" name="form1" method="post" action="entrustmentset.jsp?objectName=TaskEntrustment&objectEvent=EntrustmentSave">
				<input type="hidden" name="taskid" value="<c:out value ="${param.taskid}"/>">
				<input type="hidden" id="users" name="users" value="<c:out value ="${param.users}"/>">
					<table width="516" border="0">
						<tr>
							<td width="104" height="42" align="center"><fmt:message key="Position"/></td>
							<td width="150"><label for="textfield"></label>
								<select id="postion" name="postion" style="width:200px" size="1">
									<c:forEach items="${positionList}" var="positionList">
										<option value="<c:out value ="${positionList.POSITION_ID}"/>">
										<c:out value="${positionList.POSITION_NAME}" /></option>
									</c:forEach>
								</select>
							</td>
						</tr>
						<tr>
							<td width="104" height="42" align="center"><fmt:message key="User1"/></td>
							<td width="150" id="u"><label for="textfield"></label>
								
							</td>
						</tr>
						<tr>
							<td height="28" align="center"><fmt:message key="EscrowDays"/></td>
							<td><input type="text" size="28" name="days" id="days" />
							</td>
						</tr>
						<tr>
							<td height="106" align="center"><fmt:message key="memo"/></td>
							<td><textarea name="remark" id="remark" cols="50"
									rows="5"></textarea></td>
						</tr>
					</table>

				</form>
				<!-- Pager bat END -->
				<!-- END PAGE -->
			</div>
		</div>
		<!-- END CONTAINER -->
		<script>
	      jQuery(document).ready(function() {    
	         var t = "<c:out value="${type}"/>";
	         if(t=="EntrustmentSave"){
	         	var page = "entrustmentQuery.jsp?objectName=TaskEntrustment&objectEvent=PreQuery";
	        	parent.closeDialogRefresh(page);
	         }
	      });
	    </script>
</body>
<!-- END BODY -->
</html>

