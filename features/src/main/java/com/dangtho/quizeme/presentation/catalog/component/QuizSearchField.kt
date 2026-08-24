package com.dangtho.quizeme.presentation.catalog.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions

@Composable
fun QuizSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    searchIcon: ImageVector,
    modifier: Modifier = Modifier,
    clearIcon: ImageVector? = null,
    clearDescription: String = "",
    onClear: () -> Unit = {},
    onSearch: () -> Unit = {},
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(text = placeholder) },
        leadingIcon = { Icon(imageVector = searchIcon, contentDescription = null) },
        trailingIcon = if (query.isNotEmpty() && clearIcon != null) {
            { IconButton(onClick = onClear) { Icon(clearIcon, clearDescription) } }
        } else null,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        singleLine = true,
        shape = MaterialTheme.shapes.large,
    )
}
