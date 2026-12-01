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

/**
 * Tautan Bluetooth Classic (RFCOMM) antar-dua HP. Pesan berupa satu baris teks.
 * HP 1 menunggu (server), HP 2 menyambung (klien). Kedua HP harus sudah dipasangkan (pair)
 * sekali lewat Pengaturan Bluetooth Android.
 */
@SuppressLint("MissingPermission") // izin BLUETOOTH_CONNECT diminta di MainActivity sebelum dipakai
class BtLink(
    private val onPesan: (String) -> Unit,
    private val onStatus: (String) -> Unit,
    private val onTerputus: () -> Unit,
) {
    companion object {
        val UUID_SONALAB: UUID = UUID.fromString("5e0a1ab0-0000-4000-8000-00805f9b34fb")
    }

    private var server: BluetoothServerSocket? = null
    private var socket: BluetoothSocket? = null
    private var keluar: OutputStream? = null
    @Volatile private var tutup = false

    val tersambung: Boolean get() = socket?.isConnected == true

    fun tunggu(adapter: BluetoothAdapter) {
        batal()
        tutup = false
        Thread {
            try {
                onStatus("Menunggu HP lain menyambung...")
                server = adapter.listenUsingRfcommWithServiceRecord("SonaLab", UUID_SONALAB)
                val s = server!!.accept()
                try { server?.close() } catch (_: Exception) {}
                pasang(s)
            } catch (e: Exception) {
                if (!tutup) onStatus("Gagal menunggu: ${e.message}")
            }
        }.start()
    }

    fun sambung(adapter: BluetoothAdapter, device: BluetoothDevice) {
        batal()
        tutup = false
        Thread {
            try {
                onStatus("Menyambung ke ${device.name ?: device.address}...")
                adapter.cancelDiscovery()
                val s = device.createRfcommSocketToServiceRecord(UUID_SONALAB)
                s.connect()
                pasang(s)
            } catch (e: Exception) {
                if (!tutup) onStatus("Gagal menyambung: ${e.message}. Pastikan HP 1 sudah menekan 'Tunggu'.")
            }
        }.start()
    }

    private fun pasang(s: BluetoothSocket) {
        socket = s
        keluar = s.outputStream
        onStatus("Tersambung ke ${s.remoteDevice.name ?: s.remoteDevice.address}")
        val baca = BufferedReader(InputStreamReader(s.inputStream))
        try {
            while (!tutup) {
                val baris = baca.readLine() ?: break
                onPesan(baris)
            }
        } catch (_: Exception) {
            /* terputus */
        }
        if (!tutup) {
            batal()
            onStatus("Sambungan terputus.")
            onTerputus()
        }
    }

    fun kirim(baris: String) {
        val o = keluar ?: return
        Thread {
            try {
                synchronized(this) {
                    o.write((baris + "\n").toByteArray())
                    o.flush()
                }
            } catch (_: Exception) {
                /* diurus pembaca */
            }
        }.start()
    }

    fun batal() {
        tutup = true
        try { server?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}
        server = null
        socket = null
        keluar = null
    }
}
