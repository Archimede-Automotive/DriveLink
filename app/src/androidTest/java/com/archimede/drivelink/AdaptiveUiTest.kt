package com.archimede.drivelink

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AdaptiveUiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun tab(label:String) = rule.onNode(hasText(label) and hasClickAction())

    @Test fun tabsAndRestoredPhoneSection() {
        tab("Musica").performClick()
        rule.onNodeWithText("Nessun brano disponibile").assertIsDisplayed()
        tab("Telefono").performClick()
        tab("Preferiti").performClick()
        rule.onNodeWithText("Contatti preferiti").assertIsDisplayed()
        rule.activityRule.scenario.recreate()
        rule.onNodeWithText("Contatti preferiti").assertIsDisplayed()
        tab("Impostazioni").performClick()
        rule.onNodeWithText("Tema").performScrollTo().performClick()
        rule.onNodeWithText("Chiudi").assertIsDisplayed().performClick()
        tab("Telefono").performClick()
        rule.onNodeWithText("Contatti preferiti").assertIsDisplayed()
        tab("Bluetooth").performClick()
        rule.onNodeWithText("Gestione dispositivi").assertIsDisplayed()
    }
}
