package com.example.mycontact2

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class ContactListAdapter : ListAdapter<Contact, ContactListAdapter.ContactViewHolder>(ContactsComparator()) {

    private var onEditClickCallback: ((Contact) -> Unit)? = null
    fun setOnEditClickCallback(callback: (Contact) -> Unit) {
        this.onEditClickCallback = callback
    }

    private var onDeleteClickCallback: ((Contact) -> Unit)? = null
    fun setOnDeleteClickCallback(callback: (Contact) -> Unit) {
        this.onDeleteClickCallback = callback
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val view: View = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_contact, parent, false)
        return ContactViewHolder(view)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        val current = getItem(position)
        holder.bind(current)

        holder.editButton.setOnClickListener {
            onEditClickCallback?.invoke(current)
        }

        holder.deleteButton.setOnClickListener {
            onDeleteClickCallback?.invoke(current)
        }
    }

    class ContactViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameItemView: TextView = itemView.findViewById(R.id.tv_name)
        private val phoneItemView: TextView = itemView.findViewById(R.id.tv_phone)

        val editButton: ImageButton = itemView.findViewById(R.id.btn_edit)
        val deleteButton: ImageButton = itemView.findViewById(R.id.btn_delete)

        fun bind(contact: Contact) {
            nameItemView.text = contact.name
            phoneItemView.text = contact.phoneNumber
        }

    }

    class ContactsComparator : DiffUtil.ItemCallback<Contact>() {
        override fun areItemsTheSame(oldItem: Contact, newItem: Contact): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Contact, newItem: Contact): Boolean {
            return oldItem == newItem
        }
    }
}