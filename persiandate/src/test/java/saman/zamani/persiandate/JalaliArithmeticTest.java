package saman.zamani.persiandate;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * Month and year arithmetic must follow the Jalali calendar (#85, #86).
 */
public class JalaliArithmeticTest {

  private static void assertJalali(int year, int month, int day, PersianDate date) {
    assertEquals(year + "/" + month + "/" + day,
        date.getShYear() + "/" + date.getShMonth() + "/" + date.getShDay());
  }

  @Test
  public void addMonthKeepsDayOfMonth_issue85() {
    assertJalali(1404, 5, 1, new PersianDate().initJalaliDate(1404, 4, 1).addMonths(1));
  }

  @Test
  public void addMonthsAcrossYear() {
    assertJalali(1405, 2, 15, new PersianDate().initJalaliDate(1404, 11, 15).addMonths(3));
    assertJalali(1406, 1, 10, new PersianDate().initJalaliDate(1404, 1, 10).addMonths(24));
  }

  @Test
  public void addMonthClampsToMonthLength() {
    assertJalali(1404, 7, 30, new PersianDate().initJalaliDate(1404, 6, 31).addMonth());
    assertJalali(1404, 12, 29, new PersianDate().initJalaliDate(1404, 11, 30).addMonth());
    assertJalali(1403, 12, 30, new PersianDate().initJalaliDate(1403, 11, 30).addMonth());
  }

  @Test
  public void subMonthToEsfandOfLeapYear_issue86() {
    // 1403 is a leap year, so Esfand 1403 has 30 days
    assertJalali(1403, 12, 30, new PersianDate().initJalaliDate(1404, 1, 31).subMonths(1));
    assertJalali(1403, 12, 30, new PersianDate().initJalaliDate(1404, 1, 30).subMonths(1));
    assertJalali(1403, 12, 29, new PersianDate().initJalaliDate(1404, 1, 29).subMonths(1));
  }

  @Test
  public void subMonthToEsfandOfNormalYear() {
    // 1404 is not a leap year, so Esfand 1404 has 29 days
    assertJalali(1404, 12, 29, new PersianDate().initJalaliDate(1405, 1, 31).subMonth());
  }

  @Test
  public void subMonthKeepsDayOfMonth() {
    assertJalali(1404, 1, 31, new PersianDate().initJalaliDate(1404, 2, 31).subMonth());
    assertJalali(1403, 10, 5, new PersianDate().initJalaliDate(1404, 1, 5).subMonths(3));
  }

  @Test
  public void yearsFromLeapDay() {
    assertJalali(1404, 12, 29, new PersianDate().initJalaliDate(1403, 12, 30).addYear());
    assertJalali(1402, 12, 29, new PersianDate().initJalaliDate(1403, 12, 30).subYear());
    assertJalali(1408, 12, 30, new PersianDate().initJalaliDate(1403, 12, 30).addYears(5));
  }

  @Test
  public void timeOfDayIsKept() {
    PersianDate date = new PersianDate().initJalaliDate(1404, 4, 1, 13, 45, 20).addMonth();
    assertJalali(1404, 5, 1, date);
    assertEquals(13, date.getHour());
    assertEquals(45, date.getMinute());
    assertEquals(20, date.getSecond());
  }

  @Test
  public void combinedAddDate() {
    // months first, then days, as before
    assertJalali(1405, 3, 2, new PersianDate().initJalaliDate(1404, 1, 31).addDate(1, 1, 2));
    assertJalali(1403, 11, 30, new PersianDate().initJalaliDate(1404, 1, 1).subDate(0, 1, 1));
  }

  @Test
  public void negativeValuesAreIgnoredAsBefore() {
    assertJalali(1404, 4, 1, new PersianDate().initJalaliDate(1404, 4, 1).addMonths(-1));
    assertJalali(1404, 4, 1, new PersianDate().initJalaliDate(1404, 4, 1).subMonths(-1));
  }

  @Test
  public void everyMonthStartPlusOneMonthIsNextMonthStart() {
    for (int year = 1390; year <= 1420; year++) {
      for (int month = 1; month <= 12; month++) {
        PersianDate date = new PersianDate().initJalaliDate(year, month, 1).addMonth();
        int nextYear = month == 12 ? year + 1 : year;
        int nextMonth = month == 12 ? 1 : month + 1;
        assertJalali(nextYear, nextMonth, 1, date);
        assertJalali(year, month, 1, date.subMonth());
      }
    }
  }
}
