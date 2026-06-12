package workbench.apps.cc.functions.infmodule.fileserver;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.MessageHeaderItem;
import workbench.functions.infmodule.fileserver.IResponse;
import workbench.functions.infmodule.message.KeyBuilder;

/**
 * @author = KevinWong
 * 
 */

public class Response implements IResponse {

	public void doResponse(MessageHeader msh, MessageHeader body,
			OutputStream os) throws IOException {
		// TODO Auto-generated method stub
		os.write(fillMsg(msh, body));
		os.flush();
	}

	public byte[] fillMsg(MessageHeader msh, MessageHeader body) {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		List mshList = msh.getFieldMetaList();
		Map mshmap = msh.getFieldMetaMap();
		List fieldList = null;
		if (body != null)
			fieldList = body.getFieldMetaList();
		Iterator it = null;
		/*
		 * set MessageHead length field to body length
		 */
		if (mshmap.containsKey("LengthOfField") && body != null) {
			Integer index = (Integer) (mshmap.get("LengthOfField"));
			MessageHeaderItem tmp = (MessageHeaderItem) mshList.get(index
					.intValue());
			tmp.setValue(String.valueOf(body.getLength()));
		}

		// fill message byte[]
		it = mshList.iterator();
		doFill(bos, it);
		if (fieldList != null) {
			it = fieldList.iterator();
			doFill(bos, it);
		}
		return bos.toByteArray();

	}

	private void doFill(ByteArrayOutputStream bos, Iterator it) {
		String field;
		while (it.hasNext()) {
			MessageHeaderItem itm = (MessageHeaderItem) it.next();
			if (itm.getType().startsWith("n"))
				field = KeyBuilder.formatNumberL(itm.getLength(), itm
						.getValue());
			else
				field = KeyBuilder.formatStringR(itm.getLength(), itm
						.getValue());
			try {
				bos.write(field.getBytes());
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
}
