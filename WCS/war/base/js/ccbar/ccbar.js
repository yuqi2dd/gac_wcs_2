/**
 * ccbar js api
 * date:2019-01-16
 * version:1.04
 */

/**
 * 自定义事件,提供addEvent,addEvents,emitEvent,removeEvent,removeEvents来实现简单的自定义事件监听和触发
 */
var EventTarget = function() { this._listener = {}; };
EventTarget.prototype = {
    constructor: this,
    addEvent: function(type, fn) { if (typeof type === "string" && typeof fn === "function") { if (typeof this._listener[type] === "undefined") { this._listener[type] = [fn] } else { this._listener[type].push(fn) } } return this },
    addEvents: function(obj) { obj = typeof obj === "object" ? obj : {}; var type; for (type in obj) { if (type && typeof obj[type] === "function") { this.addEvent(type, obj[type]) } } return this },
    fireEvent: function(type) { if (type && this._listener[type]) { var events = { type: type, target: this }; for (var length = this._listener[type].length, start = 0; start < length; start += 1) { var handlerArgs = Array.prototype.slice.call(arguments, 1);
                this._listener[type][start].call(this, events) } } return this },
    emitEvent: function(type) { var self = this; if (type && this._listener[type]) { var events = { type: type, target: this }; 
    for (var length = this._listener[type].length, start = 0; start < length; start += 1) {
        var handlerArgs = Array.prototype.slice.call(arguments, 1);
        ccbarDebugger('触发'+type+'事件#'+start+'类型为'+ typeof(this._listener[type][start]));
        try{ this._listener[type][start].apply(self, handlerArgs) }catch(e){console.log(e)}
     } 
     } return this 
    },
    fireEvents: function(array) { if (array instanceof Array) { for (var i = 0, length = array.length; i < length; i += 1) { this.fireEvent(array[i]) } } return this },
    removeEvent: function(type, key) { var listeners = this._listener[type]; if (listeners instanceof Array) { if (typeof key === "function") { for (var i = 0, length = listeners.length; i < length; i += 1) { if (listeners[i] === listener) { listeners.splice(i, 1); break } } } else { if (key instanceof Array) { for (var lis = 0, lenkey = key.length; lis < lenkey; lis += 1) { this.removeEvent(type, key[lenkey]) } } else { delete this._listener[type] } } } return this },
    removeEvents: function(params) { if (params instanceof Array) { for (var i = 0, length = params.length; i < length; i += 1) { this.removeEvent(params[i]) } } else { if (typeof params === "object") { for (var type in params) { this.removeEvent(type, params[type]) } } } return this }
};
var ccbarEvent = new EventTarget();

/**
 * [ccbarRequestSend ccbar请求发送方法]
 * @param  {String} url             [请求路径]
 * @param  {Object} sendData        [发送的请求数据对象]
 * @param  {Function} successCallback [成功的回调函数]
 * @param  {Object} option          [额外的参数对象]
 */
function ccbarRequestSend(url, sendData, successCallback, option, noLongpolling) {
    var defaultOpts = {
        dataType: 'jsonp',
        jsonp: "callbackFunc",
        contentType: "application/x-www-form-urlencoded; charset=GBK",
        url: url,
        data: sendData,
        timeout: 5000, //5秒超时
        success: function(result) {
            try {
                if (successCallback && $.isFunction(successCallback)) { successCallback(result) }
            } catch (e) {
                console.log('ccbarRequestSend error', e)
            }
            if (!result.state || (result.data && result.data.code == 'Fail')) {
                ccbarDebugger('请求失败:' + result.data.content || result.msg);
                var msgTips = result.data.content || result.msg
                if(msgTips) tipsMsg(msgTips)
            }
        },
        error: function(XMLHttpRequest, textStatus, errorThrown) {

            var errorText = '';
            if (textStatus === 'timeout') {
                errorText = '请求超时,请检查网络!';
                if (sendData.cmdJson && JSON.parse(sendData.cmdJson).messageId) {
                    errorText = '[' + JSON.parse(sendData.cmdJson).messageId + ']请求超时,请检查网络!'
                }
            } else if (XMLHttpRequest.status === 0) {
                console.error('ajax在完成之前请求已经被取消(ajax请求没有发出)');
            } else if (XMLHttpRequest.status == 404) {
                errorText = '链接' + this.url + '不存在!';
            } else if (XMLHttpRequest.status == 500) {
                errorText = '功能异常[error:500],请与管理员联系!';
            } else if (textStatus === 'parsererror') {
                errorText = '请求异常,数据格式有误！';
            } else if (textStatus === 'abort') {
                errorText = this.url + '请求中止!';
            } else {
                errorText = XMLHttpRequest.responseText;
            }
            var errType = 'request ' + textStatus;
            try {if(textStatus!='parsererror') tipsMsg('发送ccbar请求,' + errorText); } catch (e) { console.log("ccbarRequestSend", e); }
            var errorMsg = 'ccbarRequestSend ' + errType + ',textStatus=' + textStatus + ',status=' + XMLHttpRequest.status + ',readyState=' + XMLHttpRequest.readyState + ',url=' + url
            CallControl.log(errorMsg);
        },
        complete: function() {
            try {
                CallControl.setting.complete && CallControl.setting.complete();
            } catch (e) {

            }
        },
        beforeSend: function() {
            try {
                CallControl.setting.beforeSend && CallControl.setting.beforeSend();
            } catch (e) {}
        }
    };
    var finalOpts = $.extend({}, defaultOpts, $.isPlainObject(option) && option);
    $.ajax(finalOpts);
}

function jsonpCcbarCallback(result) {}
var _ccbarDebug = false;

function ccbarDebugger(msg) {
    if (_ccbarDebug) {
        console.log(new Date().format('yyyy-MM-dd hh:mm:ss'),msg);
    }
}
var ccbar_config = {
    command: {
        'heartbeat': 'cmdHeartBeat', //心跳
        'logon': 'cmdLogin', //签入
        'logoff': 'cmdLogout', //签出
        'agentNotReady': 'cmdNotReady', //忙
        'agentReady': 'cmdReady', //闲
        'workNotReady': 'cmdWorkNotReady', //话后整理
        'workReady': 'cmdWorkReady', //完成话后整理
        'makeCall': 'cmdMakeCall', //外呼
        'answerCall': 'cmdAnswerCall', //应答
        'clearCall': 'cmdClearCall', //挂机
        'holdCall': 'cmdHoldCall', //保持
        'unholdCall': 'cmdRetrieveCall', //恢复
        'sstransfer': 'cmdTransferCall', //转移
        'consultation': 'cmdConsultCall', //咨询
        'conference': 'cmdConferenceCall', //三方通话
        'listenCall': 'cmdMonitorCall', //监听
        'startMonitor': 'cmdStartMonitorCall', //开始监听
        'stopMonitor': 'cmdStopMonitorCall', //结束监听
        'skillGroupInfo': 'cmdSkillGroupInfo', //技能组信息
        'startInvent': 'cmdInterventCall', //强插
        'stopInvent': 'cmdStopInterventCall', //结束强插
        'changeAgentStatus': 'cmdChangeAgentStatus', //改变坐席状态
        'consultIVR': 'cmdConsultIVR', //转IVR
        'getAgentInfo': 'cmdGetAgentInfo'
    },
    agentStatus: {
        'IDLE': { name: '空闲' },
        'ALERTING': { name: '振铃' },
        'TALK': { name: '通话中' },
        'BUSY': { name: '繁忙' },
        'LOGOFF': { name: '登出' },
        'OCCUPY': { name: '预占' },
        'WORKNOTREADY': { name: '话后处理中' },
        'HELD': { name: '保持' },
        'CONFERENCED': { name: '三方' },
        'CONSULTED': { name: '咨询' },
        'MONITORED': { name: '监听' }
    },
    message: {
        'sessionTimeout': '用户登录超时',
    },
    createCause: {
        '1': '客户来电(外线呼入)',
        '2': '客户来电(IVR转入)',
        '3': '席间转移呼入',
        '4': 'IVR咨询呼入',
        '5': '席间咨询呼入',
        '6': '呼出',
        '8': '预拨号呼出',
        '9': '呼叫前转呼入',
        '10': '转移呼入',
        '14': '席间呼入'
    },
    clearCause:{
        '0':'成功',
        '1':'无人应答',
        '2':'用户忙',
        '3':'用户挂机',
        '4':'网络忙',
        '5':'空号',
        '6':'用户拒绝',
        '7':'关机',
        '8':'暂停服务',
        '9':'不在服务器',
        '10':'传真机',
        '11':'用户欠费',
        '12':'重复号码',
        '13':'电话总机',
        '14':'久叫不应',
        '99':'系统错误',
        '100':'其他错误',
        '111': '三方会议失败',
        '112': '转移操作失败',
        '113': '话机状态异常',
        '114': '外呼操作失败',
        '115': '无效的企业',
        '116': '外呼时坐席已签出',
        '117': '被系统签出',
        '999': '未定义错误'
    },
    error: {
        '000': '操作成功',
        '001': '包文格式错误',
        '002': '无效的操作请求',
        '100': '无效的技能组',
        '101': '无效的坐席工号',
        '102': '无效的坐席密码',
        '103': '无效的坐席状态',
        '104': '无效的呼叫状态',
        '105': '坐席工号已登陆',
        '106': '话机已被使用',
        '107': '外呼主显号码为空',
        '108': '无效的话机号码',
        '109': '未配置席间转移字冠',
        '110': '咨询操作失败',
        '111': '三方会议失败',
        '112': '转移操作失败',
        '113': '话机状态异常',
        '114': '外呼操作失败',
        '115': '无效的企业',
        '116': '外呼时坐席已签出',
        '117': '被系统签出',
        '118': '坐席阻塞中',
        '119': '坐席话机异常，系统自动示忙',
        '120': '超出平台最大签入坐席数限制',
        '999': '未定义错误'
    }

}

