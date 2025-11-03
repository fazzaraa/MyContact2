package com.example.mycontact2

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.mycontact2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefManager: PrefManager

    private val contactViewModel: ContactViewModel by viewModels()
    private lateinit var adapter: ContactListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefManager = PrefManager.getInstance(this)

        checkLoginStatus()

        adapter = ContactListAdapter()
        binding.rvContacts.adapter = adapter

        contactViewModel.allContacts.observe(this) { contacts ->
            contacts?.let { adapter.submitList(it) }
        }

        with(binding) {
            txtUsername.text = "Selamat datang, ${prefManager.getUsername()}"

            btnLogout.setOnClickListener {
                prefManager.setLoggedIn(false)
                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                finish()
            }

            fabAdd.setOnClickListener {
                showContactDialog(null)
            }

            adapter.setOnEditClickCallback { contact ->
                showContactDialog(contact)
            }

            adapter.setOnDeleteClickCallback { contact ->
                showDeleteConfirmationDialog(contact)
            }

        }
    }

    private fun checkLoginStatus() {
        val isLoggedIn = prefManager.isLoggedIn()
        if (!isLoggedIn) {
            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            finish()
        }
    }

    private fun showContactDialog(contact: Contact?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null)
        val edtName = dialogView.findViewById<EditText>(R.id.edt_contact_name)
        val edtPhone = dialogView.findViewById<EditText>(R.id.edt_contact_phone)

        val title: String
        val positiveButtonText: String

        if (contact == null) {
            title = "Tambah Kontak Baru"
            positiveButtonText = "Simpan"
        } else {
            title = "Edit Kontak"
            positiveButtonText = "Update"
            edtName.setText(contact.name)
            edtPhone.setText(contact.phoneNumber)
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(dialogView)
            .setPositiveButton(positiveButtonText) { dialog, _ ->
                val name = edtName.text.toString()
                val phone = edtPhone.text.toString()

                if (name.isEmpty() || phone.isEmpty()) {
                    Toast.makeText(this, "Nama dan Nomor tidak boleh kosong", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (contact == null) {
                    contactViewModel.insert(Contact(name = name, phoneNumber = phone))
                    Toast.makeText(this, "Kontak disimpan", Toast.LENGTH_SHORT).show()
                } else {
                    val updatedContact = contact.copy(name = name, phoneNumber = phone)
                    contactViewModel.update(updatedContact)
                    Toast.makeText(this, "Kontak diupdate", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.cancel()
            }
            .show()
    }

    private fun showDeleteConfirmationDialog(contact: Contact) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kontak")
            .setMessage("Apakah kamu yakin ingin menghapus ${contact.name}?")
            .setPositiveButton("Hapus") { _, _ ->
                contactViewModel.delete(contact)
                Toast.makeText(this, "Kontak dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}