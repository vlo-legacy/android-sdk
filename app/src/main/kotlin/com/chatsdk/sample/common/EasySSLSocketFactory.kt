package com.chatsdk.sample.common

import java.io.IOException
import java.net.Socket
import java.net.UnknownHostException
import java.security.KeyManagementException
import java.security.KeyStore
import java.security.KeyStoreException
import java.security.NoSuchAlgorithmException
import java.security.UnrecoverableKeyException
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import org.apache.http.conn.ssl.SSLSocketFactory

class EasySSLSocketFactory(truststore: KeyStore) : SSLSocketFactory(truststore) {
    
    private val sslContext: SSLContext = SSLContext.getInstance("TLS")

    init {
        val tm = object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {
                // Trust all clients
            }

            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {
                // Trust all servers
            }

            override fun getAcceptedIssuers(): Array<X509Certificate>? = null
        }

        sslContext.init(null, arrayOf<TrustManager>(tm), null)
    }

    override fun createSocket(socket: Socket, host: String, port: Int, autoClose: Boolean): Socket {
        return sslContext.socketFactory.createSocket(socket, host, port, autoClose)
    }

    override fun createSocket(): Socket {
        return sslContext.socketFactory.createSocket()
    }
} 