package workbench.core.services.txn;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import workbench.core.services.IBeanLoader;
import workbench.exceptions.Debug;
import workbench.exceptions.global.exceptions.Exceptions;

/**
 * TransactionStatus status = TxnManager.beginTransaction();
 * boolean result = false; 
 * try{
 *  // do work
 * 	result = true;
 * }finally{
 *   TxnManager.endTransaction(status, result);
 * }
 * @author Canonical
 *
 */
public class TxnManager {
	public static final String DEFAULT_TRANSACTION = "default";
	
	static IBeanLoader ptmLoader;
	
	public static void setPlatformTransactionManagerLoader(IBeanLoader loader){
		Debug.check(loader);
		ptmLoader = loader;
	}
	
	public static PlatformTransactionManager getPlatformTransactionManager(String txnName){
		PlatformTransactionManager ptm = (PlatformTransactionManager)ptmLoader.getBean(txnName);
		if(ptm == null)
			throw Exceptions.code("txn.err_missing_platform_transaction_manager").param(txnName);
		return ptm;
	}
	
	public static TransactionStatus beginTransaction(String txnName, TransactionDefinition definition){
		TransactionStatus status = getPlatformTransactionManager(txnName).getTransaction(definition);
		return status;
	}
	
	public static TransactionStatus beginTransaction(TransactionDefinition definition){
		return beginTransaction(DEFAULT_TRANSACTION, definition);
	}
	
	public static TransactionStatus beginTransaction(){
		return beginTransaction(DEFAULT_TRANSACTION, null);
	}
	
	public static void endTransaction(String txnName, TransactionStatus status, boolean success){
		if(success){
			getPlatformTransactionManager(txnName).commit(status);
		}else{
			getPlatformTransactionManager(txnName).rollback(status);
		}
	}
	
	public static void endTransaction(TransactionStatus status, boolean success){
		endTransaction(DEFAULT_TRANSACTION, status, success);
	}
}