package com.chatsdk.database.model;

import android.os.Parcel;
import android.os.Parcelable;

public class StickerSet implements Parcelable {

	private int id;
	private String name;
	private String miniCover;
	private String fullCover;
	private String url;
	private boolean isDownloaded;

	public StickerSet() {
	};

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getMiniCover() {
		return miniCover;
	}

	public void setMiniCover(String miniCover) {
		this.miniCover = miniCover;
	}

	public String getFullCover() {
		return fullCover;
	}

	public void setFullCover(String fullCover) {
		this.fullCover = fullCover;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public boolean isDownloaded() {
		return isDownloaded;
	}

	public void setDownloaded(boolean isDownloaded) {
		this.isDownloaded = isDownloaded;
	}

	@Override
	public int describeContents() {
		return 0;
	}

	public StickerSet(Parcel in) {
		id = in.readInt();
		name = in.readString();
		miniCover = in.readString();
		fullCover = in.readString();
		url = in.readString();
		int download = in.readInt();
		if (download == 0) {
			isDownloaded = false;
		} else {
			isDownloaded = true;
		}
	}

	@Override
	public void writeToParcel(Parcel dest, int flags) {
		dest.writeInt(id);
		dest.writeString(name);
		dest.writeString(miniCover);
		dest.writeString(fullCover);
		dest.writeString(url);
		if (isDownloaded) {
			dest.writeInt(1);
		} else {
			dest.writeInt(0);
		}
	}

	public static final Parcelable.Creator<StickerSet> CREATOR = new Parcelable.Creator<StickerSet>() {
		public StickerSet createFromParcel(Parcel in) {
			return new StickerSet(in);
		}

		public StickerSet[] newArray(int size) {
			return new StickerSet[size];
		}
	};

}
