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
import com.chatsdk.database.model.Group;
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
public class UploadFileToServer extends AsyncTask<Void, Integer, String> {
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

    public UploadFileToServer(int msgId, String filePath, int toUserId, Attachment attachment) {
        this.msgId = msgId;
        this.filePath = filePath;
        this.toUserId = toUserId;
        this.attachment = attachment;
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

            File sourceFile = new File(filePath);

            // Adding file data to http body
            entity.addPart("fileToUpload", new FileBody(sourceFile));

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
        Log.e("UploadFileToServer", "url: " + resultUrl);
        if (resultUrl == null) {
            // chuyen trang thai tin nhan thanh loi~
            // clear trong fileUploadManager
            ProgressManager.getInstance().removeProgressByMsgid(msgId);
            SendPacketBusiness.messageSendError(msgId, toUserId);
            if (!isStop) {
                if (mode == -1) {
                    // bao file too large
                    Utils.reportMessage(Common.context, Common.context.getString(R.string.chatsdk_file_too_large));
                } else if (mode == -2) {
                    Utils.reportMessage(Common.context, Common.context.getString(R.string.chatsdk_file_not_found));
                } else if (mode == -3) {
                    // loi upload
                    Utils.reportMessage(Common.context, Common.context.getString(R.string.chatsdk_upload_error));
                }
                return;
            }
        }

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
            }
//            else if (mMessage.getType() == Constant.TYPE_VIDEO_SEND) {
//                type = 9;
//            }

            if (mMessage.getChatType() == Constant.CHAT_TYPE_GROUP) {
                Group group = GroupManager.getInstance().getGroup(mMessage.getToUserId());
                Common.mSendPacketBusiness.sendFileToGroup(mMessage, attachment.getName(), attachment.getFileSize(),
                        resultUrl, type, group.getGroupName());
            } else if (mMessage.getChatType() == Constant.CHAT_TYPE_PRIVATE) {
                Common.mSendPacketBusiness.sendFileToUser(mMessage, attachment.getName(), attachment.getFileSize(),
                        resultUrl, type);
            } else if (mMessage.getChatType() == Constant.CHAT_TYPE_ROOM) {
                mMessage.setFileUrl(resultUrl);
                if (RoomManager.getInstance().getCurrentRoom() != null)
                    Common.mSendPacketBusiness.sendMessageRoom(mMessage, RoomManager.getInstance().getCurrentRoom().getRoomId());
            }else if (mMessage.getChatType() == Constant.CHAT_TYPE_BROADCAST) {
                Group group = BroadcastManager.getInstance().getBroadcast(mMessage.getToUserId());
                Common.mSendPacketBusiness.sendFileToBroadcast(mMessage, attachment.getName(), attachment.getFileSize(),
                        resultUrl, type, group.getGroupName());
            }
            // update message
            IMMessage messageDb = Common.messageDb.getMessageByMsgId(mMessage.getMsgId());
            if (messageDb != null) {
                messageDb.setFileUrl(resultUrl);
                Common.messageDb.updateMessageFileUrl(messageDb);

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
