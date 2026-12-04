package com.example.vision28;

import android.app.Activity;
import android.os.Bundle;
import android.widget.TextView;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class SecondActivity extends Activity {
  TextView tx_simplify;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_second);
    tx_simplify = findViewById(R.id.tx_second);
    tx_simplify.append("\n\n");
    for (int k = 0; k < MainActivity.list.size(); k++) {
      String n = MainActivity.list.get(k).getName();
      String d = MainActivity.list.get(k).getDate();
      String ds = d.substring(0, d.indexOf(","));
      String ag = getTimeAgo(d);
      tx_simplify.append(n + " •-> " + ds + " • " + ag + "\n");

    }

  }

  public String getTimeAgo(String d) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d,yyyy", Locale.ENGLISH);
    LocalDate ld = LocalDate.parse(d, formatter);
    LocalDate today = LocalDate.now();
    long daysBetween = ChronoUnit.DAYS.between(ld, today);
    if (daysBetween >= 0) {
      if (daysBetween == 0) {
        return " now  ";
      }
    }
    return daysBetween + "D Ago";
  }

}