<%@include file="/base/web_engine.jsp" %>
<script>
try{
window.opener.top.startWaitWindow();
var cmd='getNextTask';
var tabArray=new Array();
window.opener.top.setPrivateAction(cmd,tabArray);
window.opener.top.executePrivateAction();
window.opener.top.stopWaitWindow();
//window.opener.location.reload();
window.close();	 
}catch(e){
	
}
</script>