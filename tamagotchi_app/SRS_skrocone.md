# Specyfikacja wymagan oprogramowania

## Aplikacja Tamagotchi

**Wersja:** 1.0  
**Projekt:** Mobilna gra Tamagotchi  
**Platforma:** Android  
**Technologie:** Kotlin, Jetpack Compose  

---

## Spis tresci

1. Wprowadzenie  
   1.1 Cel dokumentu  
   1.2 Zakres projektu  
   1.3 Slownik pojec  
   1.4 Opis dokumentu  
2. Opis ogolny  
   2.1 Srodowisko systemu  
   2.2 Specyfikacja wymagan funkcjonalnych  
   2.3 Charakterystyka uzytkownika  
3. Specyfikacja wymagan  
   3.1 Wymagania dotyczace interfejsow zewnetrznych  
   3.2 Wymagania funkcjonalne  
   3.3 Wymagania niefunkcjonalne  
   3.4 Logiczna struktura danych  
   3.5 Bezpieczenstwo  

---

# 1. Wprowadzenie

## 1.1 Cel dokumentu

Celem tego dokumentu jest opisanie wymagan dla aplikacji Tamagotchi. Aplikacja jest mobilna gra na system Android, w ktorej uzytkownik opiekuje sie wirtualnym zwierzakiem o nazwie Tibimo. Dokument przedstawia glowne funkcje systemu, interakcje uzytkownika, dane wykorzystywane przez aplikacje, wymagania dotyczace interfejsu oraz wymagania niefunkcjonalne.

Dokument jest przeznaczony dla autorow projektu, prowadzacego, testerow oraz osob, ktore moga rozwijac aplikacje w przyszlosci.

## 1.2 Zakres projektu

Aplikacja Tamagotchi pozwala uzytkownikowi opiekowac sie wirtualna postacia poprzez karmienie, podawanie picia, zabawe, usypianie oraz czyszczenie. Postac posiada statystyki, takie jak glod, nawodnienie, szczescie, zmeczenie, wiek, waga oraz czystosc.

Aplikacja korzysta rowniez z licznika krokow w telefonie. Uzytkownik moze ustawic dzienny cel krokow, a po jego osiagnieciu postac staje sie szczesliwa. Program zapisuje dane lokalnie i wysyla przypomnienia, gdy postac potrzebuje uwagi.

System nie obejmuje kont uzytkownikow, synchronizacji online, trybu wieloosobowego ani zapisu danych w chmurze.

## 1.3 Slownik pojec

| Pojecie | Znaczenie |
|---|---|
| Tamagotchi | Gra z wirtualnym zwierzakiem, ktorym opiekuje sie uzytkownik. |
| Tibimo | Wirtualna postac uzywana w aplikacji. |
| ViewModel | Klasa odpowiedzialna za przechowywanie stanu interfejsu i logike gry. |
| SharedPreferences | Lokalny mechanizm Androida do zapisu prostych danych. |
| Licznik krokow | Czujnik Androida wykorzystywany do zliczania krokow uzytkownika. |
| Powiadomienie | Komunikat Androida przypominajacy uzytkownikowi o potrzebach postaci. |

## 1.4 Opis dokumentu

Dokument zawiera ogolny opis systemu, wymagania funkcjonalne, wymagania niefunkcjonalne, wymagania dotyczace interfejsow zewnetrznych, opis struktury danych oraz wymagania zwiazane z bezpieczenstwem.

# 2. Opis ogolny

## 2.1 Srodowisko systemu

Aplikacja dziala na urzadzeniach z systemem Android. Zostala napisana w jezyku Kotlin i wykorzystuje Jetpack Compose do budowy interfejsu uzytkownika. Aplikacja dziala lokalnie i nie wymaga polaczenia z internetem.

Glowne technologie:

- Kotlin,
- Android SDK,
- Jetpack Compose,
- Material 3,
- SharedPreferences,
- SensorManager,
- AlarmManager,
- NotificationManager.

Aplikacja wymaga uprawnien Androida do rozpoznawania aktywnosci, wysylania powiadomien oraz planowania dokladnych alarmow.

## 2.2 Specyfikacja wymagan funkcjonalnych

Glowne funkcje systemu to:

