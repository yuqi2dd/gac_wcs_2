<%@include file="/base/web_engine.jsp" %>
<script>
try{
 //    top.documnet.tree.location,reload();
 //    var _parentWin = window.opener;
 //	 window.opener.location.reload(); 
 	window.opener.refrashIFrame();
 	window.opener.location.reload(); 
 	window.close();	 
}catch(e){
	
}
</script>