package com.chatsdk.common;

import java.io.OutputStream;

/**
 * 
 * @author Zaider
 */
public class FileInfo {

	private String fileName;
	private int fileLength;
	private String fileType;
	private int fromUserId;
	private int fileId;
	private String filePath;
	private OutputStream output;
	private long receivedDataLength = 0;
	private int toUserId;
	private double duration;
	private long time;
	private boolean isReceived;

	public FileInfo(String fileName, int fileLength, String fileType,
			int fromUserId, int fileId) {
		this.fileName = fileName;
		this.fileLength = fileLength;
		this.fileType = fileType;
		this.fromUserId = fromUserId;
		this.fileId = fileId;
	}

	public int getFileLength() {
		return fileLength;
	}

	public OutputStream getOutput() {
		return output;
	}

	public void setOutput(OutputStream output) {
		this.output = output;
	}

	public void setFileLength(int fileLength) {
		this.fileLength = fileLength;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFileType() {
		return fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}

	public int getFromUserId() {
		return fromUserId;
	}

	public void setFromUserId(int fromUserId) {
		this.fromUserId = fromUserId;
	}

	public int getFileId() {
		return fileId;
	}

	public void setFileId(int fileId) {
		this.fileId = fileId;
	}

	public long getReceivedDataLength() {
		return receivedDataLength;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public int getToUserId() {
		return toUserId;
	}

	public void setToUserId(int toUserId) {
		this.toUserId = toUserId;
	}

	public double getDuration() {
		return duration;
	}

	public void setDuration(double duration) {
		this.duration = duration;
	}

	public long getTime() {
		return time;
	}

	public void setTime(long time) {
		this.time = time;
	}

	public boolean isReceived() {
		return isReceived;
	}

	public void setReceived(boolean isReceived) {
		this.isReceived = isReceived;
	}

	/**
	 * Tang dung luong nhan dc
	 * 
	 * @param length
	 * @return TRUE neu da~ nhan het file, FALSE neu chua nhan het file
	 */
	public boolean increaseReceivedDataLength(long length) {
		this.receivedDataLength += length;
		return (receivedDataLength >= fileLength);
	}
}
