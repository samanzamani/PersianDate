package saman.zamani.persiandate;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.text.ParseException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class CodeQualityFixesTest {

  private Locale savedLocale;

  @Before
  public void saveLocale() {
    savedLocale = Locale.getDefault();
  }

  @After
  public void restoreLocale() {
    Locale.setDefault(savedLocale);
  }

  @Test
  public void gregorianMonthLengthDoesNotDependOnToday() {
    // Used to read today's day of month, so on the 29th to 31st February rolled into March.
    PersianDate d = new PersianDate().initGrgDate(2024, 1, 31);
    assertEquals(29, d.getGrgMonthLength(2024, 2));
    assertEquals(28, d.getGrgMonthLength(2025, 2));
    assertEquals(30, d.getGrgMonthLength(2025, 4));
    assertEquals(31, d.getGrgMonthLength(2025, 12));
  }

  @Test
  public void twelveHourClock() {
    PersianDate d = new PersianDate();
    assertEquals(12, d.get12FormatHour(0));
    assertEquals(1, d.get12FormatHour(1));
    assertEquals(12, d.get12FormatHour(12));
    assertEquals(1, d.get12FormatHour(13));
    assertEquals(11, d.get12FormatHour(23));
    assertEquals("12", PersianDateFormat.format(
        new PersianDate().initJalaliDate(1404, 1, 1, 0, 5, 0), "g"));
  }

  @Test
  public void otherCalendarLocalesStillGiveGregorianFields() {
    for (Locale locale : new Locale[]{new Locale("th", "TH"), new Locale("ja", "JP", "JP")}) {
      Locale.setDefault(locale);
      PersianDate d = new PersianDate().initGrgDate(2025, 3, 21, 10, 0, 0);
      PersianDate copy = new PersianDate(d.getTime());
      assertEquals(2025, copy.getGrgYear());
      assertEquals(1404, copy.getShYear());
      assertEquals(1, copy.getShMonth());
      assertEquals(1, copy.getShDay());
      PersianDate withLocale = new PersianDate(d.getTime()).setLocal(locale);
      assertEquals(2025, withLocale.addDay().getGrgYear());
    }
  }

  @Test
  public void setShMonthKeepsFieldsAndTimeInStep() {
    PersianDate d = new PersianDate().initJalaliDate(1404, 1, 31);
    d.setShMonth(12);
    assertEquals(1404, d.getShYear());
    assertEquals(12, d.getShMonth());
    assertEquals(29, d.getShDay());
    assertSameMoment(new PersianDate().initJalaliDate(1404, 12, 29), d);

    PersianDate e = new PersianDate().initJalaliDate(1403, 12, 30);
    e.setShYear(1404);
    assertEquals(29, e.getShDay());
    assertSameMoment(new PersianDate().initJalaliDate(1404, 12, 29), e);
  }

  @Test
  public void setGrgMonthKeepsFieldsAndTimeInStep() {
    PersianDate d = new PersianDate().initGrgDate(2025, 1, 31);
    d.setGrgMonth(2);
    assertEquals(2, d.getGrgMonth());
    assertEquals(28, d.getGrgDay());
    assertSameMoment(new PersianDate().initGrgDate(2025, 2, 28), d);

    PersianDate e = new PersianDate().initGrgDate(2024, 2, 29);
    e.setGrgYear(2025);
    assertEquals(28, e.getGrgDay());
    assertSameMoment(new PersianDate().initGrgDate(2025, 2, 28), e);
  }

  @Test
  public void beforeAndAfterOnEqualDates() {
    PersianDate a = new PersianDate().initJalaliDate(1404, 5, 1);
    PersianDate b = new PersianDate().initJalaliDate(1404, 5, 1);
    PersianDate later = new PersianDate().initJalaliDate(1404, 5, 2);
    assertFalse(a.before(b));
    assertFalse(a.after(b));
    assertTrue(a.after(later));   // the input is after this date
    assertTrue(later.before(a));  // the input is before this date
    assertFalse(a.before(later));
  }

  @Test
  public void equalsHashCodeAndComparable() {
    PersianDate a = new PersianDate().initJalaliDate(1404, 5, 1, 10, 0, 0);
    PersianDate b = new PersianDate().initGrgDate(2025, 7, 23, 10, 0, 0);
    PersianDate c = new PersianDate().initJalaliDate(1404, 5, 2, 10, 0, 0);
    assertTrue(a.equals((Object) b));
    assertEquals(a.hashCode(), b.hashCode());
    assertNotEquals(a, c);
    assertFalse(a.equals((Object) "1404/05/01"));
    Set<PersianDate> set = new HashSet<>(Arrays.asList(a, b, c));
    assertEquals(2, set.size());
    TreeSet<PersianDate> sorted = new TreeSet<>(Arrays.asList(c, a));
    assertEquals(a.getTime(), sorted.first().getTime());
  }

  @Test
  public void staticLeapHelpersMatchInstanceOnes() {
    PersianDate d = new PersianDate();
    for (int y = 1300; y <= 1500; y++) {
      assertEquals(d.isLeap(y), PersianDate.isJalaliLeap(y));
    }
    assertTrue(PersianDate.isGrgLeap(2000));
    assertFalse(PersianDate.isGrgLeap(1900));
    assertTrue(PersianDate.isGrgLeap(2024));
    assertFalse(PersianDate.isGrgLeap(2025));
  }

  @Test
  public void monthDaysMatchesMonthLength() {
    PersianDate d = new PersianDate();
    for (int y = 1400; y <= 1410; y++) {
      for (int m = 1; m <= 12; m++) {
        assertEquals(d.getMonthLength(y, m), d.getMonthDays(y, m));
      }
    }
  }

  @Test
  public void monthListCannotChangeTheObject() {
    PersianDate d = new PersianDate().initJalaliDate(1404, 1, 1);
    String[] list = d.monthList();
    list[0] = "changed";
    assertEquals("فروردین", d.monthName());
    String[] finglish = d.monthList(PersianDate.Dialect.FINGLISH);
    finglish[0] = "changed";
    assertEquals("Farvardin", d.monthList(PersianDate.Dialect.FINGLISH)[0]);
  }

  @Test
  public void farsiDigitsArePersian() {
    PersianDate d = new PersianDate().initJalaliDate(1393, 9, 3);
    String text = PersianDateFormat.format(d, "Y/m/d", PersianDateFormat.PersianDateNumberCharacter.FARSI);
    assertEquals("۱۳۹۳/۰۹/۰۳", text);
    String instance = new PersianDateFormat("Y/m/d", PersianDateFormat.PersianDateNumberCharacter.FARSI).format(d);
    assertEquals(text, instance);
  }

  @Test
  public void staticAndInstanceFormatAgree() {
    PersianDate d = new PersianDate().initJalaliDate(1404, 7, 15, 18, 4, 9);
    String pattern = "a l j F Y H:i:s d g n m t w y z A L X C E P Q R";
    assertEquals(PersianDateFormat.format(d, pattern), new PersianDateFormat(pattern).format(d));
    assertEquals("Mehr 15 1404", PersianDateFormat.format(d, "P j Y"));
    assertEquals(new PersianDateFormat().format(d), PersianDateFormat.format(d, null));
  }

  @Test
  public void parseAcceptsPersianDigits() throws Exception {
    PersianDate d = new PersianDateFormat().parse("۱۴۰۴/۰۴/۰۱", "yyyy/MM/dd");
    assertEquals(1404, d.getShYear());
    assertEquals(4, d.getShMonth());
    assertEquals(1, d.getShDay());
  }

  @Test
  public void parseRejectsBadInputWithParseException() {
    String[] bad = {"14.4/04/01", "1404/0a/01", "1404/04"};
    for (String text : bad) {
      try {
        new PersianDateFormat().parse(text, "yyyy/MM/dd");
        fail("expected ParseException for " + text);
      } catch (ParseException expected) {
        // ok
      }
    }
  }

  private static void assertSameMoment(PersianDate expected, PersianDate actual) {
    assertEquals(expected.getTime(), actual.getTime());
    assertArrayEquals(
        new int[]{expected.getShYear(), expected.getShMonth(), expected.getShDay(),
            expected.getGrgYear(), expected.getGrgMonth(), expected.getGrgDay()},
        new int[]{actual.getShYear(), actual.getShMonth(), actual.getShDay(),
            actual.getGrgYear(), actual.getGrgMonth(), actual.getGrgDay()});
  }
}
