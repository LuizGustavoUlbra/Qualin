package com.example.quali

import android.content.pm.ActivityInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun useAppContext() {
        assertEquals("com.example.quali", composeRule.activity.applicationContext.packageName)
    }

    @Test
    fun formularioVazioMostraErroDeValidacao() {
        composeRule.onNodeWithText("Registrar reposição").performClick()

        composeRule.onNodeWithText("Confira os dados informados").assertIsDisplayed()
        composeRule.onAllNodesWithText("Informe o código da peça.").assertCountEquals(2)
    }

    @Test
    fun codigoDigitadoPermaneceAposRotacao() {
        composeRule.onNodeWithText("Código da peça").performTextInput("ROTACAO123")

        composeRule.activityRule.scenario.onActivity { activity ->
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("ROTACAO123").assertCountEquals(1)

        composeRule.activityRule.scenario.onActivity { activity ->
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("ROTACAO123").assertCountEquals(1)
    }
}