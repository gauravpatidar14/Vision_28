package com.example.vision28;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

public class SecondActivity extends AppCompatActivity {
  TextView tx_simplify;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_second);
    tx_simplify = findViewById(R.id.tx_second);
    tx_simplify.append("\n\n");
    if (MainActivity.load == MainActivity.LoadList.Type1) {
      for (int k = 0; k < MainActivity.listOld.size(); k++) {
        String n = MainActivity.listOld.get(k).getEvent();
        String d = MainActivity.listOld.get(k).getDate();
        String ds = d.substring(0, d.indexOf(","));
        String ag = getTimeAgo(d);
        tx_simplify.append(n + " •-> " + ds + " • " + ag + "\n");
      }
    } else {
      for (int k = 0; k < MainActivity.listNew.size(); k++) {
        String n = MainActivity.listNew.get(k).getEvent();
        String d = MainActivity.listNew.get(k).getDate();
        String ds = d.substring(0, d.indexOf(","));
        String ag = getTimeAgo(d);
        tx_simplify.append(n + " •-> " + ds + " • " + ag + "\n");
      }
    }
  }

  public String getTimeAgo(String d) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd,yyyy",Locale.ENGLISH);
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