# Specyfikacja wymagan oprogramowania SRS

## 1. Wprowadzenie

### 1.1 Cel dokumentu

Celem dokumentu jest opisanie wymagan funkcjonalnych i niefunkcjonalnych aplikacji mobilnej Tamagotchi. Dokument powstal na podstawie analizy plikow projektu Android znajdujacych sie w katalogu `tamagotchi_app`.

### 1.2 Zakres systemu

System jest aplikacja mobilna na Androida, w ktorej uzytkownik opiekuje sie wirtualnym zwierzakiem Tibimo. Aplikacja pozwala karmic postac, dawac jej pic, bawic sie z nia, usypiac ja, dbac o czystosc, sledzic dzienny cel krokow oraz otrzymywac powiadomienia, gdy statystyki postaci spadna ponizej ustalonych progow.

### 1.3 Definicje i skroty

- SRS - Software Requirements Specification, specyfikacja wymagan oprogramowania.
- UI - interfejs uzytkownika.
- ViewModel - klasa przechowujaca stan aplikacji i logike gry.
- Tibimo - wirtualna postac w aplikacji.
- SharedPreferences - mechanizm Androida do lokalnego zapisu prostych danych.
- AlarmManager - mechanizm Androida do planowania alarmow i powiadomien.

### 1.4 Odbiorcy dokumentu

Dokument jest przeznaczony dla autorow projektu, prowadzacego, testerow oraz osob rozwijajacych aplikacje.

## 2. Ogolny opis systemu

### 2.1 Perspektywa produktu

Aplikacja jest samodzielna aplikacja Android napisana w Kotlinie z wykorzystaniem Jetpack Compose. Nie korzysta z serwera ani z zewnetrznej bazy danych. Dane gry zapisywane sa lokalnie na urzadzeniu.

### 2.2 Glowne funkcje produktu

System umozliwia:

- wyswietlanie wirtualnej postaci Tamagotchi,
- animowanie jajka i postaci Tibimo,
- wyklucie jajka przy pierwszym uruchomieniu gry,
- sledzenie statystyk postaci,
- wykonywanie akcji opieki: karmienie, picie, zabawa, sen i czyszczenie,
- automatyczne pogarszanie statystyk w czasie,
- naliczanie postepu offline po zamknieciu aplikacji,
- zliczanie krokow z czujnika Androida,
- ustawianie dziennego celu krokow,
- nagradzanie osiagniecia celu krokow poprawa szczescia postaci,
- zapisywanie stanu gry,
- wysylanie powiadomien przypominajacych o potrzebach postaci.

### 2.3 Klasy uzytkownikow

Glownym uzytkownikiem jest osoba korzystajaca z telefonu z Androidem, ktora chce prowadzic prosta gre opiekuncza polaczona z aktywnoscia fizyczna.

### 2.4 Srodowisko pracy

Aplikacja dziala na systemie Android. Konfiguracja projektu okresla:

- `minSdk = 34`,
- `targetSdk = 36`,
- `compileSdk = 36`,
- jezyk Kotlin,
- Java 11,
- Jetpack Compose,
- Material 3.

### 2.5 Ograniczenia

- Aplikacja wymaga uprawnienia do rozpoznawania aktywnosci, aby korzystac z licznika krokow.
- Aplikacja wymaga uprawnienia do powiadomien, aby wysylac przypomnienia.
- Aplikacja korzysta z czujnika `TYPE_STEP_COUNTER`, wiec funkcja krokow zalezy od dostepnosci czujnika na urzadzeniu.
- Dane zapisywane sa lokalnie w `SharedPreferences`.
- Projekt nie zawiera obecnie rozbudowanych testow jednostkowych logiki gry.

## 3. Architektura systemu

### 3.1 Glowne komponenty

System sklada sie z nastepujacych komponentow:

