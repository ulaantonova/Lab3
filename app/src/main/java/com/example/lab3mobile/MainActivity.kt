package com.example.lab3mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Використовуємо стандартну тему MaterialTheme замість відсутньої Lab3mobileTheme
            MaterialTheme {
                val navController = rememberNavController()
                val contactsViewModel: ContactsViewModel = viewModel()

                NavHost(
                    navController = navController,
                    startDestination = ContactsListRoute
                ) {
                    // Маршрут 1: Список контактів
                    composable<ContactsListRoute> {
                        ContactsListScreen(
                            viewModel = contactsViewModel,
                            onContactClick = { id -> navController.navigate(DetailsContactRoute(id)) },
                            onAddContactClick = { navController.navigate(AddEditContactRoute(null)) }
                        )
                    }

                    // Маршрут 2: Додавання / Редагування
                    composable<AddEditContactRoute> { backStackEntry ->
                        val route: AddEditContactRoute = backStackEntry.toRoute()
                        AddEditContactScreen(
                            viewModel = contactsViewModel,
                            contactId = route.contactId,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    // Маршрут 3: Деталі контакту
                    composable<DetailsContactRoute> { backStackEntry ->
                        val route: DetailsContactRoute = backStackEntry.toRoute()
                        DetailsContactScreen(
                            viewModel = contactsViewModel,
                            contactId = route.contactId,
                            onEditClick = { id -> navController.navigate(AddEditContactRoute(id)) },
                            onDeleteClick = { navController.popBackStack(ContactsListRoute, false) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}