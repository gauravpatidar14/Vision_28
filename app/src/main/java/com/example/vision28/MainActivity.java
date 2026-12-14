package com.example.vision28;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;
import com.example.vision28.adapter.MyFragmentPagerAdapter;
import com.example.vision28.interfaces.ListItem;
import com.example.vision28.model.GroupMonth;
import com.example.vision28.model.HeaderModel;
import com.example.vision28.model.Post;
import com.example.vision28.model.Work;
import com.google.android.material.tabs.TabLayout;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
  public static ArrayList<Post> listOld = new ArrayList<>();
  public static ArrayList<Post> listNew = new ArrayList<>();
  public static List<ListItem> groupedList2, farmList;
  public static ArrayList<GroupMonth> group = null;
  public static boolean isFirstTimeSavedSuccess = true;
  public static boolean isFilePermits = false;
  Button bt;
  Button btAdd;
  int d = 1;
  EditText et;
  RelativeLayout rel;
  public String ts;
  TextView tx;
  TextView tx_d;
  TextView tx_simplify;
  public static LoadList load;
  public static boolean isHindiUser = false;
  Post w;
  public String ws, uu;

  String updated;
  Gson gson;
  Type listType;
  List<Post> user;

  ArrayList<Post> user2List;
  ViewPager viewPager;
  TabLayout tabLayout;

  enum LoadList {
    Type1, Type2
  };

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);
    tabLayout = findViewById(R.id.tab_layout);
    viewPager = findViewById(R.id.view_pager);
    viewPager.setAdapter(new MyFragmentPagerAdapter(getSupportFragmentManager()));
    tabLayout.setupWithViewPager(viewPager);
    Gson gson = new Gson();
    Type listType = new TypeToken<ArrayList<Post>>() {
    }.getType();
    load = LoadList.Type2;
    // checkAndRequestStoragePermission();

    if (load == LoadList.Type2) {
      String filename2 = Environment.getExternalStorageDirectory() + "/Vision_Data/vision2.json";
      String data2 = readLocalStorageJsonFile(new File(filename2));
      ArrayList<Post> user2 = gson.fromJson(data2, listType);
      listNew = user2;
      List<ListItem> list2 = groupItemsByMonth(listNew);
      groupedList2 = list2;
    }
    /*
     * ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.RIGHT) {
     * 
     * @Override public boolean onMove(@NonNull RecyclerView recyclerView,
     * 
     * @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) { return false; // Drag-and-drop is disabled }
     * 
     * @Override public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) { int position = viewHolder.getBindingAdapterPosition();
     * 
     * if (position != RecyclerView.NO_POSITION) { groupedList2.remove(position); adp.notifyItemRemoved(position); } } };
     * 
     * new ItemTouchHelper(swipeCallback).attachToRecyclerView(rec);
     */
  }

  public String contentInGroupedList(List<ListItem> groupItems, int position) {
    StringBuilder sb = new StringBuilder();
    int type = groupItems.get(position).getItemType();
    if (type >= 0)
      sb.append(type + "");
    return sb.toString();
  }

  public String contentInGroupedListFull(List<ListItem> groupItems, int position) {
    StringBuilder sb = new StringBuilder();
    int type = groupItems.get(position).getItemType();
    if (type == ListItem.TYPE_HEADER) {
      HeaderModel hm = (HeaderModel) (groupItems.get(position));
      sb.append(hm.getMonthTitle());
    } else {
      Post pp = (Post) (groupItems.get(position));
      sb.append(pp.getDate());
    }

    return sb.toString();
  }

  public String getHindiLocaleDate() {
    LocalDate today = LocalDate.now();
    Locale hindiLocale = Locale.forLanguageTag("hi-IN");
    DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)
        .withLocale(hindiLocale);

    String hindiDate = today.format(formatter);
    return hindiDate;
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
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    LocalDateTime dateTime = LocalDateTime.now();
    String formattedDate = dateTime.format(formatter);
    Toast.makeText(this, formattedDate, Toast.LENGTH_SHORT).show();
    writeDataToFile(wName);
  }

  public void writeDataToFile(String wName) {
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
        List<ListItem> tempList = groupItemsByMonth(user2List);
        saveListToStorage();
      }
    }
  }

  public void firstTimeConfigFileSaveToStorage(String wName) {
    if (isPermissionGranted()) {
      DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd,yyyy");
      String formattedDate = LocalDateTime.now().format(dateFormatter);
      DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
      String formattedTime = LocalDateTime.now().format(timeFormatter);
      String f2 = Environment.getExternalStorageDirectory() + "/Vision_Data/vision2.json";
      Gson gson = new Gson();
      Type listType = new TypeToken<ArrayList<Post>>() {
      }.getType();

      if (user2List == null)
        user2List = new ArrayList<Post>();
      if (wName != null && wName.trim().length() > 0) {
        Post ppp = new Post(formattedDate, formattedTime, wName);
        if (user2List != null) {
          user2List.add(ppp);
          List<ListItem> tempList = groupItemsByMonth(user2List);
          // adp.updateList(tempList);
          // adp.notifyDataSetChanged();
          saveListToStorage();
        }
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
      openAddWorkDialog();
    } else if (item.getItemId() == R.id.action_notification) {
      Intent I = new Intent(getBaseContext(), SecondActivity.class);
      startActivity(I);
    } else if (item.getItemId() == R.id.action_search) {
      Intent I = new Intent(getBaseContext(), SearchActivity.class);
      startActivity(I);
    }
    return true;
  }

  public void openAddWorkDialog() {

    LayoutInflater inflater = getLayoutInflater();
    View dialogView = inflater.inflate(R.layout.layout_input, null);
    EditText etInput = dialogView.findViewById(R.id.et);
    ImageButton btnSubmit = dialogView.findViewById(R.id.bt_add);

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

  public void checkAndRequestStoragePermission() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      if (!Environment.isExternalStorageManager()) {
        try {
          Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
          intent.setData(Uri.parse("package:" + getPackageName()));
          startActivity(intent);
        } catch (Exception e) {
          Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
          startActivity(intent);
        }
      } else {
        isFilePermits = true;
      }
    }
  }

  public boolean isPermissionGranted() {
    return isFilePermits;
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
          isFirstTimeSavedSuccess = true;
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
