package com.example.vision28.converter;

import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class FullMonthNameConverter {

  public static String getFullMonth(String shortMonth) {
    DateTimeFormatter parser = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);
    Month month = Month.from(parser.parse(shortMonth));
    return month.getDisplayName(TextStyle.FULL, Locale.ENGLISH);
  }
  public static String getFullHindiMonth(String shortMonth) {
    Locale hindiLocale = Locale.forLanguageTag("hi-IN");
    DateTimeFormatter parser2Hindi = DateTimeFormatter.ofPattern("MMM", hindiLocale);
    Month month = Month.from(parser2Hindi.parse(shortMonth));
    return month.getDisplayName(TextStyle.FULL, hindiLocale);
  }
}