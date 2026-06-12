package workbench.apps.cc.functions.cdms;

public interface IGuiMian {

	/**
	 * 上传文件
	 * 
	 * @param fileToSend,待上传的本地文件地址
	 * @param remoteFileName,保存在文件服务器的哪个地址
	 */
	boolean uploadFile(String fileToSend, String remoteFileName);

	/**
	 * 下载文件
	 * 
	 * @param remoteFileName,待下载的文件在文件服务器上的地址
	 * @param savePath,保存在本地的哪个地址
	 */
	boolean downloadFile(String remoteFileName, String savePath);

	/**
	 * 
	 * 发送通知 此处只提供wcs作为发送方的发送通知方法，而接收通知的方法在其他地方提供
	 * 
	 * @param msg,待发送的报文
	 */
	boolean sendNotice(String msg);

}
