/**
 * 
 */
package workbench.functions.common.services;

import java.util.HashMap;
import java.util.Map;

import org.springframework.util.Assert;

/**
 * @author Colin 2008-06-25
 */
public class TokenProcessor2 {
	private TokenProcessor2() {

	}

	private static Map tokens = new HashMap(0);

	private static Map tempTokens = new HashMap(0);

	private static TokenProcessor2 token = null;

	private static final int TOKEN_LIVE = 60 * 1000;

	public static synchronized TokenProcessor2 getInstance() {
		if (token == null) {
			token = new TokenProcessor2();
		}
		return token;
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
				tokens.put(caseId, userToken);
			} else {
				UserToken token = (UserToken) tokens.get(caseId);
				if (token.getUserId().equals(userId)) {
					token.setToken(time);
				} else {
					if (time - token.getToken() <= TOKEN_LIVE) {
						return null;
					} else {
						tokens.put(caseId, new UserToken(userId, time));
					}
				}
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
	
	public void clearAll() {
		tokens.clear();
		tempTokens.clear();
	}
}
