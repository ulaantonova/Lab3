package com.example.lab3mobile

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class ContactsViewModel : ViewModel() {

    private val _contacts = MutableStateFlow<List<Contact>>(
        listOf(
            Contact(UUID.randomUUID().toString(), "Марія Сидоренко", "+380 50 123 45 67", "maria@example.com"),
            Contact(UUID.randomUUID().toString(), "Іван Петренко", "+380 66 987 65 43", "ivan@example.com"),
            Contact(UUID.randomUUID().toString(), "Олена Коваленко", "+380 95 555 11 22", "olena@example.com")
        )
    )
    val contacts: StateFlow<List<Contact>> = _contacts.asStateFlow()

    fun getContactById(id: String): Contact? {
        return _contacts.value.find { it.id == id }
    }

    fun addContact(name: String, phone: String, email: String) {
        val newContact = Contact(
            id = UUID.randomUUID().toString(),
            name = name,
            phone = phone,
            email = email
        )
        _contacts.value = _contacts.value + newContact
    }

    fun updateContact(id: String, name: String, phone: String, email: String) {
        _contacts.value = _contacts.value.map {
            if (it.id == id) it.copy(name = name, phone = phone, email = email) else it
        }
    }

    fun deleteContact(id: String) {
        _contacts.value = _contacts.value.filter { it.id != id }
    }
}