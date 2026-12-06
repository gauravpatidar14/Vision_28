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
import com.example.vision28.interfaces.ListItem;
import com.example.vision28.model.GroupMonth;
import com.example.vision28.model.HeaderModel;
import com.example.vision28.model.Post;
import com.example.vision28.model.Work;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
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
  Post w;
  public String ws, uu;
  RecyclerView rec;
  RecAdapter adp;
  String updated;
  Gson gson;
  Type listType;
  List<Post> user;
  ArrayList<Post> user2List;

  enum LoadList {
    Type1, Type2
  };

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);

    rec = findViewById(R.id.rec);
    rel = findViewById(R.id.rel);
    tx_simplify = findViewById(R.id.tx_simplify);
    rec.setLayoutManager(new LinearLayoutManager(this));
    Gson gson = new Gson();
    Type listType = new TypeToken<ArrayList<Post>>() {
    }.getType();
    LoadList load = LoadList.Type2;

    if (load == LoadList.Type1) {
      String filename = Environment.getExternalStorageDirectory() + "/Vision_Data/vision1.json";
      String data = readLocalStorageJsonFile(new File(filename));
      ArrayList<Post> user = gson.fromJson(data, listType);

      List<ListItem> list1 = groupItemsByMonth(user);
Toast.makeText(this,user.size()+":"+list1.size(),Toast.LENGTH_SHORT).show();
      if (user != null) {
        adp = new RecAdapter(this, user,list1);
        rec.setAdapter(adp);
      }
    } else if (load == LoadList.Type2) {
      String filename2 = Environment.getExternalStorageDirectory() + "/Vision_Data/vision2.json";
      String data2 = readLocalStorageJsonFile(new File(filename2));
      ArrayList<Post> user2 = gson.fromJson(data2, listType);
      List<ListItem> list2 = groupItemsByMonth(user2);
      adp = new RecAdapter(this, user2,list2);
      if (user2 != null) {
        adp = new RecAdapter(this, user2,list2);
        rec.setAdapter(adp);
      }
    }
  }

  public List<ListItem> groupItemsByMonth(List<Post> rawList) {
    List<ListItem> groupedList = new ArrayList<>();
    String lastMonth = "";

    for (Post item : rawList) {
      String currentMonth = item.getDate().split(" ")[0];

      if (!currentMonth.equals(lastMonth)) {
       
        groupedList.add(new HeaderModel(currentMonth));
        lastMonth = currentMonth;
      }
      groupedList.add(item);
    }
    return groupedList;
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

  public String readLocalStorageJsonFile(File f) {

    try {
      BufferedReader reader = new BufferedReader(new FileReader(f));

      StringBuilder sb = new StringBuilder();
      String line;
      while ((line = reader.readLine()) != null) {
        sb.append(line);
      }
      reader.close();
      String jsonString = sb.toString();
      Gson gson = new Gson();
      Type listType = new TypeToken<ArrayList<Post>>() {
      }.getType();
      List<Post> user = gson.fromJson(jsonString, listType);
      return jsonString;
    } catch (Exception e) {

    }
    return null;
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
    DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd,yyyy");
    String formattedDate = LocalDateTime.now().format(dateFormatter);
    DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
    String formattedTime = LocalDateTime.now().format(timeFormatter);
    String f2 = Environment.getExternalStorageDirectory() + "/Vision_Data/vision2.json";
    String data2 = readLocalStorageJsonFile(new File(f2));
    Gson gson = new Gson();
    Type listType = new TypeToken<ArrayList<Post>>() {
    }.getType();
    user2List = gson.fromJson(data2, listType);
    if (user2List == null)
      user2List = new ArrayList<Post>();
    if (wName != null && wName.trim().length() > 0) {
      Post ppp = new Post(formattedDate, formattedTime, wName);
      if (user2List != null) {
        user2List.add(ppp);
        List<ListItem> tempList=groupItemsByMonth(user2List);
        adp.updateList(tempList);
        adp.notifyDataSetChanged();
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
    File file = new File(Environment.getExternalStorageDirectory() + "/Vision_Data/vision2.json");
    if (!file.exists()) {
      try {
        file.createNewFile();
        Gson gson = new Gson();
        Type listType = new TypeToken<ArrayList<Post>>() {
        }.getType();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
          gson.toJson(user2List, writer);
          Toast.makeText(getBaseContext(), "Json2 CREATED", 0).show();
        } catch (Exception e) {
          e.printStackTrace();
          Toast.makeText(getBaseContext(), e.getLocalizedMessage(), 0).show();
          return;
        }
      } catch (Exception e) {
        Toast.makeText(getBaseContext(), e.getLocalizedMessage(), 0).show();
      }
    } else
      try {
        if (user2List.size() > 0) {
          Gson gson = new Gson();
          try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            gson.toJson(user2List, writer);
            Toast.makeText(getBaseContext(), "Json2 UPDATED", 0).show();
          } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getBaseContext(), e.getLocalizedMessage(), 0).show();
            return;
          }
        }
      } catch (Exception e) {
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
