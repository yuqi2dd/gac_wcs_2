var countLev=0;
var stackArr=new Array();
var curPos=0;
var storeTds=new Array();
var storeTds_index=0;
function checkXML(xml_str)
{
	
	 var _xmlDoc_Check = new ActiveXObject("Microsoft.XMLDOM");
   
  _xmlDoc_Check.async=false;
  _xmlDoc_Check.validateOnParse=true;
   //var flag=_xmlDoc_Check.load("test_aps_config.xml");
 
 var flag= _xmlDoc_Check.loadXML(xml_str);  
           
   var objRootNode =  _xmlDoc_Check.documentElement;
  // _xmlDoc_Check.setProperty("SelectionNamespaces", 'xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"');
  // if(flag)
   //{ 
   //	objRootNode.setAttribute("xmlns:xsi","http://www.w3.org/2001/XMLSchema-instance");
   // objRootNode.setAttribute("xsi:noNamespaceSchemaLocation","config.xsd");
  // }
  
  //alert(_xmlDoc_Check.xml);
   var nParseError =  _xmlDoc_Check.parseError.errorCode;       
   var cReturnHtml =  ""  ;

      if (nParseError!=0)
          {                         
            cReturnHtml =  cReturnHtml  +  "code:"  +  _xmlDoc_Check.parseError.errorCode  +  "\n"; 
            cReturnHtml =  cReturnHtml  +  "reason:" + _xmlDoc_Check.parseError.Reason  + "\n";  
            cReturnHtml =  cReturnHtml  +  "reason string:"  +  _xmlDoc_Check.parseError.srcText +  "\n" ; 
            cReturnHtml =  cReturnHtml  +  "line:"  +  _xmlDoc_Check.parseError.line +  "\n"  ;
            cReturnHtml =  cReturnHtml  +  "column:"  + _xmlDoc_Check.parseError.linepos +  "\n";  
            alert(cReturnHtml);
            return false; 
          }
        else
         {         
            cReturnHtml  =  cReturnHtml +  "pass ok!" ;
            //alert(cReturnHtml);
            return true;
         }
          
}

function formXML1(tableId)
{
	 
   var rs=table1.rows;
  
   var len=rs.length;
   var cs;
   var curRow;
   var result="";
   countLev=0;
   for(var i=2;i<len;i++)
   {
      cs=rs(i).cells;
      var oldlev=countLev;
      //var iname=paraseFromStr(cs(0).innerText);
      var strs=paraseFromStr(cs(0).innerText);
      var rName=strs[1];
      var rLevel=strs[0];
    
      countLev=getLevelFromName(strs[0]);
     // alert(rName+":"+oldlev+":"+countLev+" "+result);
    // var rName=getName(iname);
      if(oldlev==countLev)
      {  //leaf node
      	  if(!isEmpty())
      	     result=result+additem(removeStack(),true,rLevel);
      	   result=result+formItem_s(rName,getValue(i),rLevel);
      	   addStack(rName);
      	   
      }
    else if(oldlev<countLev)
     {
     	//child node
     	 result=result+formItem_s(rName,getValue(i),rLevel);
     	 addStack(rName);
     }
    else   
    {//parent's brother node
    //result=result+"</"+removeStack(countLev-1)+">"; 2006-11-01
    	result=result+removeStackAll(countLev-1);
    	result=result+formItem_s(rName,getValue(i),rLevel);
    	addStack(rName);
    }

   }
 
   if(!isEmpty())
     {
     	 result=result+removeStackAll(0);
     }
   
  // alert(result);//<?xml version="1.0" encoding="GBK"?>
  result='<?xml version="1.0" encoding="GBK"?>'+" "+result;
  
 //if(window.confirm("??????"))
  //  { 
      if(checkXML(result))
      return result;
      else
      return "";
   // }
  //else
   // return "";
}
function getName(iname)
{

	 if(iname==null)
	    return "";

	var strs=iname.split("  ");
	  return  strs[1];

}
function getValue(curIndex)
{
	 var rs=table1.rows;
	 var cs=rs(curIndex).cells;
	 if(cs.length>1)
	   {
	   	  return getItemValue(cs(1));
	   }
	 return "";
}
function getItemValue(tdObj)
{
	 var nodes=tdObj.childNodes;
	 var len=nodes.length;
	 for(var i=0;i<len;i++)
	   {
	   	 if(nodes(i).type=='radio'&&nodes(i).checked)
	   	 { 
	   	 	 return nodes(i).value;
	   	 }
	   	else if(nodes(i).type=='text')
	   	{
	   		 return nodes(i).value;
	   	}
	   else
	   {
	   	 if(len==1)
	   	   return nodes(0).value;
	   }
	   }
	  return "";
	
}
function isEmpty()
{
	 if(curPos<=0)
	  return true;
	 else
	 	return false;
}
function removeStack()
{
	if(curPos==0)
	  return "";
	var iname=stackArr[--curPos];
	stackArr[curPos]=null;	
	return iname;
}
function addStack(iname)
{
	stackArr[curPos++]=iname;
}
function removeStackAll(lev)
{
	 var result="";
	 if(curPos==0)
	   return result;
	 for(var i=curPos-1;i>=lev;i--)
	 {
	 	 result=result+additem(stackArr[i],true)+" ";
	 	 stackArr[i]=null;
	 }
	 curPos=lev;
	
  return result;
}
function getLevelFromName(iname)
{
	 var levs=0;
	 for(var i=0;i<iname.length;i++)
	  {
	  	 if(iname.charAt(i)=='.')
	  	    levs++;
	  	 else if(iname.charAt(i)==' ')
	  	 {
	  	 	  return levs;
	  	 }   
	  
	  }
	  return levs;
}

