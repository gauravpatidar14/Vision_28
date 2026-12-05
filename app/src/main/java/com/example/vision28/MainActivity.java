package com.example.vision28;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;
import android.util.DisplayMetrics;
import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.vision28.adapter.RecAdapter;
import com.example.vision28.model.GroupMonth;
import com.example.vision28.model.Post;
import com.example.vision28.model.Work;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
  public static ArrayList<Work> list = new ArrayList<>();
  public static ArrayList<GroupMonth> group = null;
  Button bt;
  Button btAdd;
  int d = 1;
  EditText et;
  RelativeLayout rel;
  public String ts;
  TextView tx;
  TextView tx_d;
  TextView tx_simplify;
  Work w;
  public String ws;
  RecyclerView rec;
  RecAdapter adp;
  String updated;
  Gson gson;
  Type listType;
  List<Post> user;  
  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);

    rec = findViewById(R.id.rec);
    rel = findViewById(R.id.rel);
    tx_simplify = findViewById(R.id.tx_simplify);
    rec.setLayoutManager(new LinearLayoutManager(this));

    tx_simplify.append("\n\n");
    Gson gson = new Gson();
    Type listType = new TypeToken<ArrayList<Post>>() {
    }.getType();
    // updated = gson.toJson(user);
    String data = readListFromStorage();
    ArrayList<Post> user = gson.fromJson(data, listType);
   if(user!=null) 
  {
    adp = new RecAdapter(this, user); 
    rec.setAdapter(adp);
    
  }
  }

  public void initJsonData() {
    Gson gson = new Gson();
    Type listType = new TypeToken<ArrayList<Post>>() {
    }.getType();

    String r = "[ {\"date\":\"Nov 21,2026\",\"time\":\"11:33 am\",\"event\":\"Wheat Drinking Daropada Kuva\"}";
    String r2 = ",{\"date\":\"Nov 23,2026\",\"time\":\"05:23 pm\",\"event\":\"Wheat Davai Sprinkler 7 Tanki\"}";
    String r3 = ",{\"date\":\"Nov 24,2026\",\"time\":\"01:00 pm\",\"event\":\"Garlic Drinking Daropada Kuva\"}";
    String r4 = ",{\"date\":\"Nov 25,2026\",\"time\":\"02:45 pm\",\"event\":\"Alsi Drinking Navakuva\"}";
    String r5 = ",{\"date\":\"Nov 30,2026\",\"time\":\"06:36 pm\",\"event\":\"Wheat Drinking Daropada Kuva\"}";
    String r6 = ",{\"date\":\"Dec 03,2026\",\"time\":\"05:34 pm\",\"event\":\"Garlic Drinking Daropada Kuva\"}]";
    List<Post> user = gson.fromJson(r + r2 + r3 + r4 + r5 + r6, listType);
    File f = new File(Environment.getExternalStorageDirectory() + "/Vision_Data/vision1.json");
    if (!f.exists()) {
      try {
        f.createNewFile();
        Toast.makeText(this, "file created in json", Toast.LENGTH_SHORT).show();
      } catch (Exception e) {
        e.printStackTrace();
        Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
      }
    }

    try {
      BufferedWriter br = new BufferedWriter(new FileWriter(f));
      String line;
      br.write(updated);
      br.flush();
      br.close();
      Toast.makeText(this, "WRITE SUCCESS", Toast.LENGTH_SHORT).show();
    } catch (Exception e) {
      e.printStackTrace();
      Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
    }
  }

  public String getTimeAgo(String d) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd,yyyy", Locale.ENGLISH);
    LocalDate ld = LocalDate.parse(d, formatter);
    LocalDate today = LocalDate.now();
    long daysBetween = ChronoUnit.DAYS.between(ld, today);
    if (daysBetween >= 0) {
      if (daysBetween == 0) {
        return "Today";
      } else if (daysBetween == 1) {
        return "Yesterday";
      }
    }
    return daysBetween + "D Ago";
  }

  public void readLocalStorageJsonFile() {
    String filename = Environment.getExternalStorageDirectory() + "/Vision_Data/vision1.json";
    try {
      BufferedReader reader = new BufferedReader(new FileReader(filename));

      StringBuilder sb = new StringBuilder();
      String line;
      while ((line = reader.readLine()) != null) {
        sb.append(line);
      }
      reader.close();
      String jsonString = sb.toString();
      Toast.makeText(this, jsonString, Toast.LENGTH_SHORT).show();
      Gson gson = new Gson();
      Type listType = new TypeToken<ArrayList<Post>>() {
      }.getType();
      List<Post> user = gson.fromJson(jsonString, listType);
      tx_simplify.append(user.get(0).getDate() + "\n");
      tx_simplify.append(getTimeAgo(user.get(0).getDate()));

    } catch (Exception e) {

    }
    // Toast.makeText(this, "" + jsonString, Toast.LENGTH_SHORT).show();
    // Convert JSON string back into ArrayList<Post>

    /*
     * if (agoList != null) agoList.clear(); for (Post u2 : user) { String ag = getTimeAgo(u2.getDate()); agoList.add(ag); } Toast.makeText(this, "" + agoList.size(), Toast.LENGTH_SHORT).show(); int d = 0; StringBuilder sb2 = new StringBuilder(); for (Post u : user) { String tp = agoList.get(d); sb2.append(u.getEvent() + " •> " + tp + "\n"); d++; } if (sb2.toString() != null) { tx_simplify.setText(sb2.toString()); } }
     * 
     */
  }

  public String loadJsonFromAssets(Context context, String fileName) {
    try {
      InputStream is = context.getAssets().open(fileName);
      int size = is.available();
      byte[] buffer = new byte[size];
      is.read(buffer);
      is.close();
      return new String(buffer, StandardCharsets.UTF_8);
    } catch (IOException e) {
      e.printStackTrace();
      tx_simplify.setText(e.getLocalizedMessage());
      return null;
    }
  }

  public void addWork(String wName) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd,yyyy hh:mm a");
    String formattedTimestamp = LocalDateTime.now().format(formatter);
    this.ts = formattedTimestamp;
    if (wName != null && wName.trim().length() > 0) {
      this.w = new Work(wName, this.ts);
      if (list != null) {
        list.add(this.w);
        // this may be updadate
        adp.notifyItemInserted(list.size());
        saveListToStorage();
      }
    }

  }

  @Override
  public boolean onCreateOptionsMenu(Menu menu) {
    super.onCreateOptionsMenu(menu);
    getMenuInflater().inflate(R.menu.menu_main, menu);
    return true;
  }

  @Override
  public boolean onOptionsItemSelected(MenuItem item) {
    super.onOptionsItemSelected(item);
    if (item.getItemId() == R.id.action_add) {
      Toast.makeText(this, "Menu Clicked", Toast.LENGTH_SHORT).show();
      openAddWorkDialog();
    } else if (item.getItemId() == R.id.action_notification) {
      Toast.makeText(this, "Notify Clicked", Toast.LENGTH_SHORT).show();
      Intent i = new Intent(this, SecondActivity.class);
      startActivity(i);
    }
    return true;
  }

  public String getAllWork() {
    if (list != null)
      list.clear();
    String s1 = readListFromStorage();      
    return null;
  }

  public void openAddWorkDialog() {

    LayoutInflater inflater = getLayoutInflater();
    View dialogView = inflater.inflate(R.layout.layout_input, null);

    EditText etInput = dialogView.findViewById(R.id.et);
    Button btnSubmit = dialogView.findViewById(R.id.bt_add);

    AlertDialog.Builder builder = new AlertDialog.Builder(this);
    builder.setView(dialogView);

    AlertDialog dialog = builder.create();

    DisplayMetrics metrics = getResources().getDisplayMetrics();
    int halfHeight = metrics.heightPixels / 4;
    btnSubmit.setOnClickListener(v -> {
      String userText = etInput.getText().toString().trim();
      if (userText != null && userText.trim().length() > 0) {
        // Toast.makeText(getBaseContext(), userText, Toast.LENGTH_SHORT).show();
        addWork(userText);
      } else
        Toast.makeText(getBaseContext(), "Enter Work Details", Toast.LENGTH_SHORT).show();

      dialog.dismiss();
    });

    dialog.show();
    dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, halfHeight);
  }

  public void saveListToStorage() {
    File file = new File(Environment.getExternalStorageDirectory() + "/Vision_Data/vision.txt");
    if (!file.exists()) {
      try {
        file.createNewFile();
        BufferedWriter br = new BufferedWriter(new FileWriter(file, true));
        br.append((CharSequence) (String
            .valueOf(list.get(0).getTimeStamp() + "\n" + list.get(0).getName() + "\n")));
        br.flush();
        br.close();
        Toast.makeText(getBaseContext(), "File Saved", 0).show();
        return;
      } catch (Exception e) {
        e.printStackTrace();
        Toast.makeText(getBaseContext(), e.getLocalizedMessage(), 0).show();
        return;
      }
    }
    try {
      if (list.size() > 0) {
        // this may be updated
        int j = list.size() - 1;
        BufferedWriter br2 = new BufferedWriter(new FileWriter(file, true));
        br2.append((CharSequence) (String.valueOf(list.get(j).getTimeStamp()) + "\n"
            + list.get(j).getName() + "\n"));
        br2.flush();
        br2.close();
        Toast.makeText(getBaseContext(), "File Saved", 0).show();
      }
    } catch (IOException e2) {
      Toast.makeText(getBaseContext(), "err:" + e2.getLocalizedMessage(), 0).show();
    }
  }

  public String readListFromStorage() {
    File file = new File(Environment.getExternalStorageDirectory() + "/Vision_Data/vision1.json");
    String string = null;
    if (!file.exists()) {
      return null;
    } else if (file.exists() && file.length() == 0) {
      Toast.makeText(this, "File Is Empty", Toast.LENGTH_SHORT).show();
      return null;
    } else {
      StringBuilder sb = new StringBuilder();
      try {
        BufferedReader br = new BufferedReader(new FileReader(file));
        while (true) {
          String s = br.readLine();
          if (s != null) {
            sb.append(String.valueOf(s) + "\n");
          } else {
            br.close();
            // Toast.makeText(getBaseContext(), sb.toString(), 0).show();
            string = sb.toString();
            return string;
          }
        }
      } catch (Exception e) {
        e.printStackTrace();
        Toast.makeText(getBaseContext(), e.getLocalizedMessage(), 0).show();
        return string;
      }
    }
  }
}
