package com.example.roombooking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class BookingItem(
    val room: String,
    val slot: String,
    val bookedBy: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                RoomBookingScreen()
            }
        }
    }
}

@Composable
fun RoomBookingScreen() {
    val rooms = listOf("ห้องคอม 1", "ห้องคอม 2", "ห้องคอม 3")
    val slots = listOf("09:00-10:00", "10:00-11:00", "13:00-14:00", "14:00-15:00")

    var selectedRoom by remember { mutableStateOf(rooms.first()) }
    var selectedSlot by remember { mutableStateOf(slots.first()) }
    var userName by remember { mutableStateOf("") }
    var bookings by remember { mutableStateOf(listOf<BookingItem>()) }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("ระบบจองห้องคอมพิวเตอร์", style = MaterialTheme.typography.headlineSmall)

        Text("เลือกห้อง")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            rooms.forEach { room ->
                FilterChip(
                    selected = selectedRoom == room,
                    onClick = { selectedRoom = room },
                    label = { Text(room) }
                )
            }
        }

        Text("เลือกช่วงเวลา")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            slots.take(2).forEach { slot ->
                FilterChip(
                    selected = selectedSlot == slot,
                    onClick = { selectedSlot = slot },
                    label = { Text(slot) }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            slots.drop(2).forEach { slot ->
                FilterChip(
                    selected = selectedSlot == slot,
                    onClick = { selectedSlot = slot },
                    label = { Text(slot) }
                )
            }
        }

        OutlinedTextField(
            value = userName,
            onValueChange = { userName = it },
            label = { Text("ชื่อผู้จอง / ชั้นเรียน") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val conflict = bookings.any { it.room == selectedRoom && it.slot == selectedSlot }
                if (userName.isBlank()) {
                    message = "กรุณากรอกชื่อผู้จองก่อน"
                } else if (conflict) {
                    message = "ช่วงเวลานี้ของ $selectedRoom ถูกจองแล้ว"
                } else {
                    bookings = bookings + BookingItem(selectedRoom, selectedSlot, userName.trim())
                    message = "จอง $selectedRoom ($selectedSlot) สำเร็จ"
                    userName = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("ยืนยันการจอง")
        }

        if (message.isNotEmpty()) {
            Text(message, color = MaterialTheme.colorScheme.primary)
        }

        HorizontalDivider()
        Text("รายการที่จองแล้ว", style = MaterialTheme.typography.titleMedium)

        bookings.forEach { item ->
            Text("• ${item.room} | ${item.slot} | ${item.bookedBy}")
        }
    }
}
