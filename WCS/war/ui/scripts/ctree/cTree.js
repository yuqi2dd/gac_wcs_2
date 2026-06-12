var cTree = {
	o:null,
	exp:function(idx,li){
		var show = $("#treeUL_"+idx).css("display");
		if(show == "none"){
			$("#treeIcon_"+idx+li).removeClass("treeIconExp")
			$("#treeIcon_"+idx+li).addClass("treeIcon")
			$("#treeUL_"+idx).css("display","block");
		}else{
			$("#treeIcon_"+idx+li).removeClass("treeIcon")
			$("#treeIcon_"+idx+li).addClass("treeIconExp")
			$("#treeUL_"+idx).css("display","none");
		}
		
	},
	close:function(objId){
		o = document.getElementById(objId);
		o.parentNode.style.display = "none";
		document.getElementById("framDialog").src = "";
		opener = null;
	}
}