String.prototype.startWith = function(str) {
    var reg = new RegExp("^" + str);
    return reg.test(this);
}

String.prototype.endWith = function(str) {
    var reg = new RegExp(str + "$");
    return reg.test(this);
}

function cmdJson(data) {
    return {cmdJson:JSON.stringify(data)};
}

function objectAssign(originObj, extendObj) {
    return $.extend({}, originObj, extendObj)
}

var _longpollingTime = null;
var longPollingError = 0;
var isLongPolling = false;
var clearLongPollingFlag = false;
var longPollAjax = null;
var ccbarHeartbeat = null;
var timeoutLongpolling = null;
var CallControl = (function() {
    var agentCache = {
        callEvent:{},
        agentState:{},
        notify:{},
        callerList:[],
        skillGroupList:[]
    }
    var config = {
        debug: true, //是否输出日志
        url: '', //服务器地址
        entId: '', //企业id
        productId: '', //产品id
        loginKey: '', //秘钥
        agentId: '', //坐席工号
        password: '', //密码
        token: '', //md5加密的密码,优先级比password高
        dn: '', //话机
        readyMode: '', //签入后忙还是闲
        workMode: '', //工作模式
        autoAnswer: null, //自动应答
        event: {},
        layout: true
    }
    var lastMakeCall = null;

    return {
        myIp: "",
        myPort: 0,
        myAgentId: "",
        myPhoneNum: "",
        sbcAddr: '',
        callers: [],
        phoneType: '',
        isSDK: false,
        isMultiMedia: false,
        funcMask: null,
        state: null,
        workModeType: null,
        isLogoned: false,
        agentLogin: null,
        ccbarMode: null,
        voiceAgent: 'on',
        multiMediaAgent: 'on',
        inbound: "on",
        outbound: "on",
        agentState: {},
        setting: {
            beforeSend: null,
            complate: null
        },

        config: {
            agentPhones: [],
            websocket: false,
            ccbarMode: null,
            voiceAgent: null,
            multiMediaAgent: null
        },
        updateConfig:function(options){
            config = objectAssign(config,options)
        },
        getConfig:function(){
            return config;
        },
        getEventCache:function(){
            return agentCache;
        },
        getContextPath: function() {
            var path = config.url || '';
            return path;
        },
        ccbarInit: function(callback, options) {
            var defaultOpts = {
                serverIp: location.hostname || '',
                serverPort: location.port || '',
                entId: '',
                productId: '',
                loginKey: '',
                host: ''
            };
            var data = $.extend({}, defaultOpts, $.isPlainObject(options) && options);
            ccbarRequestSend(this.getContextPath() + '/yc-ccbar/AgentEvent?action=ccbarInit', cmdJson(data), function(result) {
                if (result.state == '1') {
                    CallControl.ccbarMode = result.data.ccbarMode;
                    CallControl.agentLogin = result.data.agentLogin;
                    CallControl.voiceAgent = result.data.voiceAgent;
                    CallControl.multiMediaAgent = result.data.multiMediaAgent;
                    CallControl.config = $.extend({}, CallControl.config, $.isPlainObject(result.data) && result.data)
                }
                if ($.isFunction(callback)) { callback(result); }

            }, { jsonpCallback: "jsonpCallbackInit" }, true);
        },
        /*统一签入入口*/
        logonSSO: function(logonFunc) {
            /*签入前如果是ws需要先建立链接*/
            if (CallControl.config.websocket) {
                if (CallControl.ws.ws != null && CallControl.ws.ws.readyState === WebSocket.OPEN) {
                    console.log('WebSocket opened,agent logon');
                    logonFunc && logonFunc();
                } else {
                    CallControl.ws.connect({
                        onopen: function() {
                            logonFunc && logonFunc();
                        }
                    });
                }
            } else {
                logonFunc && logonFunc();
            }
        },
        /**
         * [logon 签入]
         * 
         */
        logon: function(phoneNum, callback, option) {
            var data = { phoneNum: phoneNum, 'multiMediaSwitch': 'off', 'voiceSwitch': 'on' ,autoAnswer:config.autoAnswer,readyMode:config.readyMode};;
            data = $.extend({}, data, $.isPlainObject(option) && option);
            CallControl.logonSSO(function() {
                ccbarRequestSend(CallControl.getContextPath() + '/yc-ccbar/AgentEvent?action=login', cmdJson(data), function(result) {
                    if ($.isFunction(callback)) { callback(result); }
                    if (result.data.code == 'succ') {

                        CallControl.longPolling();

                        CallControl.sbcAddr = result.data.result.sbcAddr ? result.data.result.sbcAddr : '';
                        CallControl.phoneType = result.data.result.phoneType ? result.data.result.phoneType : 1;
                        CallControl.inbound = result.data.result.inbound;
                        CallControl.outbound = result.data.result.outbound;
                    } else {
                        ccbarDebugger("签入失败:" + result.data.content)
                        if(CallControl.config.websocket) CallControl.ws.disconnect()
                    }
                }, { jsonpCallback: "jsonpCallbackLogon" });
            });

        },
        /**
         * [sdk用签入接口]
         * @param  {String}   entId     [企业ID]
         * @param  {String}   loginKey  [登陆密钥，32位长度]
         * @param  {String}   productId [企业订购的产品，由云呼平台提供]
         * @param  {String}   agentId [账号]
         * @param  {String}   token  [密码-MD5]
         * @param  {String}   phone     [话机号]
         * @param  {Function} callback  [回调函数]
         */
        agentLogon: function(entId, loginKey, productId, agentId, token, phone, callback, dataObj) { //坐席签入事件，这个在ccbar单独应用场景中使用
            //执行回调
            var data = { };
            var config = CallControl.getConfig();
            agentId = agentId||config.agentId;
            token = token||config.token;
            phone = phone||config.dn;
            var baseObj = {
                'agentId': agentId, 'token': token, 'phoneNum': phone||config.dn, 'event': 'agentlogon',
                'multiMediaSwitch': 'off',
                'voiceSwitch': 'on' ,
                'autoAnswer':config.autoAnswer,
                'readyMode':config.readyMode,
                'entId': config.entId,
                'loginKey': config.loginKey,
                'productId': config.productId
            };
            data = $.extend({}, data, baseObj, $.isPlainObject(dataObj) && dataObj);
            var sendData = cmdJson(data)

            CallControl.beforeAgentLogon(agentId, token, phone, function(result) {
                if (result.data.code == 'succ') {
                    CallControl.config.websocket = result.data.result.websocket;
                    CallControl.logonSSO(function() {
                        ccbarRequestSend(CallControl.getContextPath() + '/yc-ccbar/AgentEvent?action=SDKLogin', sendData, function(result) {
                            if ($.isFunction(callback)) { callback(result); }
                            if (!result.data.result.websocket) {
                                CallControl.config.websocket = result.data.result.websocket;
                                CallControl.longPolling('logon');
                            }
                            if (result.data.code == 'succ') {
                                CallControl.sbcAddr = result.data.result.sbcAddr;
                                CallControl.phoneType = result.data.result.phoneType ? result.data.result.phoneType : 1;
                                CallControl.inbound = result.data.result.inbound;
                                CallControl.outbound = result.data.result.outbound;

                            } else {
                                ccbarDebugger("签入失败:" + result.data.content)
                                if(CallControl.config.websocket) CallControl.ws.disconnect()

                            }

                        }, { jsonpCallback: 'jsoncallbackSDKlogon' });
                    });
                } else {
                    callback && callback(result);
                }

            });


        },


        beforeAgentLogon: function(agentId, token, phone, callback, dataObj) {
            var data = { "entId": config.entId, "loginKey": config.loginKey, "productId": config.productId, "agentId": agentId, "token": token, "phoneNum": phone, "event": "beforeAgentLogon" };
            var switchObj = { 'multiMediaSwitch': 'off', 'voiceSwitch': 'on' };
            data = $.extend({}, data, switchObj, $.isPlainObject(dataObj) && dataObj);

            $.ajax({
                dataType: 'jsonp',
                jsonp: "callbackFunc",
                jsonpCallback: "jsonpCallbackBeforeLogin",
                contentType: "application/x-www-form-urlencoded; charset=GBK",
                url: this.getContextPath() + "/yc-ccbar/AgentEvent?action=AgentLogin",
                data: cmdJson(data),
                timeout: 5000,
                success: function(result) {
                    callback && callback(result);
                },
                error: function() {

                }
            });
        },

        longPolling: function(reload) {
            /*websocket方式*/
            if (CallControl.config.websocket) {
                if (CallControl.ws.ws == null || CallControl.ws.ws.readyState != WebSocket.OPEN) {
                    CallControl.ws.connect();
                    return;
                }
                /*http方式*/
            } else {
                reload = reload || false;
                var data = {
                    reload: reload
                };

                if (isLongPolling || longPollAjax != null) {
                    return false
                } else {
                    isLongPolling = true;
                    longPollAjax = $.ajax({
                        dataType: 'jsonp',
                        jsonp: "callbackFunc",
                        // jsonpCallback:"jsonpCallbackLongPolling",
                        contentType: "application/x-www-form-urlencoded; charset=GBK",
                        url: this.getContextPath() + "/yc-ccbar/AgentEvent?action=LongPolling",
                        data: cmdJson(data),
                        timeout: 13000, //13秒超时再重连
                        error: function(XMLHttpRequest, textStatus, errorThrown) {
                            longPollAjax = null;
                            CallControl.handelLongPollingError(XMLHttpRequest, textStatus, errorThrown);
                        },
                        success: function(result) {
                            longPollAjax = null;
                            CallControl.handelLongPollingSuccess(result)
                        },
                        complete: function(event) {
                            //超过1分钟没收到长连接,提示
                            var time = new Date();
                            if(_longpollingTime!= null && (time - _longpollingTime)>(60*1000)){
                                CallControl.longPollingTimeout && CallControl.longPollingTimeout();
                                return;
                            }
                            var readyState = event.readyState;
                            var eventMap = {
                                '0': 'UNSEND',
                                '1': 'OPENED',
                                '2': 'HEADERS_RECEIVED',
                                '3': 'LOADING',
                                '4': 'DONE'
                            }
                            var eventName = eventMap[readyState]||'未定义';
                            if(CallControl.isLogoned && readyState == '4'){//请求完成
                                CallControl.longPolling();
                            }else if(CallControl.isLogoned && readyState == '0'){//异常
                                CallControl.ccbarLongPollingRetry(true);
                            }
                        }
                    });
                }

            }
        },
        ccbarLongPollingRetry : function(){
            //计算重连时间
            var reSendTime = 500;
            if (longPollingError > 5 && longPollingError < 10) {
                reSendTime = 1500
            } else if (longPollingError > 10) {
                reSendTime = 3000
            }
            timeoutLongpolling = setTimeout(function() { debounce(CallControl.longPolling(true), 100) }, reSendTime); // 递归调用

        },
        handelLongPollingError: function(XMLHttpRequest, textStatus, errorThrown) {
            if (XMLHttpRequest.status == 200) { return }
            var errType = 'request ' + textStatus;
            try { tipsMsg('网络异常' + errType + ',error code:' + XMLHttpRequest.readyState + '--' + XMLHttpRequest.status + '--' + textStatus); } catch (e) { console.log(e); }
            isLongPolling = false;
            ++longPollingError;
            var errorMsg = 'longPolling ' + errType + ',textStatus=' + textStatus + ',status=' + XMLHttpRequest.status + ',readyState=' + XMLHttpRequest.readyState
            CallControl.log(errorMsg);

            if (textStatus == "timeout") { // 请求超时
                ccbarDebugger('timeout new longPolling,count:' + longPollingError);
            } else {
                ccbarDebugger('error new longPolling,count:' + longPollingError);
            }
            
            CallControl.ccbarLongPollingRetry(true);
            
        },
        handelLongPollingSuccess: function(result) {
            var time = new Date().getTime();
            _longpollingTime = time;

            if (!CallControl.config.websocket) { //http请求
                longPollingError = 0;
                clearLongPollingFlag = false;
                try {
                    if (result.data.code == 'succ') {
                        ccbarDebugger('ccbar longPolling succ');
                        try {
                            var results = result.data.events;
                            for (var i = 0; i < results.length; i++) {
                                try{ handel(results[i])}catch(e){console.log('ccbar handel error',e)}
                            }
                            if (clearLongPollingFlag) { longPollAjax = null;
                                isLongPolling = false;
                                console.log('取消longpolling');
                                 return false; 
                             }
                        } catch (e) {
                            CallControl.log('longpolling callback error in succ,' + String(e));
                            ccbarDebugger(e);
                        }
                    } else if (result.data.code == 'sessionTimeout') {
                        ccbarDebugger('ccbar longPolling sessionTimeout');
                        try {
                            ccbarDebugger('sessionTimeout');
                            longPollAjax = null;
                            isLongPolling = false;
                            try{CallControl.onEventSessionTimeout()}catch(e){}
                            return false;
                        } catch (e) {
                            CallControl.log('longpolling callback error in sessionTimeout,' + String(e));
                            ccbarDebugger(e);
                        }
                    } else if (result.data.code == 'fail') {
                        ccbarDebugger('ccbar longPolling fail');
                        longPollAjax = null;
                        isLongPolling = false;
                        try {
                            if (result.data.resultCode == '403') {
                                longPollAjax = null;
                                isLongPolling = false;
                                ccbarDebugger('sessionTimeout');
                                CallControl.onEventSessionTimeout(result.data);
                                return false;
                            }
                        } catch (e) {
                            CallControl.log('longpolling callback error in fail,' + String(e));
                            ccbarDebugger(e);
                        }
                    }
                    ccbarDebugger('success new longPolling');
                    isLongPolling = false;
                    CallControl.longPolling(); //重新发起
                } catch (e) {
                    ccbarDebugger('success new longPolling from catch');
                    console.log(e);
                    isLongPolling = false;
                    CallControl.longPolling(); //重新发起
                }
            } else { //websocket
                handel(result)
            }

            /*事件处理*/
            function handel(resultData) {
                var message = resultData;
                if (message == null) { return; }
                switch (message.messageId) {
                        /*坐席状态同步*/
                    case 'agentStateSync':
                        //发送状态变更事件
                        CallControl.onRespAgentState(message.cmddata);
                        ccbarEvent.emitEvent('agentStateSync', message.cmddata);
                        var state = message.cmddata.state; //坐席状态
                        CallControl.state = state;
                        CallControl.workModeType = message.cmddata.workMode;
                        CallControl.funcMask = message.cmddata.funcMask;
                        //登出
                        if (state == "LOGOUT" || state == "LOGOFF") {
                            CallControl.isLogoned == false;
                            _longpollingTime = null

                        }
                        break;
                        /*呼叫状态*/
                    case 'callEventSync':
                        ccbarDebugger("发送呼叫状态.");
                        CallControl.onRespCallEvent(message.cmddata);
                        ccbarEvent.emitEvent('callEventSync', message.cmddata);

                        break;
                        /*通知*/
                    case 'monitor':
                        ccbarEvent.emitEvent('monitor', message.cmdata);
                        break;
                    case 'notify':

                        CallControl.onRespNotify(message.cmddata);
                        var respFuncList = {
                            respLogin: 'logon',
                            respLogout: 'logoff',
                            respMakeCall: 'makecall',
                            respAnswerCall: 'answercall',
                            respClearCall: 'clearcall',
                            respReady: 'setready',
                            respNotReady: 'setnotready',
                            respWorkReady: 'workReady',
                            respWorkNotReady: 'workNotReady'
                        }

                        var respType = message.cmddata.srcMessageId;
                        ccbarEvent.emitEvent(respType, message.cmddata);
                        
                        if (respType in respFuncList) {
                            ccbarDebugger("收到长连接事件响应" + respType + "触发坐席状态事件:" + respFuncList[respType]);
                            if(!message.cmddata.agentId && message.agentId){message.cmddata.agentId = message.agentId}
                            ccbarEvent.emitEvent(respFuncList[respType], message.cmddata);
                        }

                        //签入失败,停止长连接
                        if (message.cmddata.srcMessageId == 'respLogin' && message.cmddata.result == 'Succ') {
                            CallControl.isLogoned = true;
                        }
                        if (message.cmddata.srcMessageId == 'respLogin' && message.cmddata.result == 'Fail') {
                            ccbarDebugger("签入失败");
                            clearLongPollingFlag = true;
                        }

                        if ((message.cmddata.srcMessageId == 'respLogout'&& message.cmddata.resultCode == '000')  || message.cmddata.resultCode == '101' || message.cmddata.resultCode =='117') {
                            clearLongPollingFlag = true;
                            CallControl.isLogoned = false;
                            _longpollingTime = null
                            var funcMask = CallControl.getFunc();
                            for(var i in funcMask){
                            	funcMask[i] = false;
                            }
                            funcMask['logon'] = true;
                            var resetStatus = {
                                "workMode": "all",
                                "stateDesc": "登出",
                                "notifyContent": "",
                                "state": "LOGOFF",
                                "resultDesc": null,
                                "funcMask": funcMask
                            }

                            CallControl.state = resetStatus.state;
                            CallControl.workModeType = resetStatus.workMode;
                            CallControl.funcMask = resetStatus.funcMask;
                            CallControl.onRespAgentState(resetStatus);

                        }
                        break;
                    case 'mediaEvent':
                        CallControl.onRespMediaEvent(message);
                        break;
                    case 'sessiontimeout':
                        break;
                    default:
                        ccbarDebugger('未知状态');
                }
            }
        },
        /*websocket*/
        ws: {
            retryLock:false,
            autoReconnect:true,
            ws: null,
            ip: '',
            port: '',
            lastMsg: '',
            host: '',
            init: function(ip, port, callback) {
                var tempHost = CallControl.getContextPath();
                var wshost = tempHost.replace('http', 'ws');
                CallControl.ws.host = wshost + '/yc-ccbar/ccbarws/web';
            },
            connect: function(option) {
                if (CallControl.ws.ws == null || CallControl.ws.ws.readyState != WebSocket.OPEN) {
                    var tempHost = CallControl.getContextPath();
                    if (tempHost == '') {
                        tempHost = location.origin;
                    }
                    var wshost = tempHost.replace('http', 'ws');
                    var host = wshost + '/yc-ccbar/ccbarws/web';
                    this.ws = new WebSocket(host);
                    this.ws.onmessage = CallControl.ws.handlerMessage;
                    this.ws.onopen = function(event) {
                        CallControl.ws.onopen(event);
                        option && option.onopen && option.onopen(event);
                    }

                    this.ws.onclose = CallControl.ws.onclose;
                    this.ws.onerror = CallControl.ws.onerror;
                }
            },
            disconnect: function() {
                try {
                    CallControl.ws.ws.close();
                } catch (e) {
                    console.log('ws关闭失败,', e);
                }
            },
            handlerMessage: function(message) {
                CallControl.ws.lastMsg = Date.now();
                var messageData = JSON.parse(message.data)
                if (messageData.error) {
                    try { tipsMsg(messageData.error) } catch (e) {}
                }
                CallControl.handelLongPollingSuccess && CallControl.handelLongPollingSuccess(messageData);
            },
            onopen: function(event) {
                ccbarDebugger('WebSocket opened');
            },
            onclose: function(event) {
                console.log('ws close',event)
                if(event.code!=1000){ 
                    tipsMsg && tipsMsg('话务系统websocket已断开,请检查网络尝试重新登录',3000);
                    CallControl.ws.retryLock = false;
                    CallControl.ws.retry(); return;
                }
                clearInterval(ccbarHeartbeat);
            },
            onmessage: function(message) {
                var data = JSON.parse(message.data);
                ccbarDebugger(data);
            },
            onerror: function(event) {
                ccbarDebugger('WebSocket error');
                console.log('ws error',event)
                // tipsMsg && tipsMsg('话务系统websocket出现错误,'+event.data)
                CallControl.ws.retry();
            },
            heartbeat: function() {
                if(CallControl.ws.lastMsg){
                    var time = new Date().getTime();
                    if((time-CallControl.ws.lastMsg)>(60*1000)){//超过60秒没收到消息
                        CallControl.longPollingTimeout()
                        return;
                    }
                }
                CallControl.ws.send('heartbeat', 'sendMessage', { 'cmdJson': JSON.stringify({ msgType: "heartbeat" }) });
            },
            send: function(event, action, data, callback) {
                var _data = {
                    event: event,
                    action: action
                }
                _data = $.extend({}, _data, data);

                _data = typeof(_data) == 'string' ? _data : JSON.stringify(_data)
                if (CallControl.ws.ws.readyState === WebSocket.OPEN) {
                    CallControl.ws.ws.send(_data);
                } else {
                    if (CallControl.isLogoned) {
                        CallControl.ws.connect();
                    }
                }
            },
            retry:function(){
                if(CallControl.ws.lastMsg &&  (new Date().getTime()-CallControl.ws.lastMsg)>(60*1000)){
                    CallControl.longPollingTimeout()
                    return;
                }
                if ((CallControl.ws.readyState != WebSocket.OPEN) && CallControl.ws.autoReconnect && !CallControl.ws.retryLock) {
                    CallControl.ws.retryLock = true;
                    setTimeout(function(){
                        tipsMsg && tipsMsg('话务系统websocket重连中...');
                       CallControl.ws.connect();
                    },2000);
                    
                }
            }
        },
        /*websocket end*/
        log: function(msg, succcallback) {
            return;
            msg = msg + ',timestamp=' + new Date().getTime()
            var data = { msg: msg }
            chatRequestSend(this.getContextPath() + "/yc-ccbar/ConsoleLog?action=log", cmdJson(data), function(result) {
                if (succcallback && $.isFunction(succcallback)) { succcallback(result); }
            }, {
                jsonpCallback: "jsonpCallbackSendLog",
                error: function(XMLHttpRequest, textStatus, errorThrown) {
                    if (failcallback && $.isFunction(failcallback)) { failcallback(XMLHttpRequest, textStatus, errorThrown); }
                    if (textStatus == "timeout") { // 请求超时
                        ccbarDebugger('error log timeout!');
                    }
                }
            });
        },
        sendCTICommand: function(data, succcallback, failcallback) {
            if (!data.messageId) { ccbarDebugger("发起请求失败,没有messageId"); return false; }
            ccbarRequestSend(this.getContextPath() + "/yc-ccbar/AgentEvent?action=event", cmdJson(data), function(result) {
                if (succcallback && $.isFunction(succcallback)) { succcallback(result); }
            }, {
                jsonpCallback: "jsonpCallbackSendCTICommand",
                error: function(XMLHttpRequest, textStatus, errorThrown) {
                    if (failcallback && $.isFunction(failcallback)) { failcallback(XMLHttpRequest, textStatus, errorThrown); }
                    if (textStatus == "timeout") { // 请求超时
                        ccbarDebugger(data.messageId + ' timeout!');
                    }
                }
            });
        },
        /**
         * [downloadSIP 下载sip话机]
         */
        downloadSIP: function() {
            window.open(this.getContextPath() + "/yc-ccbar/ccbar/download.jsp")
        },
        /**
         * [wakeupSIP 拉起sip话机]
         */
        wakeupSIP: function(sbcAddr) {
            if (!(this.sbcAddr)) { return; }
            if ($('#_ccbar_hiddenIfm').length == 0) {
                var iframe = '<iframe id="_ccbar_hiddenIfm" name="_ccbar_hiddenIfm" border="0" frameborder="0" width="0" height="0" style="display: none"></iframe>';
                $('body').append(iframe);
            }
            if(CallControl.phoneType == 3) _ccbar_hiddenIfm.location.href = this.sbcAddr;
        },
        /**
         * [closeSIP 关闭sip话机]
         */
        closeSIP: function() {
            if ($('#_ccbar_hiddenIfm').length == 0) {
                var iframe = '<iframe id="_ccbar_hiddenIfm" name="_ccbar_hiddenIfm" border="0" frameborder="0" width="0" height="0" style="display: none"></iframe>';
                $('body').append(iframe);
            }
            if(CallControl.phoneType == 3) _ccbar_hiddenIfm.location.href = 'yunqumicrosip://3A932DF0F2BAB4C8';
        },
        /**
         * [getFunc 获取ccbar功能按钮的状态]
         */
        getFunc: function(type) {
            if (this.funcMask == null) { return false; }
            if (type != undefined && type != null) {
                if (typeof(type) == 'string' && type in this.funcMask) {
                    return this.funcMask[type];
                } else if (typeof(type) == 'array') {
                    var tempArr = []
                    for (var i = 0; i < type.length; i++) {
                        var tempFunc = type[i] in this.funcMask ? this.funcMask[type[i]] : false;
                        tempArr.push(tempFunc);
                    }
                    return tempArr;
                }
            } else {
                return this.funcMask;
            }
        },
        /**
         * [getState 获取坐席当前状态]
         * @return {String} [坐席状态]
         */
        getState: function() {
            return this.state;
        },
        // 启动坐席话务条, 只能启动一次
        /**
         * [start 启动话务条,旧ccbar遗留接口,已废弃]
         */
        start: function(myIp, myPort) {
            this.myIp = myIp;
            this.myPort = myPort;
        },
        /**
         * [makeCall 外呼接口]
         * @param  {String}   called   [CallType为1时，被外呼的坐席工号；CallType为2时，客户电话号码]
         * @param  {String}   caller   [主叫显示号码]
         * @param  {Function} callback [回调函数]
         * @param  {String}   callType [1: 席间呼叫 2:呼外线用户(默认)]
         */
        makeCall: function(called, caller, userData, callback, callType, skillId) {
            called = (called == null || typeof called == 'undefined') ? "" : called;
            caller = (caller == null || typeof caller == 'undefined') ? "" : caller;

            var data = {
                called: called,
                caller: caller,
                userData: userData || '',
                callType: callType || 2,
                skillId: skillId || '',
                timestamp:new Date().getTime()
            };
            ccbarRequestSend(this.getContextPath() + '/yc-ccbar/CallEvent?action=Makecall', cmdJson(data), function(result) {
                if ($.isFunction(callback)) { callback(result); }
                lastMakeCall = new Date().getTime();
            }, { jsonpCallback: "jsonpCallbackMakecall" });

        },
        /**
         * [cryptMakeCall des加密外呼接口]
         * @param  {String}   called   [CallType为1时，被外呼的坐席工号；CallType为2时，客户电话号码]
         * @param  {String}   caller   [主叫显示号码]
         * @param  {Function} callback [回调函数]
         * @param  {String}   callType [1: 席间呼叫 2:呼外线用户(默认)]
         */
        cryptMakeCall: function(called, caller, userData, callback, callType, skillId) {
            called = (called == null || typeof called == 'undefined') ? "" : called;
            caller = (caller == null || typeof caller == 'undefined') ? "" : caller;

            var data = {
                called: called,
                caller: caller,
                userData: userData || '',
                callType: callType || 2,
                skillId: skillId || ''
            };
            ccbarRequestSend(this.getContextPath() + '/yc-ccbar/CallEvent?action=cryptMakecall', cmdJson(data), function(result) {
                if ($.isFunction(callback)) { callback(result); }
            }, { jsonpCallback: "jsonpCallbackCryptMakeCall" });

        },
        /**
         * [logoff 发起登出的命令]
         * @param  {Function} callback [回调函数]
         */
        logoff: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['logoff'],

            }, callback);
        },
        /**
         * [forceLogoff 强制签出坐席]
         * @param  {[type]}   agentId  [description]
         * @param  {Function} callback [description]
         * @return {[type]}            [description]
         */
        forceLogoff: function(agentId, callback) {
            var data = {
                messageId: 'cmdForceLogout',
            }
            if (agentId) {
                data.agentId = agentId
            }
            this.sendCTICommand(data, callback, {}, true);
        },
        /**
         * [workMode 变更呼叫模式]
         * @param  {String}   workMode [inbound呼入 outbound呼出 pdsbound智能外呼 all全功能]
         * @param  {Function} callback [回调函数]
         */
        workMode: function(workMode, callback) {
            var data = { workMode: workMode };
            var workModeName = {
                inbound: '呼入',
                outbound: '呼出'
            }
            if(workMode == 'all' && ('off' == CallControl['inbound'] || 'off' == CallControl['outbound'])){
                callback && callback({ state: 0, data: { content: '切换权限受限' } });
                return;
            }
            if ('off' == CallControl[workMode]) {
                callback && callback({ state: 0, data: { content: '权限受限' } });
                return;
            }
            ccbarRequestSend(this.getContextPath() + '/yc-ccbar/AgentEvent?action=workMode', cmdJson(data), function(result) {
                if ($.isFunction(callback)) { callback(result); }
            }, { jsonpCallback: "jsonpCallbackWorkMode" });
        },
        /*呼叫前判断,转移方法如果userData入参是空的时候才会执行判断,取这个方法返回的对象当userData的参数,如果方法返回false就取消发送转移命令*/
        beforeTransfer:function(called, displayNumber,callType, userData){return ''},
        /**
         * [transfer 呼叫转移]
         * @param  {String}   called        [1:被转移坐席工号 2:被转移Ivr字冠 3:被转移客户电话 4:被转移技能组ID]
         * @param  {String}   displayNumber [被转移对象的主显号码]
         * @param  {String}  skillId [被转移坐席的技能组id,非必填]
         * @param  {String}   callType      [1:呼叫座席 2:呼叫IVR 3:呼叫外线 4:技能组]
         * @param  {Object}   userData      [业务私有数据]
         * @param  {Function} callback      [回调函数]
         */
        transfer: function(called, displayNumber, callType, userData, callback) {
            this.sstransfer(called, displayNumber, callType, userData, callback);
        },

        //单步转//呼叫转移
        sstransfer: function(called, displayNumber, skillId, callType, userData, callback) {
            userData = (userData == null || typeof userData == 'undefined') ? "" : userData;
            if(userData == ''||$.isEmptyObject(userData)||userData == null){
                //判断是否符合要求
                userData = CallControl.beforeTransfer(called, displayNumber, skillId, callType);
                if(userData === false){ console.log('未满足转移条件'); return;}
            }
            this.sendCTICommand({
                messageId: ccbar_config['command']['sstransfer'],
                called: called,
                displayNumber: displayNumber,
                callType: callType,
                userData: userData,
                skillId: skillId
            }, callback);
        },
        /**
         * [consultation 咨询]
         * @param  {String}   called        [1:被转移坐席工号 2:被转移Ivr字冠 3:被转移客户电话 4:被转移技能组ID]
         * @param  {String}   displayNumber [被转移对象的主显号码]
         * @param  {String}   callType      [1:呼叫座席 2:呼叫IVR 3:呼叫外线 4:技能组]
         * @param  {Object}   userData      [业务私有数据]
         * @param  {Function} callback      [回调函数]
         */
        consultation: function(called, displayNumber, skillId, callType, userData, callback) {
            userData = (userData == null || typeof userData == 'undefined') ? "" : userData;

            this.sendCTICommand({
                messageId: ccbar_config['command']['consultation'],
                called: called,
                displayNumber: displayNumber,
                callType: callType,
                skillId: skillId,
                userData: userData
            }, callback);
        },
        /**
         * [conference 三方]
         * @param  {String}   called        [1:被转移坐席工号 2:被转移Ivr字冠 3:被转移客户电话 4:被转移技能组ID]
         * @param  {String}   displayNumber [被转移对象的主显号码]
         * @param  {String}   callType      [1:呼叫座席 2:呼叫IVR 3:呼叫外线 4:技能组]
         * @param  {Object}   userData      [业务私有数据]
         * @param  {Function} callback      [回调函数]
         */
        conference: function(userData, callback) {
            userData = (userData == null || typeof userData == 'undefined') ? "" : userData;
            this.sendCTICommand({
                messageId: ccbar_config['command']['conference'],
                // called:called,
                // displayNumber:displayNumber,
                // callType:callType,
                userData: userData
            }, callback);
        },
        /**
         * [clearCall 挂机]
         * @param  {Function} callback [回调函数]
         */
        clearCall: function(callback,userData,sender) {
            if(!CallControl.getFunc('clearcall')){return}
            if(lastMakeCall){
                var timeNow = new Date().getTime();
                if(timeNow-lastMakeCall<100){
                    console.log('在外呼后0.1秒内挂机,忽略')
                    return;
                }
            }
            var s = sender || 'JS';
            this.sendCTICommand({
                messageId: ccbar_config['command']['clearCall'],
                status: CallControl.getState(),
                timestamp:new Date().getTime(),
                sender:s
            }, callback);
        },
        /**
         * [answerCall 应答]
         * @param  {Function} callback [回调函数]
         */
        answerCall: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['answerCall'],
            }, callback);
        },
        /**
         * [agentReady 设置为就绪]
         * @param  {Function} callback [回调函数]
         */
        agentReady: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['agentReady'],
            }, callback);
        },

        /**
         * [agentNotReady 坐席示忙/设置小休]
         * @param  {String}   busyType [示忙类型 1:小休,2:会议,3:培训]
         * @param  {Function} callback [回调函数]
         */
        agentNotReady: function(busyType, callback) {
            var flag = true;
            if(typeof(CallControl.beforeSetNotReady)!='undefined'){
                flag = CallControl.beforeSetNotReady();
            }
            if(!flag) return;
            this.sendCTICommand({
                messageId: ccbar_config['command']['agentNotReady'],
                busyType: busyType || 1
            }, callback);
        },
        /**
         * [holdCall 客户话路保持]
         * @param  {Function} callback [description]
         */
        holdCall: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['holdCall'],
            }, callback);
        },
        /**
         * [unholdCall 客户话路恢复]
         * @param  {Function} callback [description]
         */
        unholdCall: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['unholdCall'],
            }, callback);
        },
        /**
         * [listenCall 监听--旧ccbar接口兼容]
         * @param  {Function} callback        [description]
         */
        listenCall: function(listenedAgentId, userData, callback) {
            this.startMonitor(listenedAgentId, userData, callback);
        },
        /**
         * [startMonitor 开始监听-被监听坐席必须处于通话状态]
         * @param  {String}   listenedAgentId [被监听的座席工号]
         * @param  {Object}   userData [业务私有数据]
         * @param  {Function} callback   [回调方法]
         */
        startMonitor: function(listenedAgentId, userData, callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['startMonitor'],
                called: listenedAgentId,
                userData: userData || ''
            }, callback);
        },
        /**
         * [stopMonitor 结束监听]
         * @param  {Function} callback [回调方法]
         */
        stopMonitor: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['stopMonitor'],
            }, callback);
        },
        /**
         * [startInvent 开始强插-被强插坐席必须处于通话状态]
         * @param  {String}   listenedAgentId [被强插的座席工号]
         * @param  {Function} callback        [回调方法]
         */
        startInvent: function(listenedAgentId, callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['startInvent'],
                called: listenedAgentId,
            }, callback);
        },
        /**
         * [stopInvent 结束强插]
         * @param  {Function} callback [回调方法]
         */
        stopInvent: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['stopInvent'],
            }, callback);
        },
        /**
         * [changeAgentStatus 班长坐席发起，强制改变普通坐席当前的状态]
         * @param  {String}   agentId    [目标坐席ID]
         * @param  {String}   actionType [操作类型：forcelogoff 强制签出 forceready 强制示闲 forcenotready强制示忙]
         * @param  {String}   reason     [改变坐席状态的原因]
         * @param  {Function} callback   [回调函数]
         */
        changeAgentStatus: function(agentId, actionType, reason, callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['changeAgentStatus'],
                called: agentId,
                actionType: actionType,
                reason: reason || ''
            }, callback);
        },
        /**
         * [heartbeat 心跳请求]
         */
        heartbeat: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['heartbeat'],
                callback: callback
            });
        },
        /**
         * [workReady 设置为完成话后整理]
         * @param  {Function} callback [回调函数]
         */
        workReady: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['workReady']
            }, callback);
        },
        /**
         * [workNotReady 设置为进入话后整理]
         * @param  {Function} callback [回调函数]
         */
        workNotReady: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['workNotReady']
            }, callback);
        },
        /**
         * [agentList 获取当前空闲坐席列表]
         * 技能组ID传空值时,返回所在坐席技能组的空闲坐席列表,和技能组列表
         * 传对应技能组ID时获取该技能组的空闲坐席列表
         * @param  {String}   skillGroupId [技能组ID]
         * @param  {Function} callback     [回调函数]
         */
        agentList: function(skillGroupId, callback) {
            var data = { "event": "agentList" };
            if (skillGroupId != undefined && skillGroupId != null) {
                data.skillGroupId = skillGroupId;
            }
            ccbarRequestSend(this.getContextPath() + "/yc-ccbar/AgentEvent?action=AgentList", cmdJson(data), function(result) {
                if ($.isFunction(callback)) { callback(result); }
            }, { jsonpCallback: 'JSONcallbackAgentList' });
        },
        /**
         * [callerList 获取当前坐席的外显号码列表]
         * @param  {Function} callback [回调函数]
         */
        callerList: function(callback) {
            var data = { "event": "callerList" };
            ccbarRequestSend(this.getContextPath() + "/yc-ccbar/AgentEvent?action=CallerList", data, function(result) {
                ccbarDebugger(result.msg);
                if (result.data.result.callers) { CallControl.callers = result.data.result.callers }
                if ($.isFunction(callback)) { callback(result); }
            }, { jsonpCallback: 'JSONcallbackCallerList' });
        },
        /**
         * 获取坐席信息
         */
        getAgentInfo: function(callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['getAgentInfo'],
            }, callback);
        },
        /**
         * [autoAnswer description]
         * @param  {[type]}   autoFlag [description]
         * @param  {Function} callback [description]
         * @return {[type]}            [description]
         */
        autoAnswer: function(autoFlag, callback) {
            var data = { "autoAnswer": autoFlag };

            ccbarRequestSend(this.getContextPath() + "/yc-ccbar/AgentEvent?action=AutoAnswer", cmdJson(data), function(result) {
                if ($.isFunction(callback)) { callback(result); }
            }, { jsonpCallback: 'JSONcallbackAutoAnswer' });
        },
        /**
         * [consultIVR description]
         * @param  {[type]}   called   [流程号,电销任务直接填 '' ]
         * @param  {[type]}   source   [来源,电销任务填写 task ]
         * @param  {[type]}   userData [description]
         * @param  {Function} callback [description]
         * @return {[type]}            [description]
         */
        consultIVR: function(called, source, userData, callback) {
            this.sendCTICommand({
                messageId: ccbar_config['command']['consultIVR'],
                called: called,
                source: source || '',
                userData: userData || {}
            }, callback);
        },
        //阻塞
        block: function(options) {
            var defaultOpts = {
                messageId: 'cmdBlock',
                called: '',
                reason: '',
                userData: {}
            }
            var data = $.extend({}, defaultOpts, options);
            var callback = data.callback;
            delete data.callback;
            this.sendCTICommand(data, callback);
        },
        //解除阻塞
        unblock: function(options) {
            var defaultOpts = {
                messageId: 'cmdUnBlock',
                called: '',
                reason: '',
                userData: {}
            }
            var data = $.extend({}, defaultOpts, options);
            var callback = data.callback;
            delete data.callback;
            this.sendCTICommand(data, callback);
        },
        //拦截(班长)
        intercept: function(options) {
            var defaultOpts = {
                messageId: 'cmdIntercept',
                called: '',
                reason: '',
                userData: {}
            }
            var data = $.extend({}, defaultOpts, options);
            var callback = data.callback;
            delete data.callback;
            this.sendCTICommand(data, callback);
        },
        //拦截(坐席)
        interceptCall: function(options) {
            var defaultOpts = {
                messageId: 'cmdInterceptCall',
                called: '',
                reason: '',
                userData: {}
            }
            var data = $.extend({}, defaultOpts, options);
            var callback = data.callback;
            delete data.callback;
            this.sendCTICommand(data, callback);
        },
        //强拆
        clearForceCall: function(options) {
            var defaultOpts = {
                messageId: 'cmdClearForceCall',
                called: '',
                reason: '',
                userData: {}
            }
            var data = $.extend({}, defaultOpts, options);
            var callback = data.callback;
            delete data.callback;
            this.sendCTICommand(data, callback);
        },
        //获取延迟
        ping:function(){}
    }
})();


