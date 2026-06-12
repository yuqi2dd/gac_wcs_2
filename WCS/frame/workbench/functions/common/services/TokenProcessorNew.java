package workbench.functions.common.services;

import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.util.Assert;

/**
 * @author Colin 2008-06-25
 */
public class TokenProcessorNew {
	private TokenProcessorNew() {

	}

	private static Map tokens = new HashMap(60000);

	private static Map tempTokens = new HashMap();
	
	private static Map _tokens = new HashMap(60000);

	private static TokenProcessorNew token = null;

	private static int TOKEN_LIVE = 120 * 1000;
	
	Logger logger= Logger.getLogger(getClass());

	public static synchronized TokenProcessorNew getInstance() {
		if (token == null) {
			token = new TokenProcessorNew();
		}
		return token;
	}
	
	public void clearTokens(){
		synchronized(tokens){
			tokens.clear();
			_tokens.clear();
		}
		synchronized(tempTokens){
			tempTokens.clear();
		}
	}
	
	public void clearUserAllTokens(String userId){
		synchronized(tokens){
			String caseId = (String)_tokens.get(userId);
			if(caseId!=null && tokens.get(caseId)!= null){
				UserToken userToken = (UserToken)tokens.get(caseId);
				if(userToken.getUserId()!= null && userToken.getUserId().equals(userId))
					tokens.remove(caseId);
			}
			
		}
		
	}
	public static int getTokenLive(){
		return TOKEN_LIVE;
	}
	
	public static int setTokenLive(int sec){
		TOKEN_LIVE = sec * 1000;
		return TOKEN_LIVE;
	}
	
	public synchronized Map getTokens(){
		return tokens;
	}
	
	public String getUserId(String caseId){
		synchronized(tokens){
			if(tokens.get(caseId) == null){
				return null;
			}else{
				UserToken userToken = (UserToken)tokens.get(caseId);
				return userToken.getUserId();
			}
		}
	}

	public void clearUserToken(String caseId,String userId){
		synchronized (tokens) {
			if(tokens.get(caseId) == null){
				;
			}else{
				UserToken userToken = (UserToken)tokens.get(caseId);
				if(userToken!=null&&userToken.getUserId().equals(userId))
					tokens.remove(caseId);
			}
		}
	}
	public String recoverToken(String caseId,String userId) {
		synchronized (tokens) {
			UserToken userToken=null;
			synchronized (tempTokens) {
				userToken = (UserToken) tempTokens.get(caseId);
			}
			if(userToken==null)
				return null;
			tokens.put(caseId, userToken);
			return Long.toString(userToken.getToken());
		}
	}

	public String generateToken(String caseId, String userId) {
		long time = System.currentTimeMillis();
		Assert.notNull(userId);
		Assert.notNull(caseId);
		synchronized (tokens) {
			if (tokens.get(caseId) == null) {
				UserToken userToken = new UserToken(userId, time);
				if(_tokens.get(userId)!=null){
					String _caseId = (String)_tokens.get(userId);
					tokens.remove(_caseId);
				}
				tokens.put(caseId, userToken);
				_tokens.put(userId, caseId);
				logger.debug("Generated Token:"+userToken);
			} else {
				UserToken token = (UserToken) tokens.get(caseId);
				if (token.getUserId().equals(userId)) {
					token.setToken(time);
				} else {
					if (time - token.getToken() <= TOKEN_LIVE) {
						logger.debug("Generate Token Failed, In live time token:"+token);
						return null;
					} else {
						if(_tokens.get(userId)!=null){
							String _caseId = (String)_tokens.get(userId);
							tokens.remove(_caseId);
						}
						tokens.put(caseId, new UserToken(userId, time));
						_tokens.put(userId, caseId);
					}
				}
				logger.debug("Generated Token:"+token);
			}
		}
		return Long.toString(time);
	}

	public boolean isValidToken(String caseId, String userId, String _token) {
		if (null == _token) {
			return false;
		} else {
			synchronized (tokens) {
				UserToken userToken = (UserToken) tokens.get(caseId);
				if(userToken==null)
					return false;
				return userToken.getUserId().equals(userId)
						&& (Long.toString(userToken.getToken()).equals(_token));
			}
		}
	}

	public String getToken(String caseId, String userId) {
		synchronized (tokens) {
			UserToken userToken = (UserToken) tokens.get(caseId);
			if (userToken ==null||!userId.equals(userToken.getUserId()))
				return null;
			return Long.toString(userToken.getToken());
		}
	}
	
	public UserToken getToken(String caseId){
		synchronized (tokens) {
			return (UserToken)tokens.get(caseId);
		}
	}

	public String validateTokenAndGenerateToken(String caseId, String userId,
			String _token) {
		long result=0;
		synchronized (tokens) {
			UserToken userToken=(UserToken) tokens.get(caseId);
			if (userToken==null)
				return null;
			if (userToken.getUserId().equals(userId)
					&&(null != _token && _token.equals(Long.toString(userToken.getToken())))) {
				synchronized (tempTokens) {
					tempTokens.put(caseId, userToken);
				}
				result =System.currentTimeMillis();
				tokens.put(caseId, new UserToken(userId,result));
				return Long.toString(result);
			}
		}
		return null;
	}

	public String validateApplyTokenAndGenerateToken(String caseId,String userId,
			String _token) {
		long result = 0;
		synchronized (tokens) {
			UserToken userToken=(UserToken) tokens.get(caseId);
			if (userToken==null)
				return null;
			if (userToken.getUserId().equals(userId)
					&&(null != _token && _token.equals(Long.toString(userToken.getToken())))) {
				result = System.currentTimeMillis();
				tokens.put(caseId, new UserToken(userId,result));
				return Long.toString(result);
			}
		}
		return null;
	}
}