- `MainActivity` - glowny punkt startowy aplikacji.
- `TamagotchiViewModel` - centralna logika gry i zarzadzanie stanem.
- `TamagotchiScreen` - glowny ekran UI.
- `TamagotchiDevice`, `AnimatedEgg`, `AnimatedTibimo` - komponenty Compose odpowiadajace za wyglad urzadzenia, jajka i postaci.
- `Character` - model statystyk postaci.
- `CharacterTibimo` - logika wyboru nastroju, etapu zycia i dymkow potrzeb.
- `CharacterPreferences` - zapis i odczyt stanu gry.
- `StepsManager` - obsluga czujnika krokow.
- `DailyStepGoalManager` - logika dziennego celu krokow.
- `OfflineProgressCalculator` - obliczanie zmian statystyk po czasie offline.
- `ReminderManager`, `AlarmScheduler`, `ReminderReceiver`, `Notifications` - system przypomnien i powiadomien.

### 3.2 Diagram klas

```mermaid
classDiagram
    class MainActivity
    class TamagotchiViewModel
    class TamagotchiScreen
    class TamagotchiDevice
    class Character
    class CharacterStats
    class CharacterTibimo
    class CharacterPreferences
    class CharacterSaveState
    class StepsManager
    class DailyStepGoalManager
    class OfflineProgressCalculator
    class ReminderManager
    class AlarmScheduler
    class ReminderReceiver
    class Notifications

    MainActivity --> TamagotchiViewModel
    MainActivity --> StepsManager
    MainActivity --> ReminderManager
    MainActivity --> TamagotchiScreen

    TamagotchiViewModel --> Character
    TamagotchiViewModel --> CharacterTibimo
    TamagotchiViewModel --> CharacterPreferences
    TamagotchiViewModel --> DailyStepGoalManager
    TamagotchiViewModel --> OfflineProgressCalculator

    TamagotchiScreen --> TamagotchiDevice
    TamagotchiScreen --> CharacterStats
    TamagotchiScreen --> CharacterTibimo

    Character --> CharacterStats
    CharacterPreferences --> Character
    CharacterPreferences --> CharacterSaveState
    DailyStepGoalManager --> DailyStepGoalState
    OfflineProgressCalculator --> Character
    ReminderManager --> AlarmScheduler
    ReminderManager --> Notifications
    ReminderManager --> CharacterStats
    AlarmScheduler --> ReminderReceiver
    ReminderReceiver --> Notifications
```

## 4. Wymagania funkcjonalne

### WF-01 Uruchomienie aplikacji

Po uruchomieniu aplikacji system powinien zaladowac zapisany stan gry z lokalnych preferencji.

### WF-02 Inicjalizacja gry

System powinien utworzyc obiekt preferencji, menedzer krokow, menedzer przypomnien oraz uruchomic petle gry.

### WF-03 Wyswietlanie postaci

System powinien wyswietlac postac Tibimo lub animowane jajko, jezeli postac nie zostala jeszcze wykluta.

### WF-04 Wyklucie jajka

System powinien odtworzyc animacje jajka, a po jej zakonczeniu oznaczyc postac jako wykluta i zapisac ten stan.

### WF-05 Wyswietlanie statystyk

System powinien wyswietlac statystyki postaci:

- glod,
- nawodnienie,
- szczescie,
- zmeczenie,
- wiek,
- waga,
- czystosc.

### WF-06 Karmienie postaci

Po wybraniu akcji karmienia system powinien zwiekszyc glod o 10, szczescie o 5 oraz wage o 1, z zachowaniem zakresu statystyk od 0 do 100 tam, gdzie dotyczy.

### WF-07 Podawanie picia

Po wybraniu akcji picia system powinien zwiekszyc nawodnienie o 10 oraz szczescie o 2.

### WF-08 Zabawa

Po wybraniu akcji zabawy system powinien zwiekszyc szczescie o 10 oraz zmeczenie o 15.

### WF-09 Sen

Po wybraniu akcji snu system powinien zmniejszyc zmeczenie o 40.

### WF-10 Czyszczenie

Po wybraniu akcji czyszczenia system powinien zwiekszyc czystosc o 10 oraz szczescie o 2.

### WF-11 Automatyczna degradacja statystyk

System powinien w petli gry co sekunde aktualizowac liczniki czasu i zmieniac statystyki:

