package com.example.lab3mobile

import kotlinx.serialization.Serializable


data class Contact(
    val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val status: String = "Доступна"
)


@Serializable
object ContactsListRoute

@Serializable
data class AddEditContactRoute(val contactId: String? = null)

@Serializable
data class DetailsContactRoute(val contactId: String)