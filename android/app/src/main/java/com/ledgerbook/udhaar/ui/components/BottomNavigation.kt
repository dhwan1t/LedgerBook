package com.ledgerbook.udhaar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ledgerbook.udhaar.ui.theme.PrimaryBlue
import com.ledgerbook.udhaar.ui.theme.TextSecondary

@Composable
fun BottomNavigationBar(
    selectedIndex: Int,
    onHomeClick: () -> Unit,
    onPartiesClick: () -> Unit,
    onBillsClick: () -> Unit,
    onItemsClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        BottomNavItem(
            icon = Icons.Default.Home,
            label = "Home",
            isSelected = selectedIndex == 0,
            onClick = onHomeClick
        )
        BottomNavItem(
            icon = Icons.Default.People,
            label = "Parties",
            isSelected = selectedIndex == 1,
            onClick = onPartiesClick
        )
        BottomNavItem(
            icon = Icons.Default.Receipt,
            label = "Bills",
            isSelected = selectedIndex == 2,
            onClick = onBillsClick
        )
        BottomNavItem(
            icon = Icons.Default.Inventory,
            label = "Items",
            isSelected = selectedIndex == 3,
            onClick = onItemsClick
        )
        BottomNavItem(
            icon = Icons.Default.MoreHoriz,
            label = "More",
            isSelected = selectedIndex == 4,
            onClick = onMoreClick
        )
    }
}

@Composable
fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) PrimaryBlue else TextSecondary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
            color = if (isSelected) PrimaryBlue else TextSecondary
        )
    }
}
