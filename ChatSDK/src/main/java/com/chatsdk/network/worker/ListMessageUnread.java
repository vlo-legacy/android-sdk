package com.chatsdk.network.worker;


import com.chatsdk.common.Constant;
import com.chatsdk.network.packet.Packet;

/**
 * tantn
 * LIST_UNREAD_MESSAGES | DATA={"done":1,"list":[
 * {"id":99699807,"status":1,"created":1449306483,"receiverId":35649,"fileLength":0,"fileName":"ios_file_img.jpg","msgId":99699807,"senderId":35668,"type":1,"serviceType":121,"deleted":0,"url":"http://chatsdk.com/api/public_html/file_upload/99699807_35668_ios_file_img.jpg","modified":1449306483},
 * {"status":1,"created":1449290027986,"receiverId":35649,"msgId":99682631,"senderId":35668,"serviceType":5,"msg":"asasdsdas","deleted":0,"modified":1449290027986},
 * {"status":1,"created":1449303693709,"receiverId":35649,"msgId":99697022,"senderId":35668,"serviceType":5,"msg":"aksdkasd","deleted":0,"modified":1449303693709},
 * {"status":1,"created":1449304540605,"receiverId":35649,"msgId":99697874,"senderId":35668,"serviceType":5,"msg":"asd sasdasdasd","deleted":0,"modified":1449304540605},
 * {"status":1,"created":1449304543873,"receiverId":35649,"msgId":99697875,"senderId":35668,"serviceType":5,"msg":"asd","deleted":0,"modified":1449304543873},
 * {"status":1,"created":1449304546473,"receiverId":35649,"msgId":99697876,"senderId":35668,"serviceType":5,"msg":"adsd","deleted":0,"modified":1449304546473},
 * {"status":1,"created":1449304548797,"receiverId":35649,"msgId":99697877,"senderId":35668,"serviceType":5,"msg":"asd","deleted":0,"modified":1449304548797},
 * {"status":1,"created":1449304549662,"receiverId":35649,"msgId":99697878,"senderId":35668,"serviceType":5,"msg":"asd","deleted":0,"modified":1449304549662},
 * {"status":1,"created":1449304550197,"receiverId":35649,"msgId":99697879,"senderId":35668,"serviceType":5,"msg":"asd","deleted":0,"modified":1449304550197},
 * {"status":1,"created":1449304550763,"receiverId":35649,"msgId":99697880,"senderId":35668,"serviceType":5,"msg":"asd","deleted":0,"modified":1449304550763},
 * {"status":1,"created":1449304551329,"receiverId":35649,"msgId":99697881,"senderId":35668,"serviceType":5,"msg":"asd","deleted":0,"modified":1449304551329},
 * {"status":1,"created":1449479737185,"receiverId":35649,"msgId":99872727,"senderId":35668,"serviceType":5,"msg":"jbi","deleted":0,"modified":1449479737185},
 * {"status":1,"created":1449482251369,"receiverId":35649,"msgId":99875564,"senderId":35668,"serviceType":5,"msg":"sfjnjsdf","deleted":0,"modified":1449482251369},
 * {"status":1,"created":1449484059261,"receiverId":35649,"msgId":99877216,"senderId":35668,"serviceType":5,"msg":"lolalo","deleted":0,"modified":1449484059261}
 * ]}
 *
 * type: 1 private, 2 group
 * chatId: userId/groupId
 * status: 1tich, 2 tich (sent/dilivery/seen...)
 */
public class ListMessageUnread extends ProcessorBase {

    @Override
    public void process(Packet packet) {
        packet.decodeJson();
        ListMessage.handlerPacketMessage(packet, Constant.MESSAGE_UNREAD);
    }
}
