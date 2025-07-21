package com.chatsdk.network.worker;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.chatsdk.common.Utils;
import com.chatsdk.database.model.StickerSet;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.service.NotifyService;

public class ListSticker extends ProcessorBase {

	@Override
	public void process(Packet packet) {
		packet.decodeJson();
		try {
			JSONArray jsonArray = (JSONArray) packet.getField("packets");
			List<StickerSet> lstSet = new ArrayList<StickerSet>();

			if (jsonArray != null && jsonArray.length() > 0) {
				for (int i = 0; i < jsonArray.length(); i++) {
					JSONObject jsonObject = jsonArray.getJSONObject(i);
					StickerSet stickerSet = new StickerSet();
					int id = jsonObject.getInt("id");
					stickerSet.setId(id);
					stickerSet.setName(jsonObject.getString("name"));
					stickerSet.setMiniCover(jsonObject.getString("mini_cover"));
					stickerSet.setFullCover(jsonObject.getString("full_cover"));
					stickerSet.setUrl(jsonObject.getString("url"));

					int folder = 0;
					try {
						String[] array = stickerSet.getUrl().split("/");
						if (array.length > 1) {
							String[] array2 = array[array.length - 1].split("\\.");
							folder = Integer.valueOf(array2[0]);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
					if (folder > 0) {
						stickerSet.setId(folder);
					}
					if (folder == 1) {
						stickerSet.setDownloaded(true);
					} else {
						if (Utils.isStickerExists(folder)) {
							stickerSet.setDownloaded(true);
						} else {
							stickerSet.setDownloaded(false);
						}
					}

					lstSet.add(stickerSet);
				}
			}
			NotifyService.notifyListSticker(lstSet);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}
}
