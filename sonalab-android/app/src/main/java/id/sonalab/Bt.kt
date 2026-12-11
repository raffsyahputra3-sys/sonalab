package id.sonalab

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStream
import java.util.UUID
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Tautan Bluetooth Classic (RFCOMM). Pesan berupa satu baris teks.
 *
 * Topologi bintang:
 *  - HP 1 (pusat) menunggu dan menerima sampai [Ranging.MAKS_PEMANCAR] HP pemancar. Tiap HP pemancar
 *    diberi nomor slot 1..3 (= HP 2..4) lewat pesan HALO.
 *  - HP pemancar menyambung ke HP 1 (slot 0 dari sudut pandang klien).
 * Semua HP harus sudah dipasangkan (pair) dengan HP 1 lewat Pengaturan Bluetooth Android.
 */
@SuppressLint("MissingPermission") // izin BLUETOOTH_CONNECT diminta di MainActivity sebelum dipakai
class BtLink(
    /** (slot pengirim, baris). Di HP pemancar, pengirim selalu slot 0 (HP 1). */
    private val onPesan: (Int, String) -> Unit,
    private val onStatus: (String) -> Unit,
    /** slot yang terputus (di HP pemancar: 0 = sambungan ke HP 1). */
    private val onTerputus: (Int) -> Unit,
) {
    companion object {
        val UUID_SONALAB: UUID = UUID.fromString("5e0a1ab0-0000-4000-8000-00805f9b34fb")
    }

    class Koneksi(val socket: BluetoothSocket, val keluar: OutputStream, val nama: String, val slot: Int)

    private val koneksi = CopyOnWriteArrayList<Koneksi>()
    private var server: BluetoothServerSocket? = null
    private var adapterServer: BluetoothAdapter? = null
    @Volatile private var tutup = false
    @Volatile private var modePusat = false

    val tersambung: Boolean get() = koneksi.any { it.socket.isConnected }
    val jumlah: Int get() = koneksi.size
    /** (slot, nama perangkat) yang tersambung, urut slot. */
    fun daftar(): List<Pair<Int, String>> = koneksi.map { it.slot to it.nama }.sortedBy { it.first }

    // ---------- HP 1: terima banyak HP pemancar ----------
    fun tunggu(adapter: BluetoothAdapter) {
        batal()
        tutup = false
        modePusat = true
        adapterServer = adapter
        dengarkan()
    }

    @Volatile private var mendengar = false

    @Synchronized
    private fun dengarkan() {
        val a = adapterServer ?: return
        if (tutup || mendengar) return
        mendengar = true
        Thread {
            try {
                // Socket "insecure": lebih andal untuk RFCOMM antar-HP yang sudah di-pair. Socket "secure"
                // sering gagal handshake walau di Pengaturan Bluetooth kedua HP sudah tampak tersambung.
                val sv = a.listenUsingInsecureRfcommWithServiceRecord("SonaLab", UUID_SONALAB)
                server = sv
                onStatus(if (koneksi.isEmpty()) "Menunggu HP lain menyambung..." else "Tersambung ${koneksi.size} HP, menunggu HP lain...")
                var gagal = 0
                while (!tutup && koneksi.size < Ranging.MAKS_PEMANCAR) {
                    // Satu percobaan gagal tidak boleh mematikan pendengar; coba lagi beberapa kali
                    // agar Penerima masih sempat menyambung tanpa harus menekan "Mulai ulang menunggu".
                    val s = try {
                        sv.accept()
                    } catch (e: Exception) {
                        if (tutup) break
                        if (++gagal >= 5) throw e
                        Thread.sleep(300)
                        continue
                    } ?: break
                    gagal = 0
                    val slot = (1..Ranging.MAKS_PEMANCAR).first { k -> koneksi.none { it.slot == k } }
                    val k = Koneksi(s, s.outputStream, s.remoteDevice.name ?: s.remoteDevice.address, slot)
                    koneksi.add(k)
                    onStatus("HP ${slot + 1} tersambung: ${k.nama}")
                    kirimKe(slot, Protokol.halo(slot))
                    Thread { baca(k) }.start()
                }
            } catch (e: Exception) {
                if (!tutup && koneksi.isEmpty()) onStatus("Gagal menunggu: ${e.message}")
            } finally {
                try { server?.close() } catch (_: Exception) {}
                server = null
                mendengar = false
            }
        }.start()
    }

    // ---------- HP pemancar: sambung ke HP 1 ----------
    fun sambung(adapter: BluetoothAdapter, device: BluetoothDevice) {
        batal()
        tutup = false
        modePusat = false
        Thread {
            try {
                onStatus("Menyambung ke ${device.name ?: device.address}...")
                adapter.cancelDiscovery()
                // Socket "insecure": cocok dengan pendengar (insecure) di HP 1 dan tidak gagal
                // handshake pada HP yang sudah di-pair.
                val s = device.createInsecureRfcommSocketToServiceRecord(UUID_SONALAB)
                try {
                    s.connect()
                } catch (e: Exception) {
                    try { s.close() } catch (_: Exception) {}
                    throw e
                }
                val k = Koneksi(s, s.outputStream, device.name ?: device.address, 0)
                koneksi.add(k)
                onStatus("Tersambung ke ${k.nama}")
                baca(k)
            } catch (e: Exception) {
                if (!tutup) onStatus("Gagal menyambung: ${e.message}. Pastikan HP 1 sudah menekan 'Tunggu'.")
            }
        }.start()
    }

    private fun baca(k: Koneksi) {
        try {
            val r = BufferedReader(InputStreamReader(k.socket.inputStream))
            while (!tutup) {
                val baris = r.readLine() ?: break
                onPesan(k.slot, baris)
            }
        } catch (_: Exception) {
            /* terputus */
        }
        if (tutup) return
        koneksi.remove(k)
        try { k.socket.close() } catch (_: Exception) {}
        onStatus(if (modePusat) "HP ${k.slot + 1} (${k.nama}) terputus." else "Sambungan terputus.")
        onTerputus(k.slot)
        if (modePusat) dengarkan() // buka lagi tempat untuk HP yang terputus
    }

    private fun tulis(k: Koneksi, baris: String) {
        Thread {
            try {
                synchronized(k) {
                    k.keluar.write((baris + "\n").toByteArray())
                    k.keluar.flush()
                }
            } catch (_: Exception) {
                /* diurus pembaca */
            }
        }.start()
    }

    /** Kirim ke semua sambungan. */
    fun kirim(baris: String) = koneksi.forEach { tulis(it, baris) }

    fun kirimKe(slot: Int, baris: String) = koneksi.filter { it.slot == slot }.forEach { tulis(it, baris) }

    fun batal() {
        tutup = true
        try { server?.close() } catch (_: Exception) {}
        server = null
        koneksi.forEach { try { it.socket.close() } catch (_: Exception) {} }
        koneksi.clear()
    }
}
