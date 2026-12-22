package com.example.vision28.model;

import com.example.vision28.interfaces.ListItem;

public class HeaderModel implements ListItem {
public String monthTitle;
    public HeaderModel(String monthTitle){
        this.monthTitle=monthTitle;
    }
    @Override
    public int getItemType() {
        return TYPE_HEADER;
    }
    public String getMonthTitle(){
        return monthTitle;
    }
}
