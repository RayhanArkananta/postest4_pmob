package com.rayhan.postest384

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.rayhan.postest384.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase
    private val appExecutor = AppExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = AppDatabase.getDatabase(this)

        val statusList = listOf("Menikah", "Belum Menikah", "Cerai")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spStatus.adapter = adapter

        loadData()

        binding.btnSimpan.setOnClickListener {
            saveData()
        }

        binding.btnReset.setOnClickListener {
            appExecutor.diskIO.execute {
                db.wargaDao().deleteAll()
                appExecutor.mainThread.execute {
                    Toast.makeText(this, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
                    loadData()
                }
            }
        }
    }

    private fun saveData() {
        val nama = binding.etNama.text.toString()
        val nik = binding.etNik.text.toString()
        val kab = binding.etKabupaten.text.toString()
        val kec = binding.etKecamatan.text.toString()
        val desa = binding.etDesa.text.toString()
        val rt = binding.etRt.text.toString()
        val rw = binding.etRw.text.toString()
        val jk =
            if (binding.rbLaki.isChecked) "Laki-Laki" else if (binding.rbPerempuan.isChecked) "Perempuan" else ""
        val status = binding.spStatus.selectedItem.toString()

        if (nama.isEmpty() || nik.isEmpty() || kab.isEmpty() || kec.isEmpty() || desa.isEmpty() || rt.isEmpty() || rw.isEmpty() || jk.isEmpty()) {
            Toast.makeText(this, "Semua data wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        if (!nik.all { it.isDigit() }) {
            Toast.makeText(this, "NIK harus berupa angka!", Toast.LENGTH_SHORT).show()
            return
        }

        val warga = Warga(
            nama = nama,
            nik = nik,
            kabupaten = kab,
            kecamatan = kec,
            desa = desa,
            rt = rt,
            rw = rw,
            jenisKelamin = jk,
            statusPernikahan = status
        )

        appExecutor.diskIO.execute {
            db.wargaDao().insert(warga)
            appExecutor.mainThread.execute {
                Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                loadData()

                binding.etNama.text?.clear()
                binding.etNik.text?.clear()
                binding.etKabupaten.text?.clear()
                binding.etKecamatan.text?.clear()
                binding.etDesa.text?.clear()
                binding.etRt.text?.clear()
                binding.etRw.text?.clear()
                binding.rgGender.clearCheck()
                binding.spStatus.setSelection(0)
            }
        }
    }


    private fun loadData() {
        appExecutor.diskIO.execute {
            val list = db.wargaDao().getAll()
            val text = if (list.isEmpty()) {
                "Daftar Warga Negara:\nBelum ada data warga yang tersimpan."
            } else {
                val sb = StringBuilder("Daftar Warga Negara:\n")
                list.forEachIndexed { index, warga ->
                    sb.append("${index + 1}. ${warga.nama} (${warga.jenisKelamin}) - ${warga.statusPernikahan}\n")
                    sb.append("NIK: ${warga.nik}\n")
                    sb.append("Alamat: RT ${warga.rt}/RW ${warga.rw}, ${warga.desa}, ${warga.kecamatan}, ${warga.kabupaten}\n\n")
                }
                sb.toString()
            }
            appExecutor.mainThread.execute {
                binding.tvDaftar.text = text
            }
        }
    }
}