package com.example.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.math.BigInteger
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Cipher

data class DiscoveredWatchTarget(
    val name: String,
    val host: String,
    val port: Int
)

/**
 * Installs the bundled Smartwatch APK automatically from the Tablet onto Wear OS without
 * requiring a file explorer on the watch:
 * 1) Direct ADB-over-Wi-Fi push (`SYNC` -> `/data/local/tmp/skoolzz-watch.apk` -> `pm install -r -d` -> `am start`)
 *    with automatic NSD + subnet discovery and persistent RSA-2048 ADB key handshake.
 * 2) Lightweight local Wi-Fi HTTP server (`:8765`) serving the APK directly for QR/browser fallback.
 */
object WatchApkInstaller {

    const val BUNDLED_WATCH_ASSET_NAME = "skoolzz-hs-smartwatch-app.apk"
    const val WATCH_COMPONENT = "com.aistudio.skoolzzhs.watch.mpqvxz/com.aistudio.skoolzzhs.watch.WatchMainActivity"
    private const val REMOTE_TMP_APK = "/data/local/tmp/skoolzz-watch.apk"
    private const val HTTP_PORT = 8765

    private const val A_SYNC = 0x434e5953
    private const val A_CNXN = 0x4e584e43
    private const val A_OPEN = 0x4e45504f
    private const val A_OKAY = 0x59414b4f
    private const val A_CLSE = 0x45534c43
    private const val A_WRTE = 0x45545257
    private const val A_AUTH = 0x48545541

    private const val AUTH_TOKEN = 1
    private const val AUTH_SIGNATURE = 2
    private const val AUTH_RSAPUBLICKEY = 3

    private const val ADB_VERSION = 0x01000000
    private const val MAX_PAYLOAD = 256 * 1024

    @Volatile
    private var httpServerSocket: ServerSocket? = null

    fun hasBundledWatchApk(context: Context): Boolean = runCatching {
        context.assets.list("")?.contains(BUNDLED_WATCH_ASSET_NAME) == true
    }.getOrDefault(false)

