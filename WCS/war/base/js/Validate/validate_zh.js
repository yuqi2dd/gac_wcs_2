var MSGS ={
  'int' : ' 不是整数',
  AN: '不允许输入中文',
  Number: ' 不是数字',
  Double: ' 不是小数',
  Require: ' 不能为空',
  DateTime: '日期时间格式不正确',
  Date:'日期格式不正确！',
  Currency: '货币格式不正确!',
  SafeString:'密码不符合安全规则(8-20位数字、字母、特殊字符三种混合组合)',
  Repeat:'两次密码不一致',
  Mobile:'手机号码不正确',
  Phone:' 电话号码不正确',
  Zip:'  邮政编码格式不正确',
  Email:'电邮格式不正确',
  Range:'不正确',
  Decimal:'请输入两位小数，如：0.10',
  IdCard:'位数必须为18位',
  string:' 不能为空',
  CompStr:'输入值太长,1个中文=3个字节',
  CompStrMaxMin:'输入值长度不符合要求',
  EDBC_ch:'输入值太长,1个中文=2个字节,且必须+2位中文标志',
  NOT_ch:'不允许输入中文'
};
var canPass=true;
 var Validator = {
	'int' : /^[-\+]?\d+$/,
	number : /^[-\+]?\d+(\.\d+)?$/,
    Decimal: /^[0]{1}[.]{1}(\d){1,2}$/,
	Require : /.+/,
	string : /.+/,
	Email : /^\w+([-+.]\w+)*@\w+([-.]\w+)*\.\w+([-.]\w+)*$/,
	Phone : /^((\(\d{2,3}\))|(\d{3}\-))?(\(0\d{2,3}\)|0\d{2,3}-)?[1-9]\d{6,7}(\-\d{0,4})?$/,
	Mobile : /^((\(\d{2,3}\))|(\d{3}\-))?13\d{9}$/,
	Url : /^http:\/\/[A-Za-z0-9]+\.[A-Za-z0-9]+[\/=\?%\-&_~`@[\]\':+!]*([^<>\"\"])*$/,
	IdCard : "this.IsIdCard(value)",
	Currency : /^\d+(\.\d+)?$/,
	Number : /^\d+$/,
	AN: /^[A-Za-z0-9 -]+$/,
	Zip : /^[0-9]\d{5}$/,
	QQ : /^[1-9]\d{4,8}$/,
	Integer : /^[-\+]?\d+$/,
	Double : /^[-\+]?\d+(\.\d+)?$/,
	English : /^[A-Za-z]+$/,
	Chinese :  /^[\u0391-\uFFE5]+$/,
	Username : /^[a-z]\w{3,}$/i,
	UnSafe : /^(([A-Z]*|[a-z]*|\d*|[-_\~!@#\$%\^&\*\.\(\)\[\]\{\}<>\?\\\/\'\"]*)|.{0,7})$|\s/,
	IsSafe : function(str){ var ls=0;if(str.match(/([a-zA-Z])+/)){ ls++;} if(str.match(/([0-9])+/)){ ls++; } if(str.match(/[-_\~!@#\$%\^&\*\.\(\)\[\]\{\}<>\?\\\/\'\"]+/)){ls++; }if (str.length < 21 && str.length > 7){ls++;} return ls==4;},
	//IsSafe : function(str){return !this.UnSafe.test(str);},
	SafeString : "this.IsSafe(value)",
	Filter : "this.DoFilter(value, getAttribute('accept'))",
	Limit : "this.limit(value.length,getAttribute('min'),  getAttribute('max'))",
	LimitB : "this.limit(this.LenB(value), getAttribute('min'), getAttribute('max'))",
	Date : "this.IsDate(value,getAttribute('format'))",
	CompStr:"this.isCompStr(value,getAttribute('maxLength'))",
	CompStrMaxMin:"this.isCompStrMaxMin(value,getAttribute('maxLength'),getAttribute('minLength'))",
	EDBC_ch:"this.isEDBC_ch(value,getAttribute('maxLength'))",
	NOT_ch:"this.isNotCh(value)",
	DateTime : "this.IsDate(value, getAttribute('format'))",
	Repeat : "value == document.getElementsByName(getAttribute('to'))[0].value",
	Range : "getAttribute('min') <= (value|0) && (value|0) <= getAttribute('max')",
	Compare : "this.compare(value,getAttribute('operator'),getAttribute('to'))",
	Custom : "this.Exec(value, getAttribute('regexp'))",
	Group : "this.MustChecked(getAttribute('name'), getAttribute('min'), getAttribute('max'))",
	ErrorItem : [document.forms[0]],
	ErrorMessage : ["以下原因导致提交失败:\t\t\t\t"],
	Validate : function(theForm, mode){
		var obj = theForm || event.srcElement;
		var count = obj.elements.length;
		this.ErrorMessage.length = 1;
		this.ErrorItem.length = 1;
		this.ErrorItem[0] = obj;

		for(var i=0;i<count;i++){
			with(obj.elements[i]){
				var _dataType = getAttribute("dataType");
				var showName = getAttribute("showName");
				if(typeof(_dataType) == "object" || typeof(this[_dataType]) == "undefined")  continue;
				this.ClearState(obj.elements[i]);
				if(getAttribute("require") == "false" && value == "") continue;
				switch(_dataType){
					case "IdCard":
					case "Date" :
					case "DateTime"  :
					case "Repeat" :
					case "Range" :
					case "Compare" :
					case "Custom" :
					case "Group" : 
					case "Limit" :
					case "LimitB" :
					case "SafeString" :
					case "Filter" :
					case "CompStr":
					case "CompStrMaxMin":
					case "EDBC_ch":
					case "NOT_ch":
						if(!eval(this[_dataType]))	{
						   if(showName==null)
						      showName="";
						   if(getAttribute("msg")==null)
						      {						   
						         this.AddError(i, showName + MSGS[_dataType]);
						      }
						   else
						      {
						          this.AddError(i, showName+getAttribute("msg"));
						       }
						   
						    /*
						    if(getAttribute("msg")){
						       this.AddError(i, getAttribute("msg"));
						    }else if(_dataType == "IdCard"){
						       this.AddError(i,showName +" ");
						    }*/
						}
						break;
					default :
						if(!this[_dataType].test(value)){
						    if(showName==null||showName.length<0)
						       showName="";
						    if(getAttribute("msg")==null)
						      this.AddError(i, showName + MSGS[_dataType]);
						   else
						      this.AddError(i,showName+getAttribute("msg"));
						  
						}
						break;
				}
			}
		}
		if(this.ErrorMessage.length > 1){
			mode = mode || 1;
			var errCount = this.ErrorItem.length;
			switch(mode){
			case 2 :
				for(var i=1;i<errCount;i++)
					this.ErrorItem[i].style.color = "red";
			case 1 :
				alert(this.ErrorMessage.join("\n"));
				this.ErrorItem[1].focus();
				break;
			case 3 :
				for(var i=1;i<errCount;i++){
				try{
					var span = document.createElement("SPAN");
					span.id = "__ErrorMessagePanel";
					span.style.color = "red";
					this.ErrorItem[i].parentNode.appendChild(span);
					span.innerHTML = this.ErrorMessage[i].replace(/\d+:/,"*");
					}
					catch(e){alert(e.description);}
				}
				this.ErrorItem[1].focus();
				break;
			case 4 :
				for(var i=1;i<errCount;i++){
				try{
					var span = document.createElement("SPAN");
					span.id = "__ErrorMessagePanel";
					span.style.color = "red";
					this.ErrorItem[i].parentNode.appendChild(span);
					span.innerHTML = this.ErrorMessage[i].replace(/\d+:/,"");
					}
					catch(e){alert(e.description);}
				}
				this.ErrorItem[1].focus();
				break;
			default :
				alert(this.ErrorMessage.join("\n"));
				break;
			}
			return false;
		}
		return true;
	},
	limit : function(len,min, max){
		min = min || 0;
		max = max || Number.MAX_VALUE;
		return min <= len && len <= max;
	},
	LenB : function(str){
		return str.replace(/[^\x00-\xff]/g,"**").length;
	},
	ClearState : function(elem){
		with(elem){
			if(style.color == "red")
				style.color = "";
			var lastNode = parentNode.childNodes[parentNode.childNodes.length-1];
			if(lastNode.id == "__ErrorMessagePanel")
				parentNode.removeChild(lastNode);
		}
	},
	AddError : function(index, str){
		this.ErrorItem[this.ErrorItem.length] = this.ErrorItem[0].elements[index];
		this.ErrorMessage[this.ErrorMessage.length] = this.ErrorMessage.length + ":" + str;
	},
	Exec : function(op, reg){
		return new RegExp(reg,"g").test(op);
	},
	compare : function(op1,operator,op2){
		switch (operator) {
			case "NotEqual":
				return (op1 != op2);
			case "GreaterThan":
				return (op1 > op2);
			case "GreaterThanEqual":
				return (op1 >= op2);
			case "LessThan":
				return (op1 < op2);
			case "LessThanEqual":
				return (op1 <= op2);
			default:
				return (op1 == op2);            
		}
	},
	MustChecked : function(name, min, max){
		var groups = document.getElementsByName(name);
		var hasChecked = 0;
		min = min || 1;
		max = max || groups.length;
		for(var i=groups.length-1;i>=0;i--)
			if(groups[i].checked) hasChecked++;
		return min <= hasChecked && hasChecked <= max;
	},
	DoFilter : function(input, filter){
return new RegExp("^.+\.(?=EXT)(EXT)$".replace(/EXT/g, filter.split(/\s*,\s*/).join("|")), "gi").test(input);
	},
	IsIdCard : function(number){
		var date, Ai;
		var verify = "10x98765432";
		var Wi = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2];
		var area = ['','','','','','','','','','','','??','??','??','??','???','','','','','','??','??','???','','','','','','','','??','??','??','??','??','??','??','','','','??','??','??','??','??','??','','','','??','??','??','??','??','','','','','','','??','??','??','??','??','','','','','','??','','','','','','','','','','??','??','','','','','','','','','??'];
		var re = number.match(/^(\d{2})\d{4}(((\d{2})(\d{2})(\d{2})(\d{3}))|((\d{4})(\d{2})(\d{2})(\d{3}[x\d])))$/i);
		if(re == null) return false;
		if(re[1] >= area.length || area[re[1]] == "") return false;
		if(re[2].length == 12){
			Ai = number.substr(0, 17);
			date = [re[9], re[10], re[11]].join("-");
		}
		else{
			Ai = number.substr(0, 6) + "19" + number.substr(6);
			date = ["19" + re[4], re[5], re[6]].join("-");
		}
		if(!this.IsDate(date, "ymd")) return false;
		var sum = 0;
		for(var i = 0;i<=16;i++){
			sum += Ai.charAt(i) * Wi[i];
		}
		Ai +=  verify.charAt(sum%11);
		return (number.length ==15 || number.length == 18 && number == Ai);
	},
	isNotCh:function(vStr){
		if(vStr==null||typeof(vStr)=="undefined"){
			return true;
		}
		for(var i=0;i<vStr.length;i++)
	  {
		str=vStr.substring(i,i+1);
		if(str>"~")  //判断是否双字节 
      return true;
	  }
	  return false;
 }
	,
	isEDBC_ch:function(op,maxNum){
			if(op==null||typeof(op)=="undefined"){
			return true;
		}
			maxNum = maxNum || Number.MAX_VALUE;
			var str,Num = 0;
        var chCount=0;
        var chCur=false;
	for(var i=0;i<op.length;i++)
	{
		str=op.substring(i,i+1);
		if(str<="~")  //判断是否双字节 
		{
			Num+=1;
      if(chCur)
         {
          chCur=false;
         }
		}	
		else
		{
       if(!chCur)
          {
           chCur=true;
           chCount=chCount+2;
          }
			Num+=2;
		}	
	}	
	return (Num+chCount)<=maxNum;
	}
	,
	isCompStr:function(op,maxNum){
		if(op==null||typeof(op)=="undefined"){
			return true;
		}
		
		maxNum = maxNum || Number.MAX_VALUE;
		
		var str,Num=0;
	  for(var i=0;i<op.length;i++)
	 {
		str=op.substring(i,i+1);
		if(str<="~")  //判断是否双字节 
		{
			Num+=1;
		}	
		else
		{
			Num+=3;
		}	
	  }	
	  return Num<=maxNum;
	},
	isCompStrMaxMin:function(op,maxNum,minNum){
		if(op==null||typeof(op)=="undefined"){
			return true;
		}
		
		minNum = minNum || Number.MAX_VALUE;
		
		var str,Num=0;
	  for(var i=0;i<op.length;i++)
	 {
		str=op.substring(i,i+1);
		if(str<="~")  //判断是否双字节 
		{
			Num+=1;
		}	
		else
		{
			Num+=3;
		}	
	  }	
	  return Num>=minNum&this.isCompStr(op,maxNum);
	},
	IsDate : function(op, formatString){
		formatString = formatString || "ymd";
		var m, year, month, day,hh,mm,ss;
		
		switch(formatString){
			case "ymd" :
				m = op.match(new RegExp("^((\\d{4})|(\\d{2}))([-./])(\\d{1,2})\\4(\\d{1,2})$"));
				if(m == null ) return false;
				day = m[6];
				month = m[5]*1;
				year =  (m[2].length == 4) ? m[2] : GetFullYear(parseInt(m[3], 10));
				break;
		   case "yyyymmdd" :
				m = op.match(new RegExp("^((\\d{4})|(\\d{2}))(\\d{1,2})\\4(\\d{1,2})$"));
				if(m == null ) return false;
				day = m[6];
				month = m[5]*1;
				year =  (m[2].length == 4) ? m[2] : GetFullYear(parseInt(m[3], 10));
				break;
			case "dmy" :
				m = op.match(new RegExp("^(\\d{1,2})([-./])(\\d{1,2})\\2((\\d{4})|(\\d{2}))$"));
				if(m == null ) return false;
				day = m[1];
				month = m[3]*1;
				year = (m[5].length == 4) ? m[5] : GetFullYear(parseInt(m[6], 10));
				break;
			case "ymd hms":
			    m = op.match(new RegExp("^((\\d{4})|(\\d{2}))([-./])(\\d{1,2})\\4(\\d{1,2}) (\\d{1,2}):(\\d{1,2}):(\\d{1,2})$"));
				if(m == null ) return false;
				day = m[6];
				month = m[5]*1;
				year =  (m[2].length == 4) ? m[2] : GetFullYear(parseInt(m[3], 10));
				hh = m[7];
				mm = m[8];
				ss = m[9];
				//var tti=day+"D"+month+"M"+year+"Y"+hh+":"+mm+":"+ss;
				//window.alert(tti);
				//return false;
				break;
			default :
				break;
		}
		if(!parseInt(month)) return false;
		month = month==0 ?12:month;
		var date = new Date(year, month-1, day);
        return (typeof(date) == "object" && year == date.getFullYear() && month == (date.getMonth()+1) && day == date.getDate());
		function GetFullYear(y){return ((y<50 ? "20" : "19") + y)|0;}
	},
	IsDate2 : function(op, formatString){
		formatString = formatString || "ymd";
		var m, year, month, day,hh,mm,ss;
		
		switch(formatString){
			case "ymd" :
				m = op.match(new RegExp("^((\\d{4})|(\\d{2}))([-/])(\\d{1,2})\\4(\\d{1,2})$"));
				if(m == null ) return false;
				day = m[6];
				month = m[5]*1;
				year =  (m[2].length == 4) ? m[2] : GetFullYear(parseInt(m[3], 10));
				break;
		   case "yyyymmdd" :
				m = op.match(new RegExp("^((\\d{4})|(\\d{2}))(\\d{1,2})\\4(\\d{1,2})$"));
				if(m == null ) return false;
				day = m[6];
				month = m[5]*1;
				year =  (m[2].length == 4) ? m[2] : GetFullYear(parseInt(m[3], 10));
				break;
			case "dmy" :
				m = op.match(new RegExp("^(\\d{1,2})([-/])(\\d{1,2})\\2((\\d{4})|(\\d{2}))$"));
				if(m == null ) return false;
				day = m[1];
				month = m[3]*1;
				year = (m[5].length == 4) ? m[5] : GetFullYear(parseInt(m[6], 10));
				break;
			case "ymd hms":
			    m = op.match(new RegExp("^((\\d{4})|(\\d{2}))([-/])(\\d{1,2})\\4(\\d{1,2}) (\\d{1,2}):(\\d{1,2}):(\\d{1,2})$"));
				if(m == null ) return false;
				day = m[6];
				month = m[5]*1;
				year =  (m[2].length == 4) ? m[2] : GetFullYear(parseInt(m[3], 10));
				hh = m[7];
				mm = m[8];
				ss = m[9];
				//var tti=day+"D"+month+"M"+year+"Y"+hh+":"+mm+":"+ss;
				//window.alert(tti);
				//return false;
				break;
			default :
				break;
		}
		if(!parseInt(month)) return false;
		month = month==0 ?12:month;
		var date = new Date(year, month-1, day);
        return (typeof(date) == "object" && year == date.getFullYear() && month == (date.getMonth()+1) && day == date.getDate());
		function GetFullYear(y){return ((y<50 ? "20" : "19") + y)|0;}
	},	
	Validate2 : function(theForm, mode){
		var obj = theForm || event.srcElement;
		var count = obj.elements.length;
		this.ErrorMessage.length = 1;
		this.ErrorItem.length = 1;
		this.ErrorItem[0] = obj;

		for(var i=0;i<count;i++){
			with(obj.elements[i]){
				var _dataType = getAttribute("dataType");
				var showName = getAttribute("showName");
				if(typeof(_dataType) == "object" || typeof(this[_dataType]) == "undefined")  continue;
				this.ClearState(obj.elements[i]);
				if(getAttribute("require") == "false" && value == "") continue;
				switch(_dataType){
					case "IdCard":
					case "Date" :
					case "DateTime"  :
					case "Repeat" :
					case "Range" :
					case "Compare" :
					case "Custom" :
					case "Group" : 
					case "Limit" :
					case "LimitB" :
					case "SafeString" :
					case "Filter" :
					
						if(!eval(this[_dataType]))	{
						   
						   if(getAttribute("require") == "true"&&value!="")
						{
						             canPass=false;
						} 
						
						   if(showName==null)
						      showName="";
						   if(getAttribute("msg")==null)
						      {						   
						         this.AddError(i, showName + MSGS[_dataType]);
						      }
						   else
						      {
						          this.AddError(i, showName+getAttribute("msg"));
						       }
						    
						    /*
						    if(getAttribute("msg")){
						       this.AddError(i, getAttribute("msg"));
						    }else if(_dataType == "IdCard"){
						       this.AddError(i,showName +" ");
						    }*/
						}
						break;
					default :
						if(!this[_dataType].test(value)){
						
						   if(getAttribute("require") == "true"&&value!="")
						     {
						             canPass=false;
						      } 
						    if(showName==null||showName.length<0)
						       showName="";
						    if(getAttribute("msg")==null)
						      this.AddError(i, showName + MSGS[_dataType]);
						   else
						      this.AddError(i,showName+getAttribute("msg"));
						  
						}
						break;
				}
			}
		}
		if(this.ErrorMessage.length > 1){
			mode = mode || 1;
			var errCount = this.ErrorItem.length;
			switch(mode){
			case 2 :
				for(var i=1;i<errCount;i++)
					this.ErrorItem[i].style.color = "red";
			case 1 :
				alert(this.ErrorMessage.join("\n"));
				this.ErrorItem[1].focus();
				break;
			case 3 :
				for(var i=1;i<errCount;i++){
				try{
					var span = document.createElement("SPAN");
					span.id = "__ErrorMessagePanel";
					span.style.color = "red";
					this.ErrorItem[i].parentNode.appendChild(span);
					span.innerHTML = this.ErrorMessage[i].replace(/\d+:/,"*");
					}
					catch(e){alert(e.description);}
				}
				this.ErrorItem[1].focus();
				break;
			case 4 :
				for(var i=1;i<errCount;i++){
				try{
					var span = document.createElement("SPAN");
					span.id = "__ErrorMessagePanel";
					span.style.color = "red";
					this.ErrorItem[i].parentNode.appendChild(span);
					span.innerHTML = this.ErrorMessage[i].replace(/\d+:/,"");
					}
					catch(e){alert(e.description);}
				}
				this.ErrorItem[1].focus();
				break;
			default :
				alert(this.ErrorMessage.join("\n"));
				break;
			}
			return false;
		}
		return true;
	},
	limit : function(len,min, max){
		min = min || 0;
		max = max || Number.MAX_VALUE;
		return min <= len && len <= max;
	},
	LenB : function(str){
		return str.replace(/[^\x00-\xff]/g,"**").length;
	},
	ClearState : function(elem){
		with(elem){
			if(style.color == "red")
				style.color = "";
			var lastNode = parentNode.childNodes[parentNode.childNodes.length-1];
			if(lastNode.id == "__ErrorMessagePanel")
				parentNode.removeChild(lastNode);
		}
	},
	AddError : function(index, str){
		this.ErrorItem[this.ErrorItem.length] = this.ErrorItem[0].elements[index];
		this.ErrorMessage[this.ErrorMessage.length] = this.ErrorMessage.length + ":" + str;
	},
	Exec : function(op, reg){
		return new RegExp(reg,"g").test(op);
	},
	compare : function(op1,operator,op2){
		switch (operator) {
			case "NotEqual":
				return (op1 != op2);
			case "GreaterThan":
				return (op1 > op2);
			case "GreaterThanEqual":
				return (op1 >= op2);
			case "LessThan":
				return (op1 < op2);
			case "LessThanEqual":
				return (op1 <= op2);
			default:
				return (op1 == op2);            
		}
	},
	MustChecked : function(name, min, max){
		var groups = document.getElementsByName(name);
		var hasChecked = 0;
		min = min || 1;
		max = max || groups.length;
		for(var i=groups.length-1;i>=0;i--)
			if(groups[i].checked) hasChecked++;
		return min <= hasChecked && hasChecked <= max;
	},
	DoFilter : function(input, filter){
return new RegExp("^.+\.(?=EXT)(EXT)$".replace(/EXT/g, filter.split(/\s*,\s*/).join("|")), "gi").test(input);
	},
	IsIdCard : function(number){
		var date, Ai;
		var verify = "10x98765432";
		var Wi = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2];
		var area = ['','','','','','','','','','','','??','??','??','??','???','','','','','','??','??','???','','','','','','','','??','??','??','??','??','??','??','','','','??','??','??','??','??','??','','','','??','??','??','??','??','','','','','','','??','??','??','??','??','','','','','','??','','','','','','','','','','??','??','','','','','','','','','??'];
		var re = number.match(/^(\d{2})\d{4}(((\d{2})(\d{2})(\d{2})(\d{3}))|((\d{4})(\d{2})(\d{2})(\d{3}[x\d])))$/i);
		if(re == null) return false;
		if(re[1] >= area.length || area[re[1]] == "") return false;
		if(re[2].length == 12){
			Ai = number.substr(0, 17);
			date = [re[9], re[10], re[11]].join("-");
		}
		else{
			Ai = number.substr(0, 6) + "19" + number.substr(6);
			date = ["19" + re[4], re[5], re[6]].join("-");
		}
		if(!this.IsDate(date, "ymd")) return false;
		var sum = 0;
		for(var i = 0;i<=16;i++){
			sum += Ai.charAt(i) * Wi[i];
		}
		Ai +=  verify.charAt(sum%11);
		return (number.length ==15 || number.length == 18 && number == Ai);
	},
	IsDate : function(op, formatString){
		formatString = formatString || "ymd";
		var m, year, month, day,hh,mm,ss;
		
		switch(formatString){
			case "ymd" :
				m = op.match(new RegExp("^((\\d{4})|(\\d{2}))([-./])(\\d{1,2})\\4(\\d{1,2})$"));
				if(m == null ) return false;
				day = m[6];
				month = m[5]*1;
				year =  (m[2].length == 4) ? m[2] : GetFullYear(parseInt(m[3], 10));
				break;
			case "dmy" :
				m = op.match(new RegExp("^(\\d{1,2})([-./])(\\d{1,2})\\2((\\d{4})|(\\d{2}))$"));
				if(m == null ) return false;
				day = m[1];
				month = m[3]*1;
				year = (m[5].length == 4) ? m[5] : GetFullYear(parseInt(m[6], 10));
				break;
			case "ymd hms":
			    m = op.match(new RegExp("^((\\d{4})|(\\d{2}))([-./])(\\d{1,2})\\4(\\d{1,2}) (\\d{1,2}):(\\d{1,2}):(\\d{1,2})$"));
				if(m == null ) return false;
				day = m[6];
				month = m[5]*1;
				year =  (m[2].length == 4) ? m[2] : GetFullYear(parseInt(m[3], 10));
				hh = m[7];
				mm = m[8];
				ss = m[9];
				//var tti=day+"D"+month+"M"+year+"Y"+hh+":"+mm+":"+ss;
				//window.alert(tti);
				//return false;
				break;
			default :
				break;
		}
		if(!parseInt(month)) return false;
		month = month==0 ?12:month;
		var date = new Date(year, month-1, day);
        return (typeof(date) == "object" && year == date.getFullYear() && month == (date.getMonth()+1) && day == date.getDate());
		function GetFullYear(y){return ((y<50 ? "20" : "19") + y)|0;}
	}
 };