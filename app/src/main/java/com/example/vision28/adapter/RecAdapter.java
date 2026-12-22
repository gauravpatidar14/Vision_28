package com.example.vision28.adapter;

import android.content.Context;
import android.os.Environment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.RecyclerView;
import com.example.vision28.MainActivity;
import com.example.vision28.R;
import com.example.vision28.adapter.RecAdapter.MonthViewHolder;
import com.example.vision28.adapter.RecAdapter.RecViewHolder;
import com.example.vision28.converter.FullMonthNameConverter;
import com.example.vision28.interfaces.ListItem;
import com.example.vision28.model.HeaderModel;
import com.example.vision28.model.Post;
import com.example.vision28.model.Work;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DecimalStyle;
import java.time.format.FormatStyle;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
  public Context c;
  ArrayList<Post> list;
  List<ListItem> items;

  public RecAdapter(Context c, ArrayList<Post> list, List<ListItem> items) {
    this.c = c;
    this.list = list;
    this.items = items;
  }

  public static class RecViewHolder extends RecyclerView.ViewHolder {
    public TextView tx_work, tx_time, tx_date, tx_dayName;
    public TextView tx_ago;

    public RecViewHolder(View v) {
      super(v);
      tx_work = v.findViewById(R.id.tx);
      tx_time = v.findViewById(R.id.tx_time);
      tx_date = v.findViewById(R.id.tx_date);
      tx_dayName = v.findViewById(R.id.tx_day_name);
      tx_ago = v.findViewById(R.id.tx_ago);
    }
  }

  public void updateList(List<ListItem> updateList) {
    this.items = updateList;
  }

  public static class MonthViewHolder extends RecyclerView.ViewHolder {
    public TextView tx_month;

    public MonthViewHolder(View v) {
      super(v);
      tx_month = v.findViewById(R.id.tx_month);
    }

  }

  @Override
  public int getItemViewType(int position) {

    if (ListItem.TYPE_HEADER == items.get(position).getItemType())
      return ListItem.TYPE_HEADER;
    else
      return ListItem.TYPE_ITEM;
  }

  @Override
  public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup p, int viewType) {
    View v = null;
    if (viewType == ListItem.TYPE_HEADER) {
      v = LayoutInflater.from(c).inflate(R.layout.layout_month, p, false);
      return new RecAdapter.MonthViewHolder(v);
    } else {
      v = LayoutInflater.from(c).inflate(R.layout.layout_work_entry, p, false);
      return new RecAdapter.RecViewHolder(v);
    }
  }

  @Override
  public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
    if (holder instanceof MonthViewHolder) {
      MonthViewHolder hold2 = (MonthViewHolder) holder;
      HeaderModel model = (HeaderModel) items.get(position);
      String fullMonthName = null;
      fullMonthName = FullMonthNameConverter.getFullMonth(model.getMonthTitle());
      hold2.tx_month.setText(fullMonthName);
      // Toast.makeText(c, fullMonthName, Toast.LENGTH_SHORT).show();
    } else {
      RecViewHolder hold3 = (RecViewHolder) holder;
      Post pp = (Post) items.get(position);
      hold3.tx_work.setText(pp.getEvent());
      hold3.tx_ago.setText(getTimeAgo(pp.getDate()));
      hold3.tx_time.setText(pp.getTime());
      hold3.tx_date.setText(pp.getDate());
      hold3.tx_dayName.setText(getDayName(pp.getDate()));
    }
  }
  /*
   * if (holder instanceof RecViewHolder) { RecViewHolder hold1 = (RecViewHolder) holder; Post w = null; w = (Post) items.get(position); if (hold1.tx_work != null) { hold1.tx_work.setText(w.getEvent()); hold1.tx_time.setText(w.getTime()); hold1.tx_date.setText(w.getDate()); hold1.tx_day.setText(getDayName(w.getDate(), MainActivity.isHindiUser)); hold1.tx_ago.setText(getTimeAgo(w.getDate())); } }
   */

  @Override
  public int getItemCount() {
    return items.size();
  }

  public String getDayName(String dateString) {
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd,yyyy");
    LocalDate ld = LocalDate.parse(dateString, formatter);
    String dayNameShort = ld.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
    return dayNameShort;
    
  }

  public String getTimeAgo(String dateString) {
    
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd,yyyy");
    LocalDate ld = LocalDate.parse(dateString,formatter);
    LocalDate today = LocalDate.now();
    long daysBetween = ChronoUnit.DAYS.between(ld, today);
    Toast.makeText(c, "" + daysBetween, Toast.LENGTH_SHORT).show();
    if (daysBetween >= 0) {
      if (daysBetween == 0) {
        return "Today";
      } else if (daysBetween == 1) {
        return "Yesterday";
      }
    }
    return daysBetween + "D Ago";
  }

  public void removeEntryFromFile(Work w) {
    String cLine;
    String nLine;
    File file = new File(Environment.getExternalStorageDirectory() + "/Vision_Data/vision.txt");
    File temp = new File(
        Environment.getExternalStorageDirectory() + "/Vision_Data/vision_temp.txt");
    if (file.exists()) {
      try {
        BufferedReader br = new BufferedReader(new FileReader(file));
        BufferedWriter bw = new BufferedWriter(new FileWriter(temp, false));
        if (!temp.exists())
          temp.createNewFile();
        while ((cLine = br.readLine()) != null) {

          if (cLine.equals(w.getTimeStamp())) {
            bw.write("");
            cLine = br.readLine();
            if (cLine != null)
              bw.write("");
            while ((nLine = br.readLine()) != null) {
              bw.write(nLine);
              bw.newLine();
            }
            bw.flush();
            bw.close();
            br.close();
            Toast.makeText(c, "Del:" + cLine, Toast.LENGTH_SHORT).show();
            break;
          } else {
            bw.write(cLine);
            bw.newLine();
            Toast.makeText(c, "else", Toast.LENGTH_SHORT).show();

          }

        }
        bw.close();
        br.close();
      } catch (IOException e) {
        Toast.makeText(c, e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
      }
    }
    if (file.delete()) {
      Toast.makeText(c, "Original File Del Success", Toast.LENGTH_SHORT).show();
      if (temp.renameTo(file)) {
        Toast.makeText(c, "Rename Success", Toast.LENGTH_SHORT).show();
      } else {
        Toast.makeText(c, "Rename Failed", Toast.LENGTH_SHORT).show();
      }
    } else {
      Toast.makeText(c, "Original File Del Failed", Toast.LENGTH_SHORT).show();
    }
  }
  
}