package com.unam.hyrulecompendium.ui.navigation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.unam.hyrulecompendium.data.model.CompendiumCategory
import com.unam.hyrulecompendium.ui.screens.CategoriesScreen
import com.unam.hyrulecompendium.ui.screens.CategoryListScreen
import com.unam.hyrulecompendium.ui.screens.DetailScreen
import com.unam.hyrulecompendium.ui.screens.HyruleMapScreen
import com.unam.hyrulecompendium.ui.screens.LocationElementsScreen
import com.unam.hyrulecompendium.ui.screens.LoginScreen
import com.unam.hyrulecompendium.viewmodel.CompendiumViewModel

object CompendiumRoutes {
    const val LOGIN = "login"
    const val CATEGORIES = "categories"
    const val CATEGORY_LIST = "category_list/{category}"
    const val DETAIL = "detail/{entryId}/{category}"
    const val LOCATION_ELEMENTS = "location_elements/{location}"
    const val HYRULE_MAP = "hyrule_map"

    fun categoryList(category: CompendiumCategory): String =
        "category_list/${category.apiPath}"

    fun detail(entryId: Int, categoryApiName: String): String =
        "detail/$entryId/$categoryApiName"

    fun locationElements(locationName: String): String =
        "location_elements/${Uri.encode(locationName)}"
}

@Composable
fun CompendiumNavGraph(
    compendiumViewModel: CompendiumViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isInMainFlow = currentRoute != null && currentRoute != CompendiumRoutes.LOGIN
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current

    DisposableEffect(isInMainFlow, view) {
        if (!view.isInEditMode) {
            val window = view.context.findActivity()?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                    !isInMainFlow
            }
        }
        onDispose {}
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> compendiumViewModel.onAppBackgrounded()
                Lifecycle.Event.ON_RESUME -> compendiumViewModel.onAppForegrounded()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    DisposableEffect(isInMainFlow) {
        if (isInMainFlow) {
            compendiumViewModel.startMainMusic()
        }
        onDispose {
            if (!isInMainFlow) {
                compendiumViewModel.stopMainMusic()
            }
        }
    }

    val navigateToCategory: (CompendiumCategory) -> Unit = { category ->
        navController.navigate(CompendiumRoutes.categoryList(category)) {
            popUpTo(CompendiumRoutes.CATEGORIES) { inclusive = false }
            launchSingleTop = true
        }
    }

    val navigateToHyruleMap: () -> Unit = {
        navController.navigate(CompendiumRoutes.HYRULE_MAP) {
            popUpTo(CompendiumRoutes.CATEGORIES) { inclusive = false }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = CompendiumRoutes.LOGIN
    ) {
        composable(route = CompendiumRoutes.LOGIN) {
            LoginScreen(
                viewModel = compendiumViewModel,
                onLoginSuccess = {
                    navController.navigate(CompendiumRoutes.CATEGORIES) {
                        popUpTo(CompendiumRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(route = CompendiumRoutes.CATEGORIES) {
            CategoriesScreen(
                viewModel = compendiumViewModel,
                onCategorySelected = navigateToCategory,
                onLocationSelected = { locationName ->
                    navController.navigate(CompendiumRoutes.locationElements(locationName))
                },
                onOpenMap = navigateToHyruleMap,
                onRecommendedSelected = { entryId, categoryApiName ->
                    navController.navigate(CompendiumRoutes.detail(entryId, categoryApiName))
                }
            )
        }

        composable(
            route = CompendiumRoutes.CATEGORY_LIST,
            arguments = listOf(
                navArgument("category") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val categoryArg = backStackEntry.arguments?.getString("category")
                ?: CompendiumCategory.CREATURES.apiPath
            val category = CompendiumCategory.fromApiName(categoryArg)

            CategoryListScreen(
                category = category,
                viewModel = compendiumViewModel,
                onBackClick = { navController.popBackStack() },
                onCategorySelected = navigateToCategory,
                onOpenMap = navigateToHyruleMap,
                onEntrySelected = { entryId ->
                    navController.navigate(CompendiumRoutes.detail(entryId, category.apiPath))
                }
            )
        }

        composable(
            route = CompendiumRoutes.DETAIL,
            arguments = listOf(
                navArgument("entryId") { type = NavType.IntType },
                navArgument("category") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val entryId = backStackEntry.arguments?.getInt("entryId") ?: 1
            val categoryArg = backStackEntry.arguments?.getString("category")
                ?: CompendiumCategory.CREATURES.apiPath

            DetailScreen(
                entryId = entryId,
                categoryApiName = categoryArg,
                viewModel = compendiumViewModel,
                onBackClick = { navController.popBackStack() },
                onCategorySelected = navigateToCategory,
                onOpenMap = navigateToHyruleMap,
                onLocationClick = { locationName ->
                    navController.navigate(CompendiumRoutes.locationElements(locationName))
                }
            )
        }

        composable(
            route = CompendiumRoutes.LOCATION_ELEMENTS,
            arguments = listOf(
                navArgument("location") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val rawLocation = backStackEntry.arguments?.getString("location").orEmpty()
            val locationName = if (rawLocation.contains("%")) {
                Uri.decode(rawLocation)
            } else {
                rawLocation
            }

            LocationElementsScreen(
                locationName = locationName,
                viewModel = compendiumViewModel,
                onBackClick = { navController.popBackStack() },
                onCategorySelected = navigateToCategory,
                onOpenMap = navigateToHyruleMap,
                onEntrySelected = { entryId, categoryApiName ->
                    navController.navigate(CompendiumRoutes.detail(entryId, categoryApiName))
                }
            )
        }

        composable(route = CompendiumRoutes.HYRULE_MAP) {
            HyruleMapScreen(
                viewModel = compendiumViewModel,
                onBackClick = { navController.popBackStack() },
                onCategorySelected = navigateToCategory,
                onExploreZoneEntries = { zoneName ->
                    navController.navigate(CompendiumRoutes.locationElements(zoneName))
                }
            )
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}