/*监控*/
CallControl.monitor = {
    getSkillGroup: function(succcallback) {
        var data = {};
        ccbarRequestSend(CallControl.getContextPath() + "/yc-ccbar/AgentEvent?action=monitorGroup", cmdJson(data), function(result) {
            if (succcallback && $.isFunction(succcallback)) { succcal
                lback(result); }
        }, {
            jsonpCallback: "jsonpCallbackMonitorGroup",
            error: function(XMLHttpRequest, textStatus, errorThrown) {
                if (failcallback && $.isFunction(failcallback)) { failcallback(XMLHttpRequest, textStatus, errorThrown); }
                if (textStatus == "timeout") { // 请求超时
                    ccbarDebugger(data.messageId + ' timeout!');
                }
            }
        });
    },
    getAgents: function(skillGroupId, succcallback) {
        var data = { skillGroupId: skillGroupId || '' };
        ccbarRequestSend(CallControl.getContextPath() + "/yc-ccbar/AgentEvent?action=monitorAgent", cmdJson(data), function(result) {
            if (succcallback && $.isFunction(succcallback)) { succcallback(result); }
        }, {
            jsonpCallback: "jsonpCallbackMonitorAgent",
            error: function(XMLHttpRequest, textStatus, errorThrown) {
                if (failcallback && $.isFunction(failcallback)) { failcallback(XMLHttpRequest, textStatus, errorThrown); }
                if (textStatus == "timeout") { // 请求超时
                    ccbarDebugger(data.messageId + ' timeout!');
                }
            }
        });
    }
};

