package com.example.tamagotchi_app.notifications

// Definiuje wszystkie typy alarmów wraz z progami statystyk i częstotliwością ticków.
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
        message = "Nakarm mnie, jestem głodny!",
        threshold = 10,
        tickSeconds = 5,
        direction = AlarmDirection.DECREASES
    ),
    THIRST(
        requestCode = 2,
        notificationId = 2,
        title = "Tamagotchi",
        message = "Jestem odwodniony, daj mi pić!",
        threshold = 10,
        tickSeconds = 5,
        direction = AlarmDirection.DECREASES
    ),
    CLEANLINESS(
        requestCode = 3,
        notificationId = 3,
        title = "Tamagotchi",
        message = "Jestem brudny, umyj mnie proszę!",
        threshold = 10,
        tickSeconds = 5,
        direction = AlarmDirection.DECREASES
    ),
    HAPPINESS(
        requestCode = 4,
        notificationId = 4,
        title = "Tamagotchi",
        message = "Jest mi smutno, wyprowadź mnie!",
        threshold = 10,
        tickSeconds = 3,
        direction = AlarmDirection.DECREASES
    ),
    FATIGUE(
        requestCode = 5,
        notificationId = 5,
        title = "Tamagotchi",
        message = "Jestem zmęczony, połóż mnie do spania!",
        threshold = 20,
        tickSeconds = 15,
        direction = AlarmDirection.DECREASES
    )
}
// Określa kierunek zmiany statystyki obserwowanej przez alarm.
enum class AlarmDirection {
    DECREASES,
    INCREASES
}