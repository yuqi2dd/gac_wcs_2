<%@include file="/base/web_engine.jsp" %>
<script>
try{
 	 top.executePrivateAction();
 	 
 	 var w=top.Ext.getCmp('infoWindowTop');
 	 setTimeout("w.close();top.stopWaitWindow();",2000);  
 	 
 	 
}catch(e){
	
}
</script>