    fun getLocalWifiIp(context: Context): String? {
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val active = cm?.activeNetwork
            val props = active?.let { cm.getLinkProperties(it) }
            val v4 = props?.linkAddresses?.firstOrNull { it.address is Inet4Address && !it.address.isLoopbackAddress }
            if (v4 != null) return v4.address.hostAddress
        }
        runCatching {
            val ifaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching
            for (iface in ifaces) {
                if (!iface.isUp || iface.isLoopback) continue
                for (addr in iface.inetAddresses) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        return addr.hostAddress
                    }
                }
            }
        }
        return null
    }

    /**
     * Discovers potential Wear OS ADB-over-Wi-Fi targets via NSD (`_adb._tcp.`, `_adb-tls-connect._tcp.`)
     * and fast local /24 subnet port 5555 probing.
     */
    suspend fun discoverWatchAdbTargets(context: Context): List<DiscoveredWatchTarget> = withContext(Dispatchers.IO) {
        val found = ConcurrentHashMap<String, DiscoveredWatchTarget>()
        val nsd = runCatching { context.getSystemService(Context.NSD_SERVICE) as? NsdManager }.getOrNull()
        val listeners = mutableListOf<NsdManager.DiscoveryListener>()

        if (nsd != null) {
            listOf("_adb._tcp.", "_adb-tls-connect._tcp.").forEach { serviceType ->
                val listener = object : NsdManager.DiscoveryListener {
                    override fun onDiscoveryStarted(regType: String) {}
                    override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                        @Suppress("DEPRECATION")
                        nsd.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                            override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) {}
                            override fun onServiceResolved(resolved: NsdServiceInfo) {
                                @Suppress("DEPRECATION")
                                val host = resolved.host?.hostAddress ?: return
                                val port = resolved.port.takeIf { it > 0 } ?: 5555
                                found["$host:$port"] = DiscoveredWatchTarget(
                                    name = resolved.serviceName.ifBlank { "Wear OS ($host)" },
                                    host = host,
                                    port = port
                                )
                            }
                        })
                    }
                    override fun onServiceLost(serviceInfo: NsdServiceInfo) {}
                    override fun onDiscoveryStopped(serviceType: String) {}
                    override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {}
                    override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
                }
                listeners += listener
                runCatching { nsd.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener) }
            }
        }

        val myIp = getLocalWifiIp(context)
        if (!myIp.isNullOrBlank()) {
            val parts = myIp.split(".")
            if (parts.size == 4) {
                val prefix = "${parts[0]}.${parts[1]}.${parts[2]}"
                coroutineScope {
                    (1..254).chunked(32).forEach { chunk ->
                        chunk.map { lastOctet ->
                            async {
                                val candidate = "$prefix.$lastOctet"
                                if (candidate == myIp) return@async
                                runCatching {
                                    Socket().use { sock ->
                                        sock.connect(InetSocketAddress(candidate, 5555), 140)
                                        found["$candidate:5555"] = DiscoveredWatchTarget(
                                            name = "Uhr im WLAN ($candidate)",
                                            host = candidate,
                                            port = 5555
                                        )
                                    }
                                }
                            }
                        }.awaitAll()
                    }
                }
            }
        } else {
            delay(800L)
        }

        listeners.forEach { l -> runCatching { nsd?.stopServiceDiscovery(l) } }
        found.values.sortedBy { it.host }
    }

    /**
     * Connects to [host]:[port] via pure-Kotlin ADB TCP, pushes the bundled smartwatch APK,
     * executes `pm install -r -d`, and launches the watch app directly.
     */
    suspend fun installWatchApkOverWifiAdb(
        context: Context,
        host: String,
        port: Int = 5555,
        onProgress: (String) -> Unit
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(host.isNotBlank()) { "Bitte IP-Adresse der Uhr angeben." }
            val apkBytes = context.assets.open(BUNDLED_WATCH_ASSET_NAME).use { it.readBytes() }
            require(apkBytes.isNotEmpty()) { "Gebündelte Uhr-APK ist leer." }

            onProgress("Verbinde mit Uhr $host:$port …")
            val keyPair = loadOrCreateAdbKeyPair(context)

            Socket().use { socket ->
                socket.soTimeout = 25_000
                socket.connect(InetSocketAddress(host.trim(), port), 6_000)
                val input = socket.getInputStream()
                val output = socket.getOutputStream()

                sendPacket(output, A_CNXN, ADB_VERSION, MAX_PAYLOAD, "host::\u0000".toByteArray(Charsets.UTF_8))

                var signatureSent = false
                var connected = false
                while (!connected) {
                    val pkt = readPacket(input)
                    when (pkt.command) {
                        A_CNXN -> connected = true
                        A_AUTH -> {
                            if (pkt.arg0 == AUTH_TOKEN) {
                                if (!signatureSent) {
                                    signatureSent = true
                                    onProgress("ADB-Schlüssel signieren (ggf. auf Uhr 'Immer zulassen' tippen)…")
                                    val sig = signAdbToken(pkt.payload, keyPair.private)
                                    sendPacket(output, A_AUTH, AUTH_SIGNATURE, 0, sig)
                                } else {
                                    onProgress("Bitte RSA-Abfrage auf der Smartwatch bestätigen…")
                                    val pubStruct = encodeAndroidRsaPublicKey(keyPair.public as RSAPublicKey, "skoolzz-tablet")
                                    sendPacket(output, A_AUTH, AUTH_RSAPUBLICKEY, 0, pubStruct)
                                }
                            } else {
                                error("Unbekannte ADB-Auth-Antwort (${pkt.arg0}).")
                            }
                        }
                        else -> error("Unerwartete ADB-Antwort vor Verbindungsaufbau (cmd=${pkt.command}).")
                    }
                }

                onProgress("Übertrage Uhr-APK (${apkBytes.size / 1024} KB) an Smartwatch…")
                pushApkViaSync(input, output, apkBytes, REMOTE_TMP_APK) { pct ->
                    if (pct % 25 == 0) {
                        onProgress("Übertrage Uhr-APK: $pct%…")
                    }
                }

                onProgress("Installiere App direkt auf der Uhr (pm install)…")
                val installOut = runAdbShell(input, output, "pm install -r -d $REMOTE_TMP_APK && rm -f $REMOTE_TMP_APK")
                if (!installOut.contains("Success", ignoreCase = true)) {
                    error("Installation auf Uhr fehlgeschlagen: ${installOut.ifBlank { "keine Antwort" }}")
                }

                onProgress("Starte \$koolZZ HS auf der Smartwatch…")
                runAdbShell(input, output, "am start -n $WATCH_COMPONENT")
                "Fertig! \$koolZZ HS (v2.0) wurde erfolgreich auf der Smartwatch ($host:$port) installiert und gestartet."
            }
        }
    }

    /**
     * Starts an in-process HTTP download endpoint serving the bundled smartwatch APK on LAN port 8765.
     */
    fun startLocalApkHttpServer(context: Context): Result<String> = runCatching {
        val ip = getLocalWifiIp(context) ?: error("Kein aktives WLAN gefunden.")
        if (httpServerSocket != null && !httpServerSocket!!.isClosed) {
            return@runCatching "http://$ip:$HTTP_PORT/$BUNDLED_WATCH_ASSET_NAME"
        }
        val appCtx = context.applicationContext
        val server = ServerSocket(HTTP_PORT)
        httpServerSocket = server
        Thread {
            while (!server.isClosed) {
                val client = runCatching { server.accept() }.getOrNull() ?: break
                Thread {
                    client.use { sock ->
                        runCatching {
                            val reqLine = sock.getInputStream().bufferedReader().readLine().orEmpty()
                            val bytes = appCtx.assets.open(BUNDLED_WATCH_ASSET_NAME).use { it.readBytes() }
                            val out = sock.getOutputStream()
                            val headers = buildString {
                                append("HTTP/1.1 200 OK\r\n")
                                append("Content-Type: application/vnd.android.package-archive\r\n")
                                append("Content-Disposition: attachment; filename=\"$BUNDLED_WATCH_ASSET_NAME\"\r\n")
                                append("Content-Length: ${bytes.size}\r\n")
                                append("Connection: close\r\n\r\n")
                            }.toByteArray(Charsets.US_ASCII)
                            out.write(headers)
                            if (!reqLine.startsWith("HEAD", ignoreCase = true)) {
                                out.write(bytes)
                            }
                            out.flush()
                        }
                    }
                }.start()
            }
        }.start()
        "http://$ip:$HTTP_PORT/$BUNDLED_WATCH_ASSET_NAME"
    }

    fun stopLocalApkHttpServer() {
        runCatching { httpServerSocket?.close() }
        httpServerSocket = null
    }

    private fun pushApkViaSync(
        input: InputStream,
        output: OutputStream,
        apkBytes: ByteArray,
        remotePath: String,
        onPercent: (Int) -> Unit
    ) {
        val localId = 1
        sendPacket(output, A_OPEN, localId, 0, "sync:\u0000".toByteArray(Charsets.UTF_8))
        val remoteId = awaitRemoteId(input, localId)

        val stream = ByteArrayOutputStream()
        val sendSpec = "$remotePath,33204".toByteArray(Charsets.UTF_8)
        stream.write("SEND".toByteArray(Charsets.US_ASCII))
        stream.write(intLe(sendSpec.size))
        stream.write(sendSpec)

        var offset = 0
        var lastPct = -1
        while (offset < apkBytes.size) {
            val len = minOf(64 * 1024, apkBytes.size - offset)
            stream.write("DATA".toByteArray(Charsets.US_ASCII))
            stream.write(intLe(len))
            stream.write(apkBytes, offset, len)
            offset += len

            if (stream.size() >= 128 * 1024 || offset == apkBytes.size) {
                if (offset == apkBytes.size) {
                    val mtime = (System.currentTimeMillis() / 1000L).toInt()
                    stream.write("DONE".toByteArray(Charsets.US_ASCII))
                    stream.write(intLe(mtime))
                }
                sendPacket(output, A_WRTE, localId, remoteId, stream.toByteArray())
                awaitOkay(input, localId, remoteId)
                stream.reset()
                val pct = (offset * 100L / apkBytes.size).toInt()
                if (pct != lastPct) {
                    lastPct = pct
                    onPercent(pct)
                }
            }
        }

        // Wait for SYNC OKAY/FAIL response wrapped in WRTE
        val replyBuf = readUntilSyncReplyOrClose(input, output, localId, remoteId)
        val replyStr = String(replyBuf, Charsets.US_ASCII)
        if (replyStr.startsWith("FAIL")) {
            error("ADB Sync Fehler: $replyStr")
        }
        sendPacket(output, A_CLSE, localId, remoteId, ByteArray(0))
        drainClose(input, localId)
    }

    private fun runAdbShell(input: InputStream, output: OutputStream, command: String): String {
        val localId = 2
        sendPacket(output, A_OPEN, localId, 0, "shell:$command\u0000".toByteArray(Charsets.UTF_8))
        val remoteId = awaitRemoteId(input, localId)
        val out = ByteArrayOutputStream()
        while (true) {
            val pkt = readPacket(input)
            when (pkt.command) {
                A_WRTE -> {
                    out.write(pkt.payload)
                    sendPacket(output, A_OKAY, localId, remoteId, ByteArray(0))
                }
                A_CLSE -> {
                    sendPacket(output, A_CLSE, localId, remoteId, ByteArray(0))
                    break
                }
            }
        }
        return out.toString(Charsets.UTF_8.name()).trim()
    }

    private fun awaitRemoteId(input: InputStream, localId: Int): Int {
        while (true) {
            val pkt = readPacket(input)
            if (pkt.command == A_OKAY && pkt.arg1 == localId) {
                return pkt.arg0
            }
            if (pkt.command == A_CLSE && pkt.arg1 == localId) {
                error("ADB Stream wurde von der Uhr abgelehnt.")
            }
        }
    }

    private fun awaitOkay(input: InputStream, localId: Int, remoteId: Int) {
        while (true) {
            val pkt = readPacket(input)
            if (pkt.command == A_OKAY && pkt.arg1 == localId && pkt.arg0 == remoteId) return
            if (pkt.command == A_CLSE && pkt.arg1 == localId) error("ADB Verbindung vorzeitig geschlossen.")
        }
    }

    private fun readUntilSyncReplyOrClose(
        input: InputStream,
        output: OutputStream,
        localId: Int,
        remoteId: Int
    ): ByteArray {
        val out = ByteArrayOutputStream()
        while (true) {
            val pkt = readPacket(input)
            when (pkt.command) {
                A_WRTE -> {
                    out.write(pkt.payload)
                    sendPacket(output, A_OKAY, localId, remoteId, ByteArray(0))
                    if (out.size() >= 8) return out.toByteArray()
                }
                A_CLSE -> return out.toByteArray()
            }
        }
    }

    private fun drainClose(input: InputStream, localId: Int) {
        runCatching {
            while (true) {
                val pkt = readPacket(input)
                if (pkt.command == A_CLSE && pkt.arg1 == localId) break
            }
        }
    }

    private data class AdbPacket(
        val command: Int,
        val arg0: Int,
        val arg1: Int,
        val payload: ByteArray
    )

    private fun sendPacket(out: OutputStream, cmd: Int, arg0: Int, arg1: Int, data: ByteArray) {
        val crc = data.sumOf { it.toInt() and 0xFF }
        val hdr = ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(cmd)
            .putInt(arg0)
            .putInt(arg1)
            .putInt(data.size)
            .putInt(crc)
            .putInt(cmd xor -1)
            .array()
        out.write(hdr)
        if (data.isNotEmpty()) out.write(data)
        out.flush()
    }

    private fun readPacket(input: InputStream): AdbPacket {
        val hdr = readExact(input, 24)
        val bb = ByteBuffer.wrap(hdr).order(ByteOrder.LITTLE_ENDIAN)
        val cmd = bb.int
        val arg0 = bb.int
        val arg1 = bb.int
        val len = bb.int
        bb.int // crc
        bb.int // magic
        val payload = if (len > 0) readExact(input, len) else ByteArray(0)
        return AdbPacket(cmd, arg0, arg1, payload)
    }

    private fun readExact(input: InputStream, len: Int): ByteArray {
        val buf = ByteArray(len)
        var pos = 0
        while (pos < len) {
            val r = input.read(buf, pos, len - pos)
            if (r < 0) error("ADB-Verbindung unterbrochen.")
            pos += r
        }
        return buf
    }

    private fun intLe(v: Int): ByteArray =
        ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(v).array()

    private fun loadOrCreateAdbKeyPair(context: Context): KeyPair {
        val privFile = File(context.filesDir, "skoolzz_adb_rsa.priv")
        val pubFile = File(context.filesDir, "skoolzz_adb_rsa.pub")
        if (privFile.exists() && pubFile.exists()) {
            val loaded = runCatching {
                val kf = KeyFactory.getInstance("RSA")
                val priv = kf.generatePrivate(PKCS8EncodedKeySpec(privFile.readBytes()))
                val pub = kf.generatePublic(X509EncodedKeySpec(pubFile.readBytes()))
                KeyPair(pub, priv)
            }.getOrNull()
            if (loaded != null) return loaded
        }
        val gen = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }
        val pair = gen.generateKeyPair()
        runCatching {
            privFile.writeBytes(pair.private.encoded)
            pubFile.writeBytes(pair.public.encoded)
        }
        return pair
    }

    /**
     * Signs the 20-byte ADB challenge token with PKCS#1 v1.5 SHA-1 padding (exact Android adbd format).
     */
    private fun signAdbToken(token: ByteArray, privateKey: PrivateKey): ByteArray {
        val sha1Prefix = byteArrayOf(
            0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2B, 0x0E,
            0x03, 0x02, 0x1A, 0x05, 0x00, 0x04, 0x14
        )
        val digestInfo = sha1Prefix + token
        val cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding")
        cipher.init(Cipher.ENCRYPT_MODE, privateKey)
        return cipher.doFinal(digestInfo)
    }

    /**
     * Encodes an RSA-2048 public key into Android's `RSAPublicKey` struct:
     * uint32 len(64), uint32 n0inv, uint32 n[64], uint32 rr[64], uint32 exponent (65537)
     * then Base64-encodes it with ` <label>\0`.
     */
    private fun encodeAndroidRsaPublicKey(pub: RSAPublicKey, label: String): ByteArray {
        val keySizeWords = 64 // 2048 bits / 32 bits
        val n = pub.modulus
        val r32 = BigInteger.ONE.shiftLeft(32)
        val n0inv = r32.subtract(n.modInverse(r32)).toInt()
        val r = BigInteger.ONE.shiftLeft(2048)
        val rr = r.multiply(r).mod(n)

        val bb = ByteBuffer.allocate(524).order(ByteOrder.LITTLE_ENDIAN)
        bb.putInt(keySizeWords)
        bb.putInt(n0inv)
        var remN = n
        val mask32 = r32.subtract(BigInteger.ONE)
        for (i in 0 until keySizeWords) {
            bb.putInt(remN.and(mask32).toInt())
            remN = remN.shiftRight(32)
        }
        var remRr = rr
        for (i in 0 until keySizeWords) {
            bb.putInt(remRr.and(mask32).toInt())
            remRr = remRr.shiftRight(32)
        }
        bb.putInt(pub.publicExponent.toInt())

        val b64 = android.util.Base64.encodeToString(bb.array(), android.util.Base64.NO_WRAP)
        return "$b64 $label\u0000".toByteArray(Charsets.US_ASCII)
    }
}
