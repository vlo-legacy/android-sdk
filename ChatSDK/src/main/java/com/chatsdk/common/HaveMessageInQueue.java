package com.chatsdk.common;

import java.util.Date;

/**
 * 
 * @author Zaider
 */
public class HaveMessageInQueue {

	private String message;
	private int fromUserId;
	private int msgId;
	private Date time;
	private int cateId;
	private String stickerName;

	public HaveMessageInQueue(String message, int fromUserId, int msgId,
			Date time, int cateId, String stickerName) {
		this.message = message;
		this.fromUserId = fromUserId;
		this.msgId = msgId;
		this.time = time;
		this.cateId = cateId;
		this.stickerName = stickerName;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public int getFromUserId() {
		return fromUserId;
	}

	public void setFromUserId(int fromUserId) {
		this.fromUserId = fromUserId;
	}

	public int getMsgId() {
		return msgId;
	}

	public void setMsgId(int msgId) {
		this.msgId = msgId;
	}

	public Date getTime() {
		return time;
	}

	public void setTime(Date time) {
		this.time = time;
	}

	public int getCateId() {
		return cateId;
	}

	public void setCateId(int cateId) {
		this.cateId = cateId;
	}

	public String getStickerName() {
		return stickerName;
	}

	public void setStickerName(String stickerName) {
		this.stickerName = stickerName;
	}
}