/*busi业务层面接口*/
CallControl.busi = {

    alerting: function(callEvent) {},
    /*接通*/
    connected: function(callEvent) {
        if (callEvent == null) callEvent = {};
        ccbarDebugger("Event notify ->callEvent:" + JSON.stringify(callEvent));
        callEvent.event = "established";
        ccbarRequestSend(CallControl.getContextPath() + "/yc-ccbar/callEvent?action=event", callEvent, function(result) {
            if (result.state == 1) {
                //调用添加的回调方法
                $.isFunction(ccbar_busi.callbacks['established']) && ccbar_busi.callbacks['established'](result.data);
                return false;


                ccbarDebugger(JSON.stringify(result));
            } else {
                ccbar_popup.alert(result.msg, { icon: 5 });
            }
        }, { jsonpCallback: 'EVENTestablished' });
    },
    /*呼叫结束*/
    disconnect: function(callEvent) {
        this.call("callcleared", callEvent);
    },

    /**
     * [sdk用签入接口]
     * @param  {String}   entId     [企业ID]
     * @param  {String}   loginKey  [登陆密钥，32位长度]
     * @param  {String}   productId [企业订购的产品，由云呼平台提供]
     * @param  {String}   agentId [账号]
     * @param  {String}   token  [密码-MD5]
     * @param  {String}   phone     [话机号]
     * @param  {Function} callback  [回调函数]
     */
    agentLogon: function(entId, loginKey, productId, agentId, token, phone, callback, dataObj) { //坐席签入事件，这个在ccbar单独应用场景中使用
        CallControl.agentLogon(entId, loginKey, productId, agentId, token, phone, callback, dataObj)
    },
    /*获取坐席列表*/
    agentList: function(callback) {
        CallControl.agentList(callback);
    },
    /*获取外显号码列表*/
    callerList: function(callback) {
        CallControl.callerList(callback);
    },
    /*统一的话务处理接口*/
    call: function(eventId, callEvent) {
        if (callEvent == null) callEvent = {};
        ccbarDebugger("Event notify -> event:" + eventId + ",callEvent:" + JSON.stringify(callEvent));
        callEvent.event = eventId;
        ccbarRequestSend(CallControl.getContextPath() + "/yc-ccbar/callEvent?action=event", callEvent, function(result) {
            if (result.state == 1) {
                ccbarDebugger(JSON.stringify(result));

                //调用添加的回调方法
                $.isFunction(ccbar_busi.callbacks[eventId]) && ccbar_busi.callbacks[eventId](result.data);
                return false;

            } else {
                ccbar_popup && ccbar_popup.alert(result.msg, { icon: 5 });
            }
            return result;
        }, { jsonpCallback: 'EVENT' + eventId });
    }
};
/*busi业务层面接口 end*/

