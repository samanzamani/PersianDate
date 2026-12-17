package saman.zamani.persiandate;

import static org.junit.Assert.assertEquals;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.junit.Test;

public class PersianDateConverterTest {

  @Test
  public void fromLocalDate() {
    PersianDate date = PersianDateConverter.fromLocalDate(LocalDate.of(2025, 6, 22));
    assertEquals(1404, date.getShYear());
    assertEquals(4, date.getShMonth());
    assertEquals(1, date.getShDay());
    assertEquals(0, date.getHour());
  }

  @Test
  public void toLocalDate() {
    PersianDate date = new PersianDate().initJalaliDate(1403, 12, 30);
    assertEquals(LocalDate.of(2025, 3, 20), PersianDateConverter.toLocalDate(date));
  }

  @Test
  public void localDateTimeRoundTrip() {
    LocalDateTime dateTime = LocalDateTime.of(2024, 3, 20, 13, 45, 20);
    PersianDate date = PersianDateConverter.fromLocalDateTime(dateTime);
    assertEquals(1403, date.getShYear());
    assertEquals(1, date.getShMonth());
    assertEquals(1, date.getShDay());
    assertEquals(dateTime, PersianDateConverter.toLocalDateTime(date));
  }

  @Test
  public void instantRoundTrip() {
    Instant instant = Instant.ofEpochSecond(1_750_000_000L);
    assertEquals(instant, PersianDateConverter.toInstant(PersianDateConverter.fromInstant(instant)));
  }

  @Test
  public void zonedDateTimeKeepsTheMoment() {
    ZonedDateTime tehran = ZonedDateTime.of(2025, 6, 22, 10, 30, 0, 0, ZoneId.of("Asia/Tehran"));
    PersianDate date = PersianDateConverter.fromZonedDateTime(tehran);
    assertEquals(tehran.toInstant(), PersianDateConverter.toInstant(date));
    assertEquals(tehran, PersianDateConverter.toZonedDateTime(date, ZoneId.of("Asia/Tehran")));
  }

  @Test
  public void allDaysOfAYearMatchJavaTime() {
    LocalDate day = LocalDate.of(2024, 3, 20); // 1 Farvardin 1403
    for (int i = 0; i < 366; i++) {
      PersianDate date = PersianDateConverter.fromLocalDate(day);
      assertEquals(day, PersianDateConverter.toLocalDate(date));
      day = day.plusDays(1);
    }
  }
}