- szczescie spada co 3 sekundy,
- glod spada co 5 sekund,
- czystosc spada co 5 sekund,
- nawodnienie spada co 5 sekund,
- zmeczenie rosnie co 60 sekund.

### WF-12 Zapis automatyczny

System powinien automatycznie zapisywac stan gry co 45 sekund.

### WF-13 Zapis przy zatrzymaniu aplikacji

Po zatrzymaniu aktywnosci system powinien zapisac dane gry i czas zamkniecia.

### WF-14 Postep offline

Po ponownym uruchomieniu aplikacji system powinien obliczyc czas od ostatniego zamkniecia i zastosowac zmiany statystyk tak, jakby czas gry uplywal poza aplikacja.

### WF-15 Liczenie krokow

System powinien korzystac z czujnika krokow Androida i aktualizowac liczbe krokow, gdy liczenie jest wlaczone.

### WF-16 Start i stop liczenia krokow

System powinien pozwalac uzytkownikowi wlaczyc i wylaczyc liczenie krokow przyciskami Start i Stop.

### WF-17 Dzienny cel krokow

System powinien pozwalac uzytkownikowi ustawic dzienny cel krokow jako dodatnia liczbe calkowita.

### WF-18 Reset dziennego celu

System powinien resetowac dzienny postep krokow po zmianie daty.

### WF-19 Nagroda za cel krokow

Po osiagnieciu dziennego celu krokow system powinien oznaczyc cel jako osiagniety i ustawic szczescie postaci na 100 do konca dnia.

### WF-20 Nastroj postaci

System powinien okreslac nastroj Tibimo na podstawie statystyk:

- `HAPPY`, gdy postac jest chwilowo uszczesliwiona akcja uzytkownika,
- `SLEEP`, gdy zmeczenie przekroczy prog snu,
- `SAD`, gdy glod, nawodnienie lub szczescie spadna ponizej progu smutku,
- `IDLE` w pozostalych przypadkach.

### WF-21 Etap zycia postaci

System powinien okreslac etap zycia Tibimo na podstawie wieku:

- `BABY`,
- `TODDLER`,
- `ADULT`.

### WF-22 Dymki potrzeb

System powinien wyswietlac dymek potrzeby, gdy postac potrzebuje jedzenia, wody lub zabawy.

### WF-23 Powiadomienia offline

Po przejsciu aplikacji w stan zatrzymania system powinien zaplanowac alarmy przypominajace o potrzebach postaci.

### WF-24 Odbior powiadomienia

Po wywolaniu alarmu system powinien wyswietlic powiadomienie z odpowiednim komunikatem.

### WF-25 Usuwanie starych przypomnien

Po uruchomieniu aplikacji system powinien anulowac poprzednie przypomnienia i powiadomienia.

## 5. Wymagania niefunkcjonalne

### WNF-01 Platforma

Aplikacja powinna dzialac na urzadzeniach Android zgodnych z minimalnym SDK projektu.

### WNF-02 Interfejs

Interfejs powinien byc zbudowany w Jetpack Compose i reagowac na zmiany stanu z ViewModelu.

### WNF-03 Trwalosc danych

System powinien przechowywac stan gry lokalnie, tak aby dane byly dostepne po ponownym uruchomieniu aplikacji.

### WNF-04 Wydajnosc

Petla gry powinna wykonywac lekkie operacje raz na sekunde, bez blokowania glownego watku UI.

### WNF-05 Bezpieczenstwo uprawnien

System powinien prosic o wymagane uprawnienia Androida przed korzystaniem z funkcji wymagajacych dostepu do aktywnosci i powiadomien.

### WNF-06 Niezawodnosc

System powinien ograniczac wartosci statystyk do zakresu 0-100, aby uniknac niepoprawnych wartosci.

### WNF-07 Brak zaleznosci sieciowych

Aplikacja nie powinna wymagac polaczenia z internetem do dzialania podstawowych funkcji.

## 6. Model danych

### 6.1 Character

Klasa `Character` przechowuje aktualne statystyki postaci:

- `hunger`,
- `thirst`,
- `happiness`,
- `fatigue`,
- `cleanliness`,
- `age`,
- `weight`.

### 6.2 CharacterStats

`CharacterStats` jest niemutowalna struktura danych przekazywana do UI.

### 6.3 CharacterSaveState

`CharacterSaveState` reprezentuje zapisany stan gry, w tym statystyki, kroki, cel dzienny, date celu, czas zamkniecia aplikacji i informacje o wykluciu jajka.

### 6.4 DailyStepGoalState

`DailyStepGoalState` przechowuje aktualny stan celu krokow:

- liczbe krokow,
- poczatkowa wartosc licznika krokow,
- dzienny cel,
- informacje, czy cel zostal osiagniety,
- date celu.

## 7. Uprawnienia Android

Aplikacja deklaruje w `AndroidManifest.xml`:

- `ACTIVITY_RECOGNITION` - potrzebne do liczenia krokow,
- `POST_NOTIFICATIONS` - potrzebne do wysylania powiadomien,
- `SCHEDULE_EXACT_ALARM` - potrzebne do planowania dokladnych alarmow.

## 8. Scenariusze uzycia

### SU-01 Opieka nad postacia

1. Uzytkownik uruchamia aplikacje.
2. System wyswietla postac i jej statystyki.
3. Uzytkownik wybiera akcje, np. karmienie.
4. System aktualizuje statystyki.
5. UI pokazuje nowy stan postaci.

### SU-02 Osiagniecie celu krokow

1. Uzytkownik wlacza liczenie krokow.
2. System pobiera kroki z czujnika.
3. Uzytkownik osiaga dzienny cel.
4. System oznacza cel jako osiagniety.
5. Szczescie postaci zostaje ustawione na 100.

### SU-03 Powrot do aplikacji po przerwie

1. Uzytkownik zamyka lub minimalizuje aplikacje.
2. System zapisuje czas zamkniecia i planuje przypomnienia.
3. Uzytkownik wraca do aplikacji.
4. System oblicza postep offline.
5. Statystyki postaci zostaja zaktualizowane.

### SU-04 Powiadomienie o potrzebie

1. Aplikacja zostaje zatrzymana.
2. System planuje alarm dla statystyki, ktora moze osiagnac prog.
3. Alarm zostaje uruchomiony.
4. `ReminderReceiver` odbiera zdarzenie.
5. System pokazuje powiadomienie.

## 9. Kryteria akceptacji

- Aplikacja uruchamia sie i pokazuje glowny ekran Tamagotchi.
- Jajko po animacji zmienia sie w postac.
- Akcje karmienia, picia, zabawy, snu i czyszczenia zmieniaja statystyki.
- Statystyki zmieniaja sie automatycznie w czasie.
- Stan gry zostaje zapisany i odtworzony po ponownym uruchomieniu.
- Kroki sa naliczane po wlaczeniu liczenia.
- Cel dzienny krokow mozna ustawic z poziomu UI.
- Po osiagnieciu celu krokow szczescie postaci wynosi 100.
- Po zatrzymaniu aplikacji system planuje przypomnienia.
- Powiadomienia otwieraja aplikacje po kliknieciu.

## 10. Obecny stan testow

Projekt zawiera przykladowy test jednostkowy sprawdzajacy dodawanie oraz przykladowy test instrumentalny sprawdzajacy nazwe pakietu aplikacji. Nie ma jeszcze testow jednostkowych dla logiki:

- `Character`,
- `DailyStepGoalManager`,
- `OfflineProgressCalculator`,
- `CharacterPreferences`,
- `ReminderManager`.

## 11. Propozycje dalszego rozwoju

- Dodanie testow jednostkowych dla logiki statystyk i celu krokow.
- Dodanie mechanizmu starzenia postaci na podstawie realnego czasu.
- Rozbudowanie UI o lepsza prezentacje statystyk.
- Obsluga sytuacji, gdy czujnik krokow nie jest dostepny.
- Poprawa kodowania polskich znakow w tekstach wyswietlanych w UI.
- Dodanie mozliwosci recznego resetu gry.
- Dodanie ustawien powiadomien.