CallControl.sdk = ccbarsdk;


CallControl.wsChat = {
    sendMessage: function(sessionId, msgContent, msgType, callback) {
        var data = {
            sessionId: sessionId,
            msgContent: msgContent,
            msgType: msgType || 'text'
        };
        var _data = cmdJson(data);
        CallControl.ws.send('mediaEvent', 'sendMessage', _data);
        callback && callback();
    }

}


/**
 * [chatRequestSend ccbar请求发送方法]
 * @param  {String} url             [请求路径]
 * @param  {Object} sendData        [发送的请求数据对象]
 * @param  {Function} successCallback [成功的回调函数]
 * @param  {Object} option          [额外的参数对象]
 */
function chatRequestSend(url, sendData, successCallback, option) {
    var defaultOpts = {
        dataType: 'jsonp',
        jsonp: "callbackFunc",
        jsonpCallback: "jsonpChatCallback",
        contentType: "application/x-www-form-urlencoded; charset=GBK",
        url: url,
        data: sendData,
        timeout: 5000, //5秒超时
        success: function(result) {
            if (successCallback && $.isFunction(successCallback)) { successCallback(result) }
            if (!result.state && result.data && result.data.code == 'Fail') {
                ccbarDebugger('请求失败:' + result.data.content);
            }
        }
    };
    var finalOpts = $.extend({}, defaultOpts, option && $.isPlainObject(option));
    $.ajax(finalOpts).then(function(result) {
        option.then && option.then(result);
    });
}

