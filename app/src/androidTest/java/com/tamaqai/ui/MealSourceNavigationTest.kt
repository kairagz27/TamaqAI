package com.tamaqai.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tamaqai.domain.model.MealType
import com.tamaqai.openMealSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class MealSourceNavigationTest {
    @get:Rule val compose = createComposeRule()

    @Test fun acceptingBarcodeReplacesOriginalCatalogWhileCancellingKeepsIt() {
        lateinit var nav: NavHostController
        compose.setContent {
            nav = rememberNavController()
            NavHost(nav, startDestination = "home") {
                composable("home") {}
                composable("catalog/{kind}") {}
                composable("barcode") {}
            }
        }
        compose.runOnIdle {
            val day = LocalDate.of(2026, 9, 16)
            nav.openMealSource("catalog/product", day, MealType.Lunch)
            nav.openMealSource("barcode", day, MealType.Lunch)
            assertTrue(nav.popBackStack())
            assertEquals("catalog/{kind}", nav.currentDestination?.route)

            nav.openMealSource("barcode", day, MealType.Lunch)
            nav.openMealSource("catalog/product", day, MealType.Lunch, barcode = "synthetic", replaceScanner = true)
            val result = requireNotNull(nav.currentBackStackEntry).savedStateHandle
            assertEquals(day.toString(), result.get<String>("addMealDay"))
            assertEquals(MealType.Lunch.name, result.get<String>("addMealType"))
            assertEquals("synthetic", result.get<String>("catalogBarcode"))
            assertTrue(nav.popBackStack())
            assertEquals("home", nav.currentDestination?.route)

            nav.openMealSource("barcode", day, null)
            nav.openMealSource("catalog/product", day, null, replaceScanner = true)
            val fallback = requireNotNull(nav.currentBackStackEntry).savedStateHandle
            assertNull(fallback.get<String>("addMealType"))
            assertNull(fallback.get<String>("catalogBarcode"))
            assertTrue(nav.popBackStack())
            assertEquals("home", nav.currentDestination?.route)
        }
    }
}
