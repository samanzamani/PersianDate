# Persian Date(Jalali)
[![forthebadge](https://forthebadge.com/images/badges/built-for-android.svg)](https://forthebadge.com)
[![forthebadge](https://forthebadge.com/images/badges/built-with-love.svg)](https://forthebadge.com)
<br/>
[![platform](https://img.shields.io/badge/platform-Android-yellow.svg)](https://www.android.com)
[![](https://jitpack.io/v/samanzamani/PersianDate.svg)](https://jitpack.io/#samanzamani/PersianDate)
[![Android Arsenal](https://img.shields.io/badge/Android%20Arsenal-PersianDate-brightgreen.svg?style=flat)](https://android-arsenal.com/details/1/6141)
[![Method and size](https://img.shields.io/badge/Methods%20and%20size-100%20|%2011%20KB-e91e63.svg)](http://www.methodscount.com/?lib=com.github.samanzamani.persiandate%3APersianDate%3A0.1)

# Install
## Gradle
Step 1.Add it in your root build.gradle at the end of repositories:
```groovy
allprojects {
    repositories {
        ...
        maven { url 'https://jitpack.io' }
    }
}
```
Step 2.Add the dependency
```groovy
dependencies {
    implementation 'com.github.samanzamani:PersianDate:1.8.0'
}
```
# what's new

### Next version (unreleased)
* Fix `getGrgMonthLength(year, month)`, which could return the wrong length when run on the 29th, 30th or 31st of a month.
* `PersianDate` now has `equals(Object)` and `hashCode()`, and implements `Comparable<PersianDate>`, so it works in `HashSet`, `HashMap`, `TreeSet` and `Collections.sort`.
* `PersianDateFormat.parse` accepts Persian (۱۴۰۴) and Arabic (١٤٠٤) digits.
* The static and instance `format` methods now share one code path and replace each key once.
* Small cleanups: `isJalaliLeap` and `isGrgLeap` no longer create a new object, `getMonthDays` uses `getMonthLength`, and the Gregorian fields are read with `GregorianCalendar`.

#### Breaking changes
Most code needs no change. These methods now behave differently:

| Method | Before | Now | How to migrate |
|---|---|---|---|
| `before(PersianDate)` | Returned `true` when both dates were equal | Returns `false` for equal dates. It is `true` only when the input date is before this date | For the old result use `!date.after(input)` |
| `get12FormatHour()` | Returned `0` at midnight (hour 0) | Returns `12`, like a 12-hour clock. The `g` format key shows `12` too | If you need `0`, check `getHour() == 0` |
| `setShMonth`, `setShYear`, `setGrgMonth`, `setGrgYear` | When the day did not exist in the new month (31 Farvardin to Esfand), the getters still showed day 31 while the real date had moved to the next month | The day becomes the last day of the new month (29 or 30 Esfand), and every getter matches `getTime()` | To move into the next month instead, use `addDays` after the change |
| `PersianDateFormat` with `FARSI` numbers | Used Arabic `٣` and `٩` for 3 and 9 | Uses Persian `۳` and `۹` | If you compared the output with strings that had `٣` or `٩`, update them |
| `PersianDateFormat.parse` | Threw `NumberFormatException` or `StringIndexOutOfBoundsException` for some bad input, such as `14.4` or a date shorter than the pattern | Throws `ParseException` | Catch `ParseException` |
| `monthList()` and `monthList(Dialect)` | Returned the object's own array, so changing it changed `monthName()` | Returns a copy | Nothing to do unless you changed the array on purpose |
| `equals(Object)` | Compared object identity | Two `PersianDate` objects for the same moment are equal | Use `==` if you need identity |

### version 1.8.0
* `addMonths`/`subMonths`/`addYears`/`subYears` now count months and years in the Jalali calendar. `1 Tir + 1 month` is `1 Mordad`, and when the target month is shorter the day becomes its last day (`31 Farvardin 1404 - 1 month` is `30 Esfand 1403`). [#85](https://github.com/samanzamani/PersianDate/issues/85) [#86](https://github.com/samanzamani/PersianDate/issues/86)
* Add `PersianDateConverter` for the Java 8 time API (`LocalDate`, `LocalDateTime`, `Instant`, `ZonedDateTime`). [#83](https://github.com/samanzamani/PersianDate/issues/83)
* Document how to convert a Jalali date to Gregorian. [#84](https://github.com/samanzamani/PersianDate/issues/84)
* Build updated to Gradle 9.9, Android Gradle Plugin 9.5 and compileSdk 37. The library still supports minSdk 14 and has no dependencies. [#89](https://github.com/samanzamani/PersianDate/pull/89)

### version 1.7.1
* Fix add/sub reported bug (Reported By [@Alireza-Jamali](https://github.com/Alireza-Jamali)). [#81](https://github.com/samanzamani/PersianDate/issues/81)
* Add new adds methods: `addWeeks`,`addDays`,`addMonths`,`addYears`,`addHours`,`addMinutes`,....
* Add new subs methods: `subsWeeks`,`subsDays`,`subsMonths`,`subsYears`,`subsHours`,`subsMinutes`,....
* Increase test coverage.

### version 1.6.1
* Add validation for set methods and Init methods (Reported By [@ahmad-shoja](https://github.com/ahmad-shoja)). [#77](https://github.com/samanzamani/PersianDate/pull/77)
* Add `isToday` method suggested by [AlirezaGhanbarinia](https://github.com/AlirezaGhanbarinia). [#75](https://github.com/samanzamani/PersianDate/pull/75)
* Add `getGrgMonthLength` methods for get Gregorian month length.
* Add `getGrgMonthName` methods for get Gregorian month name.
* Add new `getMonthName` method for get month name with month number.
* Increase test coverage.

### version 1.5.4
* Correction `H` and `g` keywords in `PersianDateFormat` class. [#71](https://github.com/samanzamani/PersianDate/pull/71)



## Let's convert some date :)

### Step 1

```java
PersianDate pdate = new PersianDate();
```

### Step 2

```java
PersianDateFormat pdformater = new PersianDateFormat();
pdformater.format(pdate);
```
[More example](#example)

## Convert Jalali (Shamsi) to Gregorian

```java
PersianDate pdate = new PersianDate().initJalaliDate(1404, 4, 1);
pdate.getGrgYear();  // 2025
pdate.getGrgMonth(); // 6
pdate.getGrgDay();   // 22
Date date = pdate.toDate();

// From a string
PersianDate parsed = new PersianDateFormat().parse("1404/04/01", "yyyy/MM/dd");

// Only the numbers
int[] grg = new PersianDate().jalali_to_gregorian(1404, 4, 1); // {2025, 6, 22}
```

## Convert Gregorian to Jalali (Shamsi)

```java
PersianDate pdate = new PersianDate().initGrgDate(2025, 6, 22);
pdate.getShYear();  // 1404
pdate.getShMonth(); // 4
pdate.getShDay();   // 1
```

## Java 8 time API (`java.time`)

`PersianDateConverter` converts to and from `LocalDate`, `LocalDateTime`, `Instant` and `ZonedDateTime`.
`java.time` needs Android 8.0 (API 26) or newer, or [core library desugaring](https://developer.android.com/studio/write/java8-support#library-desugaring) on older devices.

```java
PersianDate pdate = PersianDateConverter.fromLocalDate(LocalDate.of(2025, 6, 22)); // 1404/04/01
LocalDate gregorian = PersianDateConverter.toLocalDate(new PersianDate().initJalaliDate(1404, 4, 1));
```

From Kotlin with kotlinx-datetime, convert with `toJavaLocalDate()` first:

```kotlin
val pdate = PersianDateConverter.fromLocalDate(kotlinLocalDate.toJavaLocalDate())
```

***PersianDateNumberCharacter***
---
  Since v1.3.3 you can use `PersianDateNumberCharacter.FARSI` in `PersianDateFomrat` object.
  ```java
    PersianDate pDate = new PersianDate();
    PersianDateFormat pdformater1 = new PersianDateFormat();
    PersianDateFormat pdformater2 = new PersianDateFormat('y F j');
    PersianDateFormat pdformater3 = new PersianDateFormat('y F j',PersianDateNumberCharacter.FARSI); //return Farsi character
  ```
  Or
  ```java
    PersianDate pDate = new PersianDate();
    PersianDateFormat.format(pDate,'y F j');
    PersianDateFormat.format(pDate,'y F j',PersianDateNumberCharacter.FARSI); //return Farsi character
  ```

***PersianDate***
---
+ **PersianDate class methods**

| method        | description  |
| ------------- | -----|
| PersianDate(Long timestamp)      | make time with timestamp |
| PersianDate(DATE date)      |   Constractor for make PersianDate object from Date object  |
| setShYear(int year) |    Set Jalali year |
| setShMonth(int month) |    Set Jalali month |
| setShDay(int day) |    Set Jalali day |
| setGrgYear(int year) |    Set Gregorian year |
| setGrgMonth(int month) |    Set Gregorian month |
| setGrgDay(int day) |    Set Gregorian day |
| setHour(int hour) |    Set hour of day |
| setMinute(int minute) |    Set minute of day |
| setSecond(int second) |    Set second of day |
| getShYear() |    (int) return Jalali year |
| getShMonth() |    (int) return Jalali month |
| getShDay() |    (int) return Jalali day |
| getGrgYear() |    (int) return Gregorian year |
| getGrgMonth() |    (int) return Gregorian month |
| getGrgDay() |    (int) return Gregorian day |
| getHour() |    (int) return hour of day |
| getMinute() |    (int) return minute of day |
| getSecond() |    (int) return second of day |
| getTime() |    (Long) return timestamp |
| initGrgDate() |   init date from Gregorian |
| initJalaliDate() |   init date from Jalali |
| isLeap() |   Check Jalali year is leap (TRUE-FALSE) |
| grgIsLeap() |   Check Gregorian year is leap (TRUE-FALSE) |
| gregorian_to_jalali(int year, int month, int day) |  Convert  Gregorian to Jalali (return int[3]) |
| jalali_to_gregorian(int year, int month, int day) |  Convert  Jalali to Gregorian (return int[3]) |
| dayOfWeek() |   0-6 (0=sat) |
| getDayInYear() |   1-366 |
| dayName() |   شنبه-جمعه |
| monthName() |   فروردین-اسفند |
| getMonthDays() |   return month lenght |
| addDate() |   add some date to object (months and years in the Jalali calendar) |
| addMonths(int) / subMonths(int) |   add or subtract Jalali months |
| addYears(int) / subYears(int) |   add or subtract Jalali years |
| after(PersianDate dateInput) |   Compare 2 date (true=if input date after this) |
| before(PersianDate dateInput) |   Compare 2 date (true=if input date before this, false if equal) |
| equals(PersianDate dateInput) |   Compare 2 date (true=if input date equals this) |
| untilToday() |   Cal year,month,day until now |
| getDayuntilToday() |   Cal day until now |
| toDate |   convert to Date object |


***PersianDateFormat***
---
+ **PersianDate class methods for display and parse date**

| method        | description  |
| ------------- | -----|
| format()      | (String) Display date |
| parse(String date,String pattern)      | (PersianDate) Convert string Jalali date (1396-05-05 & 'yyyy-MM-dd') to Persiandate |
| parseGrg(String date,String pattern)      | (PersianDate) Convert string Gregorian date (1396-05-05 & 'yyyy-MM-dd') to Persiandate |
| format()      | (String) Display date |

+ **Item for parse date**

| String key        | Role  |
| ------------- | -----|
| yyyy      | Year (1396-2012-...) |
| MM      | Month number (12-01-02-...) |
| dd      | Day number (21-01-02-...) |
| HH      | Hour  (21-01-02-...) |
| mm      | Minute  (21-01-02-...) |
| ss      | Second  (21-01-02-...) |

+ **Pattern item for format date**

| Pattern key   | Role  |
| ------------- | -----|
| l      | Day name in week (شنبه و ....) |
| j      | Day number in month(1-10-20...) |
| F      | Month name (فروردین) |
| Y      | Year  (1396...) |
| H      | Hour in day |
| i      | Minutes in hour |
| s      | Second in minute |
| d      | day in month (01-02-21...) |
| g      | Hour in day 1-12 |
| n      | Month of year 1-12 |
| m      | Month of year 01-12 |
| t      | number day of month |
| w      | day in week 0-6 |
| y      | year with 2 digits |
| z      | Number of days (full) past the year |
| L      | Is leap year (0-1) |

# Example
```java
PersianDate pdate = new PersianDate();
PersianDateFormat pdformater1 = new PersianDateFormat('Y/m/d');
pdformater1.format(pdate);//1396/05/20

PersianDateFormat pdformater2 = new PersianDateFormat('y F j');
pdformater2.format(pdate);//۱۹ تیر ۹۶
```