CallControl.chat = {
    // 发送消息
    sendMessage: function(sessionId, msgContent, msgType, callback) {
        if (!sessionId) { return false; }
        var data = {
            sessionId: sessionId,
            msgContent: msgContent,
            msgType: msgType || 'text'
        };
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackSendmsg",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=sendMessage',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",
            data: cmdJson(data),
            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }
            },

        });
    },
    // 获得当前sessionId的聊天记录
    loadMessage: function(sessionId, msgTime, callback) {
        if (!sessionId) { return false; }
        var data = {
            sessionId: sessionId,
            msgTime: msgTime || ''
        };
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackFindmsg",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=loadMessage',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",

            data: cmdJson(data),
            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }

            },

        });
    },
    // 获得当前serialId  的聊天记录
    loadHistMessage: function(serialId, msgTime, callback) {
        if (!serialId) { return false; }
        var data = {
            serialId: serialId,
            msgTime: msgTime || ''
        };
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackactionForLoadHistMessage",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=loadHistMessage',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",

            data: cmdJson(data),
            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }

            },

        });
    },
    serviceInfo: function(callback) {
        //返回结果 serviceLimitCount  服务上限   todayServiceCount  当天接待量

        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackactionForactionForServiceInfo",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=serviceInfo',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",

            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }

            },

        });
    },
    serviceTopRank: function(callback) {
        //返回结果 serviceLimitCount  服务上限   todayServiceCount  当天接待量

        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackactionForactionForServiceRank",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=serviceTopRank',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",

            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }

            },

        });
    },
    // 在当前的会话聊天中查询
    findSessionMessage: function(sessionId, options, callback) {
        if (!sessionId) { return false; }
        var defaultOpts = {
            sessionId: sessionId,
            key: '',
            startTime: '',
            endTime: ''
        };
        var data = $.extend({}, defaultOpts, options);

        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackFindSessionMessage",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=findSessionMessage',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",

            data: cmdJson(data),
            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }

            },

        });
    },
    // 在所有的客户的聊天记录中查找
    findCustMessage: function(sessionId, options, callback) {
        if (!sessionId) { return false; }
        var defaultOpts = {
            sessionId: sessionId,
            key: '',
            startTime: '',
            endTime: ''
        };
        var data = $.extend({}, defaultOpts, options);
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackFindCustMessage",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=findCustMessage',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",

            data: cmdJson(data),
            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }

            },

        });
    },
    // 在所有聊天记录中查找
    findAllMessage: function(options, callback) {
        if (!key) { return false; }
        var defaultOpts = {
            // sessionId:sessionId,
            key: '',
            startTime: '',
            endTime: ''
        };
        var data = $.extend({}, defaultOpts, options);
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackFindAllMessage",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=findAllMessage',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",

            data: cmdJson(data),
            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }

            },

        });
    },
    // 获取当前正在聊天记录列表
    chatList: function(callback) {
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackChatList",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=chatList',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",

            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }

            },

        });
    },
    // 获得当天历史聊天记录
    todayHisChatList: function(callback) {
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackTodayHisChatList",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=todayHisChatList',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",

            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }

            },

        });
    },
    // 获得当天历史聊天记录
    custHistChatList: function(sessionId, callback) {
        if (!sessionId) { return false; }
        var data = {
            sessionId: sessionId,
        };
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackcustHistChatList",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=custHistChatList',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",
            data: cmdJson(data),
            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }

            },

        });
    },
    limit: function(count, callback) {
        if (!count) { return false; }
        var data = {
            count: count
        };
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackLimit",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=limit',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",
            data: cmdJson(data),
            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }
            },

        });
    },
    agentList: function(options, callback) {
        var data = options || {};
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackLimit",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=agentList',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",
            data: cmdJson(data),
            timeout: 15000, //5秒超时
            success: function(result) {
                if ($.isFunction(callback)) { callback(result); }
            },

        });
    },
    startTransfer: function(options) {
        var defaultOpts = {
            type: '1',
            // srcAgentId:'',
            targetAgentId: '',
            channelKey: '',
            remark: '',
            callback: null
        }
        var opts = $.extend({}, defaultOpts, options);
        $.ajax({
            dataType: 'jsonp',
            jsonp: "callbackFunc",
            jsonpCallback: "jsonpCallbackLimit",
            url: CallControl.getContextPath() + '/yc-ccbar/servlet/mediaEvent?action=startTransfer',
            cache: false,
            contentType: "application/x-www-form-urlencoded; charset=GBK",
            data:cmdJson(opts),
            timeout: 15000, //5秒超时
            success: function(result) {
                opts.callback && opts.callback(result);
            },

        });

    },
    ping:function(){

    }
}

