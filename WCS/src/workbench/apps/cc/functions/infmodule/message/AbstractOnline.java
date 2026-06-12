package workbench.apps.cc.functions.infmodule.message;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

import workbench.functions.infmodule.MessageHeader;
import workbench.functions.infmodule.MessageHeaderItem;
import workbench.functions.infmodule.message.Decoder;
import workbench.functions.infmodule.message.KeyBuilder;
import workbench.functions.infmodule.online.query.FieldItem;
import workbench.functions.infmodule.online.query.InputItem;
import workbench.functions.infmodule.online.query.ResultSet;

/**
 * @author = KevinWong
 * 
 */

public abstract class AbstractOnline {

	public String traceNumber;

	/**
	 * @param args
	 */
	public static void toBeDel(String[] args) {
		// TODO Auto-generated method stub

	}

	/**
	 * 拼装成查询消息报文，其中要进行转码
	 * 
	 * @param queryId
	 *            交易代码
	 * @param input
	 *            输入条件列
	 * @param fieldMetaList
	 *            各个域定义列表
	 * @return 字节型数组
	 * @throws IOException
	 */
	public byte[] fillMsg(String queryId, List input, List fieldMetaList,
			List mshMetaList) {
		/**
		 * need to finish
		 */
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		byte[] value = null;

		Iterator it = mshMetaList.iterator();
		while (it.hasNext()) {
			MessageHeaderItem mhi = (MessageHeaderItem) it.next();
			if (mhi.getValue() != null)
				value = Decoder.stringToByteArray(mhi.getValue());
			if (mhi.getType().startsWith("n")) {
				value = KeyBuilder
						.formatEbcdNuberArrayL(mhi.getLength(), value);
			} else {
				value = KeyBuilder.formatEbcdStringByteArrayR(mhi.getLength(),
						value);
			}
			try {
				bos.write(value);
				value = null;
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		if (input != null) {
			for (int i = 0; i < input.size(); i++) {
				InputItem itm = (InputItem) input.get(i);
				if (itm.getValue() != null)
					value = Decoder.stringToByteArray(itm.getValue());
				if (itm.getType().startsWith("n")) {
					// it's a number item
					value = KeyBuilder.formatEbcdNuberArrayL(itm.getLength()
							+ itm.getPrecision(), value);
				} else {
					// other item type
					value = KeyBuilder.formatEbcdStringByteArrayR(itm
							.getLength(), value);
				}
				try {
					bos.write(value);
					value = null;
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
		}
		return bos.toByteArray();
	}

	/**
	 * 发送报文
	 * 
	 * @param msg
	 * @return
	 */
	public boolean sendMsg(byte[] msg) {
		/**
		 * 
		 */
		// start a new thread to send the query data
		new SendQuery(msg, traceNumber).start();
		// String result = null;
		// for (int i = 0; i < 40; i++) {
		// result = (String) QueryWorkingArea.resMap.get(traceNumber);
		// if (result != null)
		// break;
		// }
		// if ("99".equals(result)) {
		// QueryWorkingArea.resMap.remove(traceNumber);
		// return false;
		// }
		return true;
	}

	/**
	 * 接收报文
	 * 
	 * @param msg
	 * @return
	 * @throws Exception
	 */
	public byte[] ReceiviceMsg() {
		/**
		 * need to finish
		 */
		int time = 0;
		boolean received = false;
		byte[] result = null;
		do {
			time += 1;
			result = (byte[]) QueryWorkingArea.msgMap.get(traceNumber);
			if (result != null) {
				received = true;
				QueryWorkingArea.msgMap.remove(traceNumber);
				break;
			}
			try {
				Thread.sleep(500);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		} while ((!received) && (time < 100));
		// clean invalid transaction from packMap
		if (!received)
			new CleanPackMap(traceNumber).start();
		return result;
	}

	/**
	 * 转码、解析报文且封装成ResultSet 返回结果为ResultSet
	 * 
	 * @param msg
	 *            接收下的报文
	 * @param resultType
	 *            结果集类型
	 * @param queryId
	 *            交易代码
	 * @param fieldMetaList
	 *            各个域的定义
	 * @return
	 */
	public ResultSet TranslateMsg(byte[] msg, String resultType,
			String queryId, List fieldMetaList, List msgMetaList) {
		ResultSet rs = new ResultSet();
		rs.setResultSetType(resultType);
		rs.setName(queryId);
		int nonDetailLength = getNonDetailAdditionalDataLength(fieldMetaList);

		/*
		 * resultType=1,Signal Package Query,Non Detail
		 */
		String resCode = (String) QueryWorkingArea.resMap.get(traceNumber);
		MessageHeaderItem mhi = (MessageHeaderItem) msgMetaList.get(2);
		mhi.setValue(resCode);
		if ("00".equals(resCode.trim())) {
			if ("1".equals(resultType.trim()) || "4".equals(resultType.trim())) {
				int curPos = 0;
				List result = new ArrayList();
				Map rsMap = new HashMap();
				Iterator it = fieldMetaList.iterator();
				while (it.hasNext()) {
					FieldItem fi = (FieldItem) it.next();
					byte[] field = new byte[fi.getLength() + fi.getPrecision()];
					// for test
					try {
						System.arraycopy(msg, curPos, field, 0, fi.getLength()
								+ fi.getPrecision());
					} catch (Exception e) {
						System.out
								.println("field Array Out of index exception！");
						System.out.println(fi.getShowName());
						System.out.println("field length is :"
								+ (fi.getLength() + fi.getPrecision()));
						System.out.println("bytearray length is :"
								+ field.length);
					}
					// for test add try block
					translateField(rsMap, field, fi);
					curPos += (fi.getLength() + fi.getPrecision());
				}
				result.add(rsMap);
				rs.setResult(result);
			}

			/*
			 * resultType=1 or 2,Mutil pacakges Query,With Detail
			 */
			if (("2".equals(resultType.trim()))
					|| ("3".equals(resultType.trim()))) {
				int curPackage = 1;
				ByteArrayInputStream bis = new ByteArrayInputStream(msg);
				byte[] len = new byte[4];
				byte[] detailNums = new byte[2];
				Map nonDetail = new HashMap();
				List result = new ArrayList();
				List listResult = new ArrayList();
				Map listMap = null;
				Map nDetaillistMap = null;
				// listResult and listMap are useless,unless the resultType == 3
				ListIterator it;
				try {
					// len is the length of every additional package length
					while (bis.read(len) != -1) {
						int DetailNumbers = 0;
						byte[] field;
						FieldItem fi;
						if (curPackage == 1) {
							it = fieldMetaList.listIterator();
							// pass LengthOfField field
							it.next();
							//if ("3".equals(resultType))
								nDetaillistMap = new HashMap();
							// put nonDetail field-Members into nonDetail Map
							// and
							// put listItem into listMap
							while (it.hasNext()) {
								fi = (FieldItem) it.next();
								if (!fi.getIsDetailItem()) {
									int fieldLen = fi.getLength()
											+ fi.getPrecision();
									field = new byte[fieldLen];
									bis.read(field);
									translateField(nonDetail, field, fi);
									if (fi.isListItem()) {
										translateField(nDetaillistMap, field,
												fi);
									}
								} else
									break;
							}
							// NonDetail fields process over
							// detail fields process
							DetailNumbers = Integer.parseInt((String) nonDetail
									.get("DetailNum"));
							nonDetail.remove("DetailNum");
							for (int i = 0; i < DetailNumbers; i++) {
								listMap = new HashMap();
								fi = null;
								it = fieldMetaList.listIterator();
								Map DetailMap = new HashMap();
								// pass nonDetail items
								while (it.hasNext()) {
									fi = (FieldItem) it.next();
									if (fi.getIsDetailItem()) {
										it.previous();
										break;
									}
								}
								while (it.hasNext()) {
									fi = (FieldItem) it.next();
									field = new byte[fi.getLength()
											+ fi.getPrecision()];
									bis.read(field);
									translateField(DetailMap, field, fi);
									if (fi.isListItem()) {
										translateField(listMap, field, fi);
									}
								}
								result.add(DetailMap);
								if (nDetaillistMap.size() != 0)
									listMap.putAll(nDetaillistMap);
								listResult.add(listMap);
							}
							curPackage++;
							rs.setSize(DetailNumbers);
							// for test
							// System.out.println("Above Package Detail
							// Numbers:"
							// + DetailNumbers);
							// for test
						}
						// first pack process over
						// following additional data packages processing
						else {
							bis.skip(nonDetailLength);
							bis.read(detailNums);
							try {
								DetailNumbers = Integer.parseInt(Decoder
										.byteArrayToString(detailNums));
							} catch (Exception e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
							for (int i = 0; i < DetailNumbers; i++) {
								listMap = new HashMap();
								fi = null;
								it = fieldMetaList.listIterator();
								Map DetailMap = new HashMap();
								// pass nonDetail fields and put list-item into
								// listResult map
								while (it.hasNext()) {
									fi = (FieldItem) it.next();
									if (fi.getIsDetailItem()
											&& "3".equals(resultType.trim())) {
										listMap.put(fi.getName(), nonDetail
												.get(fi.getName()));
									}
									if (fi.getIsDetailItem()) {
										listMap.remove(fi.getName());
										it.previous();
										break;
									}
								}
								// begin Detail fields translate
								while (it.hasNext()) {
									fi = (FieldItem) it.next();
									field = new byte[fi.getLength()
											+ fi.getPrecision()];
									bis.read(field);
									translateField(DetailMap, field, fi);
									if ("3".equals(resultType.trim())) {
										translateField(listMap, field, fi);
									}
								}
								result.add(DetailMap);
								if (nDetaillistMap.size() != 0)
									listMap.putAll(nDetaillistMap);
								listResult.add(listMap);
							}
							curPackage++;
							rs.setSize(rs.getSize() + DetailNumbers);
							// for test
							// System.out.println("Above Package Detail
							// Numbers:"
							// + DetailNumbers);
							// for test
						}
					}
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				rs.setResult(result);
				rs.setNonDetailMap(nonDetail);
				if (resultType.trim().equals("3"))
					rs.setListResult(listResult);
			}
			return rs;
		} else {
			return null;
		}
	}

	public String getTCN(List msgMetaList) {
		Iterator it = msgMetaList.iterator();
		while (it.hasNext()) {
			MessageHeaderItem mhi = (MessageHeaderItem) it.next();
			if (mhi.getName().equalsIgnoreCase("TraceNumber")) {
				return KeyBuilder
						.formatNumberL(mhi.getLength(), mhi.getValue());
			}
		}
		return null;
	}

	// except DetailNumbers and LengthOfField fields.
	// For type 1 and 2 query Only
	public int getNonDetailAdditionalDataLength(List fieldMetaList) {
		int length = 0;
		Iterator it = fieldMetaList.iterator();
		while (it.hasNext()) {
			FieldItem fi = (FieldItem) it.next();
			// "Length of field" is considered as a field of the AdditionalData
			if (!fi.getIsDetailItem()) {
				length += (fi.getLength() + fi.getPrecision());
			}
		}
		return length - 6; // subtract LengthOfField(LLLL) and
		// DetailNumbers(LL)
	}

	public String translateNumber(byte[] field, FieldItem fi) {
		if (fi.getPrecision() == 0)
			return Decoder.decodeInteger(field).toString();
		else
			return Decoder.decodeBigDecimal(field, fi.getPrecision())
					.toString();
	}

	public void translateField(Map mp, byte[] field, FieldItem fi) {
		// number fields translate
		if (fi.getType().startsWith("n")) {
			mp.put(fi.getName(), translateNumber(field, fi));
			// for test add display block
			// System.out.print(fi.getShowName() + ":");
			// System.out.println(translateNumber(field, fi));
			// for test
		}
		// String fields translate
		else {
			mp.put(fi.getName(), Decoder.byteArrayToString(field).trim());
			// for test add display block
			// System.out.print(fi.getShowName() + ":");
			// System.out.println(Decoder.byteArrayToString(field).trim());
			// for test add display block
		}
	}

	public void setResCode(MessageHeader msh, String resCode) {
		msh.setValueByName("ResponseCode", resCode);
	}
}
