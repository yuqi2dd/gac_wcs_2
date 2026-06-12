package workbench.functions.infmodule.fileserver;

import java.io.IOException;
import java.io.OutputStream;

import workbench.functions.infmodule.MessageHeader;

/**
 * @author = KevinWong
 * 
 */

public interface IResponse {
	public void doResponse(MessageHeader msh, MessageHeader body,
			OutputStream os)  throws IOException ;
}
