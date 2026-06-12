package workbench.functions.infmodule;

public class InterfaceManger {
public BatchManager batchManager;
public OnlineManager onlineManager;
public FileServerManager crfFileServerManger;
public BatchManager getBatchManager(){
	return batchManager;
}
public OnlineManager getOnlineManager(){
	return onlineManager;
}
public FileServerManager getCrfFileServerManger() {
	return crfFileServerManger;
}
}
