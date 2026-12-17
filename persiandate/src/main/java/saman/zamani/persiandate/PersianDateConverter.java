package saman.zamani.persiandate;

import android.annotation.TargetApi;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Converts between {@link PersianDate} and the Java 8 time API ({@code java.time}).
 *
 * <p>{@code java.time} is available on Android 8.0 (API 26) and newer. On older devices, turn on
 * core library desugaring in your app to use this class. Kotlin users of kotlinx-datetime can
 * convert with {@code toJavaLocalDate()} / {@code toKotlinLocalDate()} and use this class.
 *
 * <p>{@link PersianDate} keeps its fields in the device's default time zone, so the
 * {@code LocalDate} and {@code LocalDateTime} methods use that zone too.
 *
 * <pre>{@code
 * PersianDate pDate = PersianDateConverter.fromLocalDate(LocalDate.of(2025, 6, 22));
 * pDate.getShYear(); // 1404
 * LocalDate gregorian = PersianDateConverter.toLocalDate(new PersianDate().initJalaliDate(1404, 4, 1));
 * }</pre>
 * Requested in #83.
 */
@TargetApi(26)
public final class PersianDateConverter {

  private PersianDateConverter() {
  }

  /**
   * @param date Gregorian date
   * @return PersianDate at the start of that day
   */
  public static PersianDate fromLocalDate(LocalDate date) {
    return new PersianDate()
        .initGrgDate(date.getYear(), date.getMonthValue(), date.getDayOfMonth());
  }

  /**
   * @param dateTime Gregorian date and time in the device's default time zone
   * @return PersianDate with the same date and time (seconds precision)
   */
  public static PersianDate fromLocalDateTime(LocalDateTime dateTime) {
    return new PersianDate().initGrgDate(dateTime.getYear(), dateTime.getMonthValue(),
        dateTime.getDayOfMonth(), dateTime.getHour(), dateTime.getMinute(), dateTime.getSecond());
  }

  /**
   * @param instant point on the timeline
   * @return PersianDate for that moment
   */
  public static PersianDate fromInstant(Instant instant) {
    return new PersianDate(instant.toEpochMilli());
  }

  /**
   * @param dateTime date and time in any zone
   * @return PersianDate for the same moment, shown in the device's default time zone
   */
  public static PersianDate fromZonedDateTime(ZonedDateTime dateTime) {
    return fromInstant(dateTime.toInstant());
  }

  /**
   * @param date PersianDate
   * @return Gregorian date
   */
  public static LocalDate toLocalDate(PersianDate date) {
    return LocalDate.of(date.getGrgYear(), date.getGrgMonth(), date.getGrgDay());
  }

  /**
   * @param date PersianDate
   * @return Gregorian date and time in the device's default time zone
   */
  public static LocalDateTime toLocalDateTime(PersianDate date) {
    return LocalDateTime.of(date.getGrgYear(), date.getGrgMonth(), date.getGrgDay(),
        date.getHour(), date.getMinute(), date.getSecond());
  }

  /**
   * @param date PersianDate
   * @return point on the timeline
   */
  public static Instant toInstant(PersianDate date) {
    return Instant.ofEpochMilli(date.getTime());
  }

  /**
   * @param date PersianDate
   * @param zone zone for the result
   * @return the same moment in the given zone
   */
  public static ZonedDateTime toZonedDateTime(PersianDate date, ZoneId zone) {
    return toInstant(date).atZone(zone);
  }
}