function formItem(iname,ivalue,rlevel)
{
	
	var itemstr=additem(iname,false,rlevel)+ivalue+additem(iname,true,rlevel);
	return itemstr;
}
function formItem_s(iname,ivalue,rlevel)
{
	 
	 var itemstr=additem(iname,false,rlevel);
	 
	 if(ivalue!=null&&ivalue.length>=1)
	  // return itemstr+"\n"+ivalue;
	   return itemstr+ivalue;
	 return itemstr;
}
function additem(iname,end,rlevel)
{
  if(end)
	 return "</"+iname+">";
  else
  	{
  	 var attrs=findAttrByrLevel(rlevel);
  	 if(attrs!="")
  	    iname=iname+" "+attrs;
  	 return "<"+iname+">";
  	}
}
function findAttrByrLevel(rlevel){
if(rlevel==null||rlevel==""||typeof(rlevel)=='undefined')
{
  return "";
}
var attrs=document.forms[0].elements;
var i=0;
var attname="";
var attid="";
var result="";
var obj;
var levelstr;
for(i=0;i<attrs.length;i++){
 attid=attrs[i].id;
 attname=attrs[i].name;
 if(endWith(rlevel,".")){
 	levelstr=rlevel.substring(0,rlevel.length-1);
}
  if(attid.indexOf(levelstr+"_")==0)
    {
      obj=document.getElementById(attid);
      if(result!="")
          result=result+attname+"=\""+obj.value+"\" ";
      else
          result=attname+"=\""+obj.value+"\" ";
    }
}
return result;
}
function endWith(testStr,str){
if(str==null||testStr==null)
  return false;
 var lastIndex=testStr.lastIndexOf(str);
 var strIndex=str.length;
 if(lastIndex==-1)
    return false;
 if((lastIndex+strIndex)==testStr.length)
   {
  
    return true;
    }
  return false;
}
function paraseFromStr(sourceStr)
{
	if(sourceStr=="")
	  return "";
	  //alert(sourceStr);
  var strs=sourceStr.split("  ");
  var resultArr=new Array(2);
  resultArr[0]=strs[0];
  resultArr[1]=strs[1];
 // alert(strs);
  return resultArr;
}
function showTableReadOnly(tableId)
{
  // window.alert(tableId);
 var tObj=document.getElementById(tableId);
 
  if(tObj==null)
    return ;
    
  var row_num=tObj.rows.length;
  for(var i=0;i<row_num;i++)
  {  
    var trObj=tObj.rows(i);
    var col_num=trObj.cells.length;
    for(var j=0;j<col_num;j++)
     {
       var tdObj=trObj.cells(j);
       
       storeTds[storeTds_index++]=tdObj.innerHTML;
       replaceTdContent1(tdObj);
     }
  }
}

