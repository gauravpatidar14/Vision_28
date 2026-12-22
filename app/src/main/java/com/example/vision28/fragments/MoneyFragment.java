package com.example.vision28.fragments;

import com.example.vision28.R;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.vision28.MainActivity;
import com.example.vision28.adapter.RecAdapter;
import com.example.vision28.interfaces.ListItem;
import com.example.vision28.model.HeaderModel;
import com.example.vision28.model.Post;
import java.util.ArrayList;
import java.util.List;

public class MoneyFragment extends Fragment {
  RecyclerView rec;
  RecAdapter adp;
  ArrayList<Post> moneyList;
  List<ListItem> groupedList;

  @Override
  public View onCreateView(LayoutInflater inflater, ViewGroup container,
      Bundle savedInstanceState) {
    View v = inflater.inflate(R.layout.layout_fragment_farm, container, false);
    rec = v.findViewById(R.id.rec);
    rec.setLayoutManager(new LinearLayoutManager(getContext()));
    moneyList = getMoneyList();
    groupedList = groupItemsByMonth(moneyList);
    adp = new RecAdapter(getContext(), moneyList, groupedList);
    rec.setAdapter(adp);
    return v;
  }

  public ArrayList<Post> getMoneyList() {
    ArrayList<Post> moneyList = new ArrayList<>();
    for (Post p : MainActivity.listNew) {
      if (p.getEvent().toString().contains("Rs.") || p.getEvent().toString().contains("₹"))
        moneyList.add(p);
    }
    return moneyList;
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
}
