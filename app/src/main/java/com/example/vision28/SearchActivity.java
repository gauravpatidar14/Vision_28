package com.example.vision28;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.vision28.adapter.RecAdapter;
import com.example.vision28.interfaces.ListItem;
import com.example.vision28.model.HeaderModel;
import com.example.vision28.model.Post;
import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {
  RecyclerView recyclerView;
  RecAdapter adapter;
  EditText et_search;
  String updatedValue;
  ArrayList<Post> searchList;
  List<ListItem> groupedList;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.layout_search);
    recyclerView = findViewById(R.id.rec_search);
    et_search = findViewById(R.id.et_search);
    recyclerView.setLayoutManager(new LinearLayoutManager(this));
    et_search.addTextChangedListener(new TextWatcher() {
      @Override
      public void beforeTextChanged(CharSequence s, int start, int count, int after) {
      }

      @Override
      public void onTextChanged(CharSequence s, int start, int before, int count) {
      }

      @Override
      public void afterTextChanged(Editable s) {
        updatedValue = s.toString();
        Toast.makeText(getBaseContext(),updatedValue,Toast.LENGTH_SHORT).show();
       ArrayList<Post> searchList= searchByEventName(updatedValue);
       if(searchList!=null&&searchList.size()>0){
        List<ListItem> groupedList=groupItemsByMonth(searchList);
         adapter=new RecAdapter(getBaseContext(),searchList,groupedList);
         recyclerView.setAdapter(adapter);
       }
      }

    });
  }

  public ArrayList<Post> searchByEventName(String query) {
    ArrayList<Post> searchList = new ArrayList<>();
    for (Post p : MainActivity.listNew) {
      if (p.getEvent().toLowerCase().contains(query.toString().toLowerCase())) {
        searchList.add(p);
      }

    }
    return searchList;
  }

  public List<ListItem> groupItemsByMonth(ArrayList<Post> rawList) {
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