function replaceTdContent_copy(tdObj)
{
   
    if(tdObj==null||tdObj.children.length<=0)
      return;
    var chNode=tdObj.children(0);
    if(chNode.tagName!='FONT')
      {
        tdObj.innerHTML=chNode.value;
      }   
}
function replaceTdContent1(tdObj)
{
 if(tdObj==null||tdObj.children.length<=0)
      return;
      //alert("is ok");
    var chNode;
   
    var result="";
    for(var i=0;i<tdObj.children.length;i++)
     {
       chNode=tdObj.children(i);
      // alert(chNode.tagName);
      var tName=chNode.tagName;
      tName=tName.toUpperCase();
     
       if(tName=='INPUT')
          {
          	
          	// var textStr="";
          	 var cType=chNode.type;
          	 cType=cType.toLowerCase();
            if((cType=='radio'||cType=='checkbox')&&chNode.checked)
            {          	   
                 chNode.removeNode(true);
                 i=i-1;
                
            }
          else if(cType=='radio'||cType=='checkbox')
            {
               chNode.replaceAdjacentText('afterEnd',' ');
               chNode.removeNode(true);
               	 i--;
            }
          else
          	{
          		 
            	   var newNode=document.createTextNode(chNode.value);
                 chNode.replaceNode(newNode);
            }
          }
        else if(tName=='TEXTAREA'||tName=='SELECT')
        {
        	     
        	     var newNode=document.createElement("DIV");
        	     newNode.innerHTML=replaceBrForStr(chNode.value);
              //var newNode=document.createTextNode(replaceBrForStr(chNode.value));
               chNode.replaceNode(newNode);
        }
      else if(tName=='SELECT')
      {
      	  
      	   if(chNode.multiple)
      	       {
                	var teststr=getSelectedOptions(chNode);      	       
      	       	var newNode=document.createTextNode(teststr);
                chNode.replaceNode(newNode);
               }
           else
           	{   
           		 	var newNode=document.createTextNode(chNode.options[chNode.selectedIndex].getAdjacentText());
                chNode.replaceNode(newNode);
           	}
            	
      }
      else
      	{
      		 continue;
      	}
        
        
     }
  /*
    if(tdObj==null||tdObj.children.length<=0)
      return;
    var chNode=tdObj.children(0);
    var len=tdObj.children.length;
    var result="";
    var radioName="";
    var radioText="";
   
    for(var i=0;i<len;i++)
     {
       if(chNode.tagName=='input'||chNode.tagName=='INPUT')
          {
           if(chNode.type=='radio')
            {
               if(radioName=="")
                   {
                     radioName=chNode.name;
                     
                   }
               else if(radioName!=chNode.name)
               {
                   
                   radioName=chNode.name;
                   radioText=chNode.value;
                   tdObj.removeNode(true);
                   tdObj.innerText=radioText;
                   return ;
               }
               else
               {
                  
               }
                 
            } 
            var newNode=document.createTextNode(chNode.value);
            chNode.replaceNode(newNode);
          }
     }*/

}
function getSelectedOptions(selectObj)
{
	  var ops=selectObj.options;
	  var len=ops.length;
	  var result="";
	  for(var i=0;i<len;i++)
	    {
	    	 if(ops[i].selected)
	    	 {
	    	  result=result+selectObj.getAdjacentText('afterEnd')+"\n";
	    	 }
	    }
	  return result;
}
function restoreTdContent(tableId)
{
    var tObj=document.getElementById(tableId);
  var curIndex=storeTds_index;
  if(tObj==null)
    return ;
  var row_num=tObj.rows.length;
  for(var i=0;i<row_num;i++)
  {  
    var trObj=tObj.rows(i);
    var col_num=trObj.cells.length;
    for(var j=0;j<col_num;j++)
     {
       var tdObj=trObj.cells(j);
       //storeTds[storeTds_index++]=tdObj.innerHTML;
      
       tdObj.innerHTML=storeTds[storeTds_index-curIndex];
       curIndex--;
     
     }
  }
  storeTds_index=0;
}
function replaceBrForStr(value)
{
  var reStr=value;
  while(reStr.indexOf('\n')!=-1)
  {
     reStr=reStr.replace('\n','<br>');
  }
 return reStr;
}