- wyswietlanie wirtualnej postaci Tamagotchi,
- animowanie jajka i postaci,
- prezentowanie statystyk postaci,
- wykonywanie akcji opieki nad postacia,
- zmiana statystyk w czasie,
- zapis i odczyt postepu gry,
- obliczanie postepu offline,
- liczenie krokow uzytkownika,
- obsluga dziennego celu krokow,
- wysylanie przypomnien w formie powiadomien.

Glowna klasa aplikacji to `MainActivity`. Odpowiada ona za uruchomienie aplikacji, inicjalizacje `TamagotchiViewModel`, start licznika krokow oraz polaczenie interfejsu uzytkownika z logika gry.

## 2.3 Charakterystyka uzytkownika

Glownym uzytkownikiem aplikacji jest osoba korzystajaca z telefonu z Androidem, ktora chce grac w prosta gre opiekuncza. Uzytkownik powinien umiec wykonywac podstawowe czynnosci na telefonie, takie jak naciskanie przyciskow, nadawanie uprawnien oraz odczytywanie powiadomien.

# 3. Specyfikacja wymagan

## 3.1 Wymagania dotyczace interfejsow zewnetrznych

### Interfejs uzytkownika

Aplikacja powinna wyswietlac jeden glowny ekran zawierajacy:

- grafike urzadzenia Tamagotchi,
- jajko lub postac Tibimo,
- przyciski akcji,
- aktualne statystyki postaci,
- informacje o liczbie krokow,
- pole do ustawienia dziennego celu krokow,
- przyciski Start i Stop do obslugi liczenia krokow.

### Interfejsy sprzetowe

Aplikacja korzysta z czujnika Android `TYPE_STEP_COUNTER`, aby odczytywac liczbe krokow uzytkownika.

### Interfejsy programowe

Aplikacja wykorzystuje:

- `SharedPreferences` do zapisu stanu gry,
- `SensorManager` do obslugi licznika krokow,
- `AlarmManager` do planowania przypomnien,
- `NotificationManager` do wyswietlania powiadomien,
- Jetpack Compose do budowy interfejsu.

## 3.2 Wymagania funkcjonalne

### WF-01 Wczytanie stanu gry

Po uruchomieniu aplikacja powinna wczytac zapisane dane postaci z lokalnej pamieci.

### WF-02 Wyswietlanie postaci

Aplikacja powinna wyswietlac jajko przed wykluciem oraz postac Tibimo po wykluciu.

### WF-03 Wyklucie jajka

Aplikacja powinna odtworzyc animacje jajka, a nastepnie oznaczyc postac jako wykluta.

### WF-04 Wyswietlanie statystyk

Aplikacja powinna wyswietlac glod, nawodnienie, szczescie, zmeczenie, wiek, wage oraz czystosc.

### WF-05 Karmienie postaci

Uzytkownik powinien miec mozliwosc nakarmienia postaci. Karmienie zwieksza glod, szczescie oraz wage.

### WF-06 Podanie picia

Uzytkownik powinien miec mozliwosc podania picia postaci. Picie zwieksza nawodnienie oraz szczescie.

### WF-07 Zabawa z postacia

Uzytkownik powinien miec mozliwosc zabawy z postacia. Zabawa zwieksza szczescie oraz zmeczenie.

### WF-08 Usypianie postaci

Uzytkownik powinien miec mozliwosc polozenia postaci spac. Sen zmniejsza zmeczenie.

### WF-09 Czyszczenie postaci

Uzytkownik powinien miec mozliwosc wyczyszczenia postaci. Czyszczenie zwieksza czystosc oraz szczescie.

### WF-10 Aktualizacja statystyk w czasie

Aplikacja powinna aktualizowac statystyki postaci podczas dzialania petli gry. Glod, nawodnienie, czystosc i szczescie spadaja w czasie, a zmeczenie rosnie.

### WF-11 Zapis stanu gry

Aplikacja powinna automatycznie zapisywac dane gry oraz zapisywac je przy zatrzymaniu aplikacji.

### WF-12 Postep offline

Po powrocie do aplikacji system powinien obliczyc, ile czasu minelo od ostatniego zamkniecia, i odpowiednio zmienic statystyki postaci.

### WF-13 Liczenie krokow

Aplikacja powinna liczyc kroki uzytkownika, gdy liczenie krokow jest wlaczone.

### WF-14 Dzienny cel krokow

Uzytkownik powinien miec mozliwosc ustawienia dziennego celu krokow.

### WF-15 Nagroda za cel krokow

Po osiagnieciu dziennego celu krokow szczescie postaci powinno zostac ustawione na 100.

### WF-16 Powiadomienia

Aplikacja powinna planowac przypomnienia po zatrzymaniu aplikacji oraz wyswietlac powiadomienia, gdy postac potrzebuje jedzenia, picia, czyszczenia, zabawy lub odpoczynku.

## 3.3 Wymagania niefunkcjonalne

### Wydajnosc

Aplikacja powinna aktualizowac stan gry raz na sekunde bez blokowania interfejsu uzytkownika.

### Niezawodnosc

Aplikacja powinna utrzymywac statystyki postaci w poprawnym zakresie od 0 do 100 tam, gdzie ma to zastosowanie.

### Uzytecznosc

Interfejs powinien byc prosty i zrozumialy. Uzytkownik powinien moc wykonywac akcje za pomoca widocznych przyciskow.

### Przenosnosc

Aplikacja powinna dzialac na urzadzeniach Android zgodnych z wymaganiami SDK projektu.

### Latwosc utrzymania

Kod powinien byc podzielony na osobne klasy odpowiedzialne za logike gry, interfejs, zapis danych, liczenie krokow, postep offline oraz powiadomienia.

## 3.4 Logiczna struktura danych

Glownym obiektem danych jest postac. Przechowuje ona:

- glod,
- nawodnienie,
- szczescie,
- zmeczenie,
- czystosc,
- wiek,
- wage.

Aplikacja przechowuje rowniez:

- aktualna liczbe krokow,
- poczatkowa liczbe krokow,
- dzienny cel krokow,
- informacje, czy cel zostal osiagniety,
- date dziennego celu,
- czas ostatniego zamkniecia aplikacji,
- informacje, czy jajko zostalo wyklute.

Wazne klasy:

| Klasa | Odpowiedzialnosc |
|---|---|
| `MainActivity` | Uruchamia aplikacje i laczy interfejs z logika. |
| `TamagotchiViewModel` | Przechowuje stan gry i steruje logika aplikacji. |
| `Character` | Przechowuje i zmienia statystyki postaci. |
| `CharacterStats` | Przekazuje statystyki postaci do interfejsu. |
| `CharacterTibimo` | Okresla nastroj, etap zycia i dymek potrzeby postaci. |
| `TamagotchiScreen` | Wyswietla glowny ekran aplikacji. |
| `StepsManager` | Odczytuje kroki z czujnika Androida. |
| `DailyStepGoalManager` | Zarzadza dziennym celem krokow. |
| `CharacterPreferences` | Zapisuje i odczytuje dane gry. |
| `OfflineProgressCalculator` | Oblicza zmiany statystyk podczas zamkniecia aplikacji. |
| `ReminderManager` | Zarzadza przypomnieniami i powiadomieniami. |

## 3.5 Bezpieczenstwo

Aplikacja przechowuje dane lokalnie na urzadzeniu. Nie wysyla danych uzytkownika na serwer. Program wymaga uprawnien Androida do rozpoznawania aktywnosci, wysylania powiadomien oraz planowania dokladnych alarmow.

Aplikacja powinna prosic o uprawnienia przed uzyciem funkcji, ktore ich wymagaja. Jezeli uzytkownik nie nada wymaganych uprawnien, liczenie krokow lub powiadomienia moga nie dzialac poprawnie.

---

## Kryteria akceptacji

- Aplikacja uruchamia sie i wyswietla ekran Tamagotchi.
- Animacja jajka dziala, a po jej zakonczeniu pojawia sie postac.
- Uzytkownik moze karmic, poic, bawic sie, czyscic i usypiac postac.
- Statystyki postaci sa widoczne i aktualizowane.
- Stan gry jest zapisywany i odtwarzany.
- Postep offline zmienia statystyki po powrocie do aplikacji.
- Liczenie krokow dziala, jezeli czujnik i uprawnienia sa dostepne.
- Dzienny cel krokow mozna zmienic w aplikacji.
- Osiagniecie dziennego celu krokow zwieksza szczescie postaci.
- Powiadomienia przypominaja uzytkownikowi o potrzebach postaci.

