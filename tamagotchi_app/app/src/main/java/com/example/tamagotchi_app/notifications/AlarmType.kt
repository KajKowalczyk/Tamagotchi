package com.example.tamagotchi_app.notifications

enum class AlarmType(
    val requestCode: Int,
    val notificationId: Int,
    val title: String,
    val message: String,
    val threshold: Int,
    val tickSeconds: Long,
    val direction: AlarmDirection
) {
    HUNGER(
        requestCode = 1,
        notificationId = 1,
        title = "Tamagotchi",
        message = "Jestem głodny",
        threshold = 10,
        tickSeconds = 5,
        direction = AlarmDirection.DECREASES
    ),
    THIRST(
        requestCode = 2,
        notificationId = 2,
        title = "Tamagotchi",
        message = "Chce mi się pić",
        threshold = 10,
        tickSeconds = 5,
        direction = AlarmDirection.DECREASES
    ),
    CLEANLINESS(
        requestCode = 3,
        notificationId = 3,
        title = "Tamagotchi",
        message = "Trzeba mnie umyć",
        threshold = 10,
        tickSeconds = 5,
        direction = AlarmDirection.DECREASES
    ),
    HAPPINESS(
        requestCode = 4,
        notificationId = 4,
        title = "Tamagotchi",
        message = "Pobaw się ze mną",
        threshold = 10,
        tickSeconds = 3,
        direction = AlarmDirection.DECREASES
    ),
    FATIGUE(
        requestCode = 5,
        notificationId = 5,
        title = "Tamagotchi",
        message = "Jestem zmęczony",
        threshold = 20,
        tickSeconds = 15,
        direction = AlarmDirection.DECREASES
    )
}
enum class AlarmDirection {
    DECREASES,
    INCREASES
}