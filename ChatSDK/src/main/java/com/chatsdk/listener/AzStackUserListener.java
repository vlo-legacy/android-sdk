package com.chatsdk.listener;

import org.json.JSONArray;

import java.util.List;

public interface AzStackUserListener {
    /**
     * get thông tin của user
     * ChatSDK SDK cần lấy thông tin của user(friend, user khác, ...) như name, avatar, phonenumber để hiển thị trong các trường hợp có tin nhắn đến (hiện notification) hoặc hiển thị tên trong màn hình chat,...
     * Trong phương thức này, client cần lấy các thông tin user và gọi hàm getUserInfoComplete(JsonObject jsonContact)
     * Trong đó jsonContact chứa các trường thông tin:
     * + AzStackUserId[String]: định danh của user (trường này bắt buộc truyền vào)
     * + name[String]: tên hiển thị (không bắt buộc), nếu không truyền vào sẽ hiển thị là "noname"
     * + avatar[String]: url/filepath của avatar (không bắt buộc)
     * + phoneNumber[String]: số điện thoại (không bắt buộc)
     * + status(int): ==1:online, =0:offline (không bắt buộc)
     * + lastVisitDate(long): Thời gian online cuối cùng của user (millisecond)(không bắt buộc)
     *
     * @param azStackUserIds: định danh của client
     * @param purpose:       tham số này sẽ forward khi gọi hàm getUserInfoComplete
     */
    public void getUserInfo(List<String> azStackUserIds, int purpose);

    /**
     * gọi khi có yêu cầu hiển thị màn contactinfo
     *
     * @param azStackUserId: định danh của client
     */
    public void viewUserInfo(String azStackUserId);

    /**
     * List Friend được yêu cầu truyền vào khi có các sự kiện:
     *
     * 1 Hiển thị list contact để tạo group
     * 2 Chọn thêm contact để add vào group
     * 3 Chọn contact cho chức năng forward file
     */
    public JSONArray getListFriend();
}
