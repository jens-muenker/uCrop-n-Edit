package com.yalantis.ucrop.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText

/** Sets content in a Material theme as the screen does. */
internal fun ComposeContentTestRule.setThemedContent(content: @Composable () -> Unit) {
    setContent { MaterialTheme { content() } }
}

/** Invokes the custom accessibility action with the label [label]. */
internal fun SemanticsNodeInteraction.invokeCustomAction(label: String): Boolean {
    val actions = fetchSemanticsNode().config[SemanticsActions.CustomActions]
    return actions.first { it.label == label }.action()
}

/** Shorthand for nodes with a text. */
internal fun ComposeContentTestRule.text(value: String) = onNodeWithText(value)

/** Shorthand for nodes with a description. */
internal fun ComposeContentTestRule.description(value: String) = onNodeWithContentDescription(value)

internal val anyText = hasText("")
internal val anyDescription = hasContentDescription("")

/** Returns all nodes with the description [value], in tree order. */
internal fun ComposeContentTestRule.allWithDescription(value: String) = onAllNodes(hasContentDescription(value))

/** The confirm button of the toolbar (not the tab with the same name). */
internal fun ComposeContentTestRule.cropButton() = onNode(hasContentDescription("Crop") and androidx.compose.ui.test.hasClickAction() and androidx.compose.ui.test.SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.Role, androidx.compose.ui.semantics.Role.Button))
