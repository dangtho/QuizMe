package com.dangtho.quizeme.presentation.catalog.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun QuizSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    searchIcon: ImageVector,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(text = placeholder) },
        leadingIcon = { Icon(imageVector = searchIcon, contentDescription = null) },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
    )
}
