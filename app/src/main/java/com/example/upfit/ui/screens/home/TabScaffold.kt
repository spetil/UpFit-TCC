package com.example.upfit.ui.screens.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun TabScaffold(
    selectedTab: HomeTab,
    onTabSelected: (HomeTab) -> Unit,
    onSearchClick: () -> Unit = {},
    horizontalPadding: androidx.compose.ui.unit.Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                // espaço reservado no fim pra nada ficar escondido atrás da barra flutuante
                .padding(bottom = 180.dp)
                .padding(horizontal = horizontalPadding),
            content = content
        )
        // seletor de sessão.
        HomeBottomBar(
            selectedTab = selectedTab,
            onTabSelected = onTabSelected,
            onSearchClick = onSearchClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}