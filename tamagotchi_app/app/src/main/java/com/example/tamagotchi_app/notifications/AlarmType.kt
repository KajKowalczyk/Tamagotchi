package com.example.tamagotchi_app.notifications

enum class AlarmType(
    val requestCode: Int,
    val notificationId: Int,
    val title: String,
    val message: String
) {
    HUNGER(
        requestCode = 1,
        notificationId = 1,
        title = "Tamagotchi",
        message = "Jestem głodny"
    ),
    THIRST(
        requestCode = 2,
        notificationId = 2,
        title = "Tamagotchi",
        message = "Chce mi się pić"
    ),
    CLEANLINESS(
        requestCode = 3,
        notificationId = 3,
        title = "Tamagotchi",
        message = "Trzeba mnie umyć"
    ),
    HAPPINESS(
        requestCode = 4,
        notificationId = 4,
        title = "Tamagotchi",
        message = "Pobaw się ze mną"
    ),
    FATIGUE(
        requestCode = 5,
        notificationId = 5,
        title = "Tamagotchi",
        message = "Jestem zmęczony"
    )
}