/*sdk应用接口*/
var ccbarsdk = {
    firstLogon: true,
    setting: {
        host: '',
        ip: null,
        port: null,
        entId: null,
        productId: null,
        loginKey: null,
        listenerList: ['logon', 'logoff', 'established', 'clearcall']
    },
    init: function(host, entId, productId, loginKey, callback) {

        CallControl.updateConfig({
            url:host,
            entId:entId,
            productId:productId,
            loginKey:loginKey
        });

        if ($.isFunction(callback)) { callback(); }

    },
    logon: function(agentId, token, phone, callback, switchObj) {
        if (!callback) {
            if (ccbarsdk.firstLogon) {
                ccbarEvent.addEvent("logon", function(rs) {
                    if (rs.resultCode == '000') {
                        CallControl.wakeupSIP();
                    }
                });
                ccbarsdk.firstLogon = false;
            }

            callback = function(rs) {
                if (rs.data.code == 'succ') {

                } else {
                    tipsMsg(rs.data.content);
                }
            }
        }
        CallControl.agentLogon(ccbarsdk.setting.entId,
            ccbarsdk.setting.loginKey,
            ccbarsdk.setting.productId,
            agentId, token, phone,
            callback, switchObj);
    },
    makecall: function(called, caller, callback) {
        var userData = '';

        CallControl.makeCall(called, caller, '', function(result) {
            tipsMsg('正在呼叫');
            if (result.data.content != 'succ') {
                tipsMsg(result.data.content);
            }
            callback && callback(result);
        });
    },
    /**
     * [cryptMakeCall description]
     * @param  {[type]}   called   [DES加密处理过的被叫号码]
     * @param  {[type]}   caller   [主机号码]
     * @param  {Function} callback [description]
     * @return {[type]}            [description]
     */
    cryptMakeCall: function(called, caller, callback) {

        CallControl.cryptMakeCall(called, caller, '', function(result) {
            tipsMsg('正在呼叫');
            if (result.data.content != 'succ') {
                tipsMsg(result.data.content);
            }
            callback && callback(result);
        });
    },
    registMessageListener: function(listener, callback) {
        ccbarEvent.addEvent(listener, callback);
    }

}
/*sdk应用接口end*/
ccbarEvent.addEvent('evtConsultEnd', function(callEvent) {
    console.log('IVR INFO', callEvent);
    try {
        CallControl.onRespIVR && CallControl.onRespIVR(callEvent);
    } catch (e) {
        console.log('IVR订购', e)
    }
});


