package com.example.lab3mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


val AppOrange = Color(0xFF607D8B)
val AppBackground = Color(0xFF9E9E9E)


@Composable
fun ContactScreenContainer(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppOrange, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFF5F5F5), RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))
                .padding(16.dp),
            content = content
        )
    }
}


@Composable
fun ContactsListScreen(viewModel: ContactsViewModel, onContactClick: (String) -> Unit, onAddContactClick: () -> Unit) {
    val contacts by viewModel.contacts.collectAsState()
    ContactScreenContainer(title = "Мої контакти") {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(contacts) { contact ->
                    val initials = contact.name.split(" ").map { it.take(1) }.joinToString("").uppercase()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                            .clickable { onContactClick(contact.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(40.dp).background(AppOrange, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                            Text(initials, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(contact.name, fontWeight = FontWeight.Bold, color = Color.Black)
                            // Ось тут тепер точно стоїть .sp замість .dp!
                            Text(contact.phone, color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = onAddContactClick,
                containerColor = Color(0xFFE0E0E0),
                modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp).size(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black) }
        }
    }
}

// ЕКРАН 2: Додавання / Редагування контакту
@Composable
fun AddEditContactScreen(viewModel: ContactsViewModel, contactId: String?, onNavigateBack: () -> Unit) {
    val isEditMode = contactId != null
    val existingContact = contactId?.let { viewModel.getContactById(it) }

    var name by remember { mutableStateOf(existingContact?.name ?: "") }
    var phone by remember { mutableStateOf(existingContact?.phone ?: "") }
    var email by remember { mutableStateOf(existingContact?.email ?: "") }

    ContactScreenContainer(title = if (isEditMode) "Редагувати контакт" else "Новий контакт") {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Ім'я") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Телефон") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        if (isEditMode && contactId != null) viewModel.updateContact(contactId, name, phone, email)
                        else viewModel.addContact(name, phone, email)
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)), shape = RoundedCornerShape(8.dp)
            ) { Text("Зберегти", color = Color.Black) }
            Button(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)), shape = RoundedCornerShape(8.dp)) {
                Text("Скасувати", color = Color.Black)
            }
        }
    }
}

// ЕКРАН 3: Деталі контакту
@Composable
fun DetailsContactScreen(viewModel: ContactsViewModel, contactId: String, onEditClick: (String) -> Unit, onDeleteClick: () -> Unit, onBackClick: () -> Unit) {
    val contact = viewModel.getContactById(contactId)
    ContactScreenContainer(title = "Деталі контакту") {
        if (contact == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Не знайдено") }
        } else {
            val initials = contact.name.split(" ").map { it.take(1) }.joinToString("").uppercase()
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(initials, fontSize = 48.sp, fontWeight = FontWeight.Normal, color = Color.Black)
                Text(contact.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).background(Color(0xFF4CAF50), RoundedCornerShape(3.dp)))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(contact.status, color = Color(0xFF4CAF50), fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(24.dp))
                InfoBox(label = "Телефон", value = contact.phone)
                Spacer(modifier = Modifier.height(12.dp))
                InfoBox(label = "Email", value = contact.email.ifBlank { "—" })
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = { onEditClick(contact.id) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)), shape = RoundedCornerShape(8.dp)) {
                    Text("Редагувати", color = Color.Black)
                }
                Button(onClick = { viewModel.deleteContact(contact.id); onDeleteClick() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)), shape = RoundedCornerShape(8.dp)) {
                    Text("Видалити", color = Color.Red)
                }
                Button(onClick = onBackClick, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE0E0E0)), shape = RoundedCornerShape(8.dp)) {
                    Text("Назад", color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun InfoBox(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().border(1.dp, AppOrange, RoundedCornerShape(8.dp)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
    }
}