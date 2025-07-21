package com.chatsdk.business;

import android.content.res.Resources.NotFoundException;
import android.os.AsyncTask;
import android.util.Log;

import com.chatsdk.R;
import com.chatsdk.common.Common;
import com.chatsdk.common.Constant;
import com.chatsdk.common.CusMultiPartEntity;
import com.chatsdk.common.CusMultiPartEntity.ProgressListener;
import com.chatsdk.common.Utils;
import com.chatsdk.database.model.Attachment;
import com.chatsdk.database.model.IMMessage;
import com.chatsdk.service.NotifyService;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.entity.mime.content.StringBody;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;

@SuppressWarnings("deprecation")
public class UploadFileThumbToServer extends AsyncTask<Void, Integer, String> {
    int mode;

    HttpClient httpclient;
    HttpPost httppost;

    long totalSize = 0;
    String filePath, fileThumb;
    int msgId;
    int toUserId;
    Attachment attachment;
    boolean isStop = false;

    public void stop() {
        Log.i("UploadFileToServer", "UploadFileToServer: stop");
        isStop = true;
        if (httppost != null) {
            httppost.abort();
            httppost = null;
        }
        if (httpclient != null) {
            httpclient.getConnectionManager().shutdown();
        }
        httpclient = null;
        ProgressManager.getInstance().removeProgressByMsgid(msgId);
    }

    // new code by tien
    public UploadFileThumbToServer(int msgId, String filePath, int toUserId, Attachment attachment, String fileThumb) {
        this.msgId = msgId;
        this.filePath = filePath;
        this.toUserId = toUserId;
        this.attachment = attachment;
        this.fileThumb = fileThumb;
    }

    @Override
    protected void onPreExecute() {
        // setting progress bar to zero
        super.onPreExecute();
        ProgressManager.getInstance().putProgressByMsgid(msgId, 0);
    }

    @Override
    protected void onProgressUpdate(Integer... progress) {
    }

    @Override
    protected String doInBackground(Void... params) {
        return uploadFile();
    }

    private String uploadFile() {
        String responseString = null;

        httpclient = new DefaultHttpClient();
        httppost = new HttpPost(Constant.URL_UPLOAD_FILE);

        try {
            CusMultiPartEntity entity = new CusMultiPartEntity(new ProgressListener() {
                @Override
                public void transferred(long num) {
                    int pr = (int) ((num / (float) totalSize) * 100);
                    ProgressManager.getInstance().putProgressByMsgid(msgId, pr);
                }
            });

            File sourceThumb = new File(fileThumb);

            // Adding file data to http body
            entity.addPart("fileToUpload", new FileBody(sourceThumb));

            // Extra parameters if you want to pass to server
            entity.addPart("uid", new StringBody(Common.userId + "", ContentType.TEXT_PLAIN));
            entity.addPart("msgId", new StringBody(msgId + "", ContentType.TEXT_PLAIN));
            entity.addPart("hash", new StringBody(Utils.md5(msgId + Constant.HASH + Common.userId),
                    ContentType.TEXT_PLAIN));

            httppost.setEntity(entity);

            totalSize = entity.getContentLength();

            // Making server call
            HttpResponse response = httpclient.execute(httppost);
            HttpEntity r_entity = response.getEntity();

            int statusCode = response.getStatusLine().getStatusCode();
            if (statusCode == 200) {
                // Server response
                responseString = EntityUtils.toString(r_entity);
            } else {
                responseString = "Error occurred! Http Status Code: " + statusCode;
            }

        } catch (NotFoundException e) {
            responseString = e.toString();
            mode = -2;
        } catch (Exception e) {
            e.printStackTrace();
            mode = -3;
        }
        String strUrl = null;
        Log.e("UploadFileToServer", "Response: " + responseString);
        if (responseString != null) {
            try {
                JSONObject jsonResult = new JSONObject(responseString);
                if (jsonResult.getInt("status") > 0) {// upload successfully
                    strUrl = jsonResult.getString("data");
                } else {
                    mode = -3;
                    if (jsonResult.getInt("status") == -1003) {
                        mode = -1;
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
                if (!isStop)
                    mode = -3;
            }
        }
        return strUrl;
    }

    @Override
    protected void onPostExecute(String resultUrl) {
        Log.e("UploadFileThumbToServer", "url: " + resultUrl);

//        new UploadFileToServer(msgId, filePath, toUserId, attachment);
        // show thong bao da upload xong
        if (FileMessageManager.getInstance().containFileMessage(msgId)) {
            // neu co roi thi get ra va gui di
            IMMessage mMessage = FileMessageManager.getInstance().getFileMessageByMsgid(msgId);

            int type = 1;
            if (mMessage.getType() == Constant.TYPE_PICTURE_SENT) {
                type = 1;
            } else if (mMessage.getType() == Constant.TYPE_AUDIO_SENT) {
                type = 2;
            } else if (mMessage.getType() == Constant.TYPE_FILE_SENT) {
                type = 8;
            }else if (mMessage.getType() == Constant.TYPE_VIDEO_SEND) {
                type = 9;
            }

            if (mMessage.getChatType() == Constant.CHAT_TYPE_GROUP) {
                mMessage.setThumbnailUrl(resultUrl);
//                Group group = GroupManager.getInstance().getGroup(mMessage.getToUserId());
//                Common.mSendPacketBusiness.sendFileToGroup(mMessage, attachment.getName(), attachment.getFileSize(),
//                        resultUrl, type, group.getGroupName());
            } else if (mMessage.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                mMessage.setThumbnailUrl(resultUrl);
//                Common.mSendPacketBusiness.sendFileToUser(mMessage, attachment.getName(), attachment.getFileSize(),
//                        resultUrl, type);
            } else if (mMessage.getChatType() == Constant.CHAT_TYPE_ROOM) {
                mMessage.setThumbnailUrl(resultUrl);
//                if (RoomManager.getInstance().getCurrentRoom() != null)
//                    Common.mSendPacketBusiness.sendMessageRoom(mMessage, RoomManager.getInstance().getCurrentRoom().getRoomId());
            }
            // update message
            IMMessage messageDb = Common.messageDb.getMessageByMsgId(mMessage.getMsgId());
            if (messageDb != null) {
                messageDb.setThumbnailUrl(resultUrl);
                Common.messageDb.updateThumbMessageVideo(messageDb);
//                Common.messageDb.updateMessageFileUrl(messageDb);

                //ban broad cast update list file
                NotifyService.notifyAddNewFile(messageDb);
            }
        } else {
            // chua co thi day vao day
            FileMessageManager.getInstance().putFileUrl(msgId, resultUrl);
        }

        super.onPostExecute(resultUrl);
    }
}