/*外部调用的ccbar事件响应函数,可通过重写实现自定义的方法*/
CallControl.onEventSessionTimeout = function(data) {
   if(CallControl.isLogoned){  ccbar_popup && ccbar_popup.alert(data.content);}
}
CallControl.onRespAgentState = function(agentState) {
    ccbarDebugger(agentState.state);
    ccbarDebugger(agentState.stateDesc);
    ccbarDebugger(agentState.funcMask);
}
CallControl.onRespCallEvent = function(callEvent) {
    var callState = agentState.eventName;
    if (callState == 'alerting') { ccbarDebugger("振铃") } else if (callState == 'connected') { ccbarDebugger("接通") } else if (callState == 'disconnect') { ccbarDebugger("挂断") }
}
CallControl.onRespNotify = function(notify) {
    var notifyAction = notify.srcMessageId;
    if (notify.result == 'Succ' && notify.resultDesc == '000') {
        ccbarDebugger(notify.srcMessageId + ' success')
    } else if (notify.result == 'Fail') {
        ccbarDebugger(notify.srcMessageId + ' Fail');
        ccbarDebugger(notify.srcMessageId + ' Error code:' + notify.resultDesc)
    } else {
        ccbarDebugger(notify.srcMessageId + ' Error code:' + notify.resultDesc)
    }
}
//媒体信息
CallControl.onRespMediaEvent = function(mediaEvent) {
    ccbarDebugger(mediaEvent);
}
//ivr回调
CallControl.onRespIVR = function(ivrEvent) {

}
/*间隔操作函数*/
/**
 *
 * @param fn {Function}   实际要执行的函数
 * @param delay {Number}  延迟时间，也就是阈值，单位是毫秒（ms）
 * @return {Function}     返回一个“去弹跳”了的函数
 */
function debounce(fn, delay) {
    // 定时器，用来 setTimeout
    var timer;
    return function() {
        var context = this;
        var args = arguments;
        clearTimeout(timer);
        timer = setTimeout(function() {
            fn.apply(context, args)
        }, delay);
    }
}
/**
 *
 * @param fn {Function}   实际要执行的函数
 * @param delay {Number}  执行间隔，单位是毫秒（ms）
 * @return {Function}     返回一个“节流”函数
 */

function throttle(fn, threshhold) {
    // 记录上次执行的时间
    var last;
    // 定时器
    var timer;
    // 默认间隔为 250ms
    threshhold || (threshhold = 250)
    // 返回的函数，每过 threshhold 毫秒就执行一次 fn 函数
    return function() {
        // 保存函数调用时的上下文和参数，传递给 fn
        var context = this
        var args = arguments
        var now = +new Date()
        // 如果距离上次执行 fn 函数的时间小于 threshhold，那么就放弃
        // 执行 fn，并重新计时
        if (last && now < last + threshhold) {
            clearTimeout(timer)
            // 保证在当前时间区间结束后，再执行一次 fn
            timer = setTimeout(function() {
                last = now
                fn.apply(context, args)
            }, threshhold)
            // 在时间区间的最开始和到达指定间隔的时候执行一次 fn
        } else {
            last = now
            fn.apply(context, args)
        }
    }
}

CallControl.longPollingTimeout = function(){
   ccbar_popup && ccbar_popup.alert('当前话务状态异常!请重新登录')
}
//ccbar初始化方法v2.0
CallControl.init = function(options) {
    var defaultOpts = {
        debug: true, //是否输出日志
        url: '', //服务器地址
        entId: '', //企业id
        productId: '', //产品id
        loginKey: '', //秘钥
        agentId: '', //坐席工号
        password: '', //密码
        token: '', //md5加密的密码,优先级比password高
        dn: '', //话机
        readyMode: '', //签入后忙还是闲
        workMode: '', //工作模式
        autoAnswer: null, //自动应答
        autoLogin:false,//自动签入
        event: {},
        layout: true
    }
    var opts = $.extend({}, defaultOpts, options);
    CallControl.updateConfig(opts); //更新配置
    ccbarLayout.init(opts); //初始化界面
}

//默认的事件回调
var ccbarEventEmit = function(eventName, event) {
    CallControl.getConfig()['event'][eventName] && CallControl.getConfig()['event'][eventName](event);
}

var ccbarEventCallBack = {
    //签入
    logon: function(event) {
        if (event.resultCode == '000') {
            CallControl.wakeupSIP();
            if(CallControl.getConfig().layout){
                $('.ccbar-system-mod .ccbar-system-toggle,.ccbar-system-mod .ccbar-queue-tag').show()
            }
            if (CallControl.config.websocket) {
                CallControl.ws.lastMsg = null;
                if (ccbarHeartbeat) clearInterval(ccbarHeartbeat);
                ccbarHeartbeat = setInterval(function() {
                    CallControl.ws.heartbeat();
                }, 20*1000);
            }else{
                ccbarLongPollingProtect.start();
            }
        }
        ccbarEventEmit('logon', event);
    },
    //签出
    logoff: function(event) {
        if (event.resultCode == '000') {
            CallControl.closeSIP();
            if(CallControl.getConfig().layout){
                $('.ccbar-system-mod .ccbar-system-toggle,.ccbar-system-mod .ccbar-queue-tag').hide()
            }
            if (CallControl.config.websocket) {
                CallControl.ws.disconnect();
            }else{
                ccbarLongPollingProtect.stop();
            }
            if(event.resultCode == '117'){
                tipsMsg && tipsMsg('[117]被系统签出')
            }
        }
        ccbarEventEmit('logoff', event);
    },
    notify:function(event){
        if(event.resultCode == '117' || event.resultCode == '101'){
            if (CallControl.config.websocket) {
                CallControl.ws.disconnect();
            }else{
                ccbarLongPollingProtect.stop();
            }
            var errMsg = ccbar_config.error[event.resultCode] || '错误代码'+event.resultCode
            tipsMsg && tipsMsg(errMsg);
        }
    },
    //坐席状态变更
    agentStateSync: function(event) {
        ccbarEventEmit('agentStateSync', event);
    },
    //呼叫到达
    evtNetWorkReached: function(event) {
        ccbarEventEmit('evtNetWorkReached', event);
    },
    //振铃
    evtAltering: function(event) {
        ccbarEventEmit('evtAltering', event);
    },
    //接通
    evtConnected: function(event) {
        ccbarEventEmit('evtConnected', event);
    },
    //挂断
    evtDisConnected: function(event) {
        ccbarEventEmit('evtDisConnected', event);
    },
    //咨询开始
    evtConsultedBegin: function(event) {
        ccbarEventEmit('evtConsultedBegin', event);
    },
    //咨询结束
    evtConsultedEnd: function(event) {
        ccbarEventEmit('evtConsultedEnd', event);
    },
    //报错
    error: function(event) {}
}
//事件初始化
function ccbarEventInit() {
    for (var key in ccbarEventCallBack) {
        if ($.isFunction(ccbarEventCallBack[key])) ccbarEvent.addEvent(key, ccbarEventCallBack[key])
    }
    window.addEventListener("online", function() {
        tipsMsg && tipsMsg('网络连接已恢复');
    }, false);
    window.addEventListener("offline", function() {
        tipsMsg && tipsMsg('网络连接中断');
    }, false);
}

//长连接心跳保护
var ccbarLongPollingProtect = {
    flag:false,
    event:null,
    start:function(){
        ccbarDebugger('ccbar longPolling protect[START]');
        ccbarLongPollingProtect.flag = true;
        ccbarLongPollingProtect.event = setTimeout(function(){
            ccbarDebugger('ccbar longPolling protect[CHECK]');
            if (longPollAjax && longPollAjax.readyState == 1) {
                ccbarDebugger('===>longPolling is sending');
                return; 
             }
            if(CallControl.isLogoned || CallControl.isConnect){
                ccbarDebugger('ccbar longPolling protect[SEND]');
                CallControl.longPolling();
            }
            if(ccbarLongPollingProtect.flag) ccbarLongPollingProtect.start();

        },20*1000)
    },
    stop:function(){
        ccbarDebugger('ccbar longPolling protect[STOP]');
        clearTimeout(ccbarLongPollingProtect.event);
        ccbarLongPollingProtect.event = null;
    }
}

ccbarEventInit(); //初始化事件


//界面相关
var ccbarLayout = (function(){
    return {
        init:function(options){
            ccbar_plugin.init('','',options.layout);
            var rememberAgentId = localStorage.getItem('ccbarAgentId');
            $('#ccbarLogin [data-ccbar-input="agentId"').val(rememberAgentId);
            $('#ccbarLogin [data-ccbar-input="agentId"').val(options.agentId);
            $('#ccbarLogin [data-ccbar-input="psw"').val(options.password);
            $('#ccbarLogin [data-ccbar-input="dn"').val(options.dn);
            if(options.layout && options.background){
                $('#ccbar .ccbar-system-mod').css('background',options.background)
            }
            if(options.autoLogin){
                CallControl.agentLogon()
            }

        }
    }
})();