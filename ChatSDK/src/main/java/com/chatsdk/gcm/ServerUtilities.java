/*
 * Copyright 2012 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.chatsdk.gcm;

import android.content.Context;

import com.chatsdk.common.Constant;
import com.chatsdk.common.PrefUtils;
import com.chatsdk.network.connect.PacketSenderThread;
import com.chatsdk.network.packet.Packet;
import com.chatsdk.network.packet.ServiceType;

/**
 * Helper class used to communicate with the demo server.
 */
public final class ServerUtilities {

    /**
     * Register this account/device pair within the server.
     */
    public static void register(final Context context, String regId, String bundleId) {
        PrefUtils.putString(Constant.PREF_GCM_TOKEN, regId);
        Packet packet = new Packet(ServiceType.REGISTER_PUSH_NOTIFICATION);
        packet.setField("id", regId);
        packet.setField("type", 1);
        packet.setField("appBundleId", bundleId);
        PacketSenderThread.getInstance().send(packet);
    }

    /**
     * Unregister this account/device pair within the server.
     */
    public static void unregister(final Context context, final String regId) {
        Packet packet = new Packet(ServiceType.UNREGISTER_PUSH_NOTIFICATION);
        packet.setField("id", regId);
        PacketSenderThread.getInstance().send(packet);
    }
}
