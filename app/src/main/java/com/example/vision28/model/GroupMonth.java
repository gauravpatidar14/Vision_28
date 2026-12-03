package com.example.vision28.model;

public class GroupMonth {
  public static final int MONTH_HEADER_TYPE = 0;
  public static final int MONTH_ITEM_TYPE = 1;
  public int itemType;
  public String monthTitle;
  public Work data;

  public GroupMonth(int type, String name) {
    this.itemType = type;
    this.monthTitle = name;
  }

  public GroupMonth(int type, Work data) {
    this.itemType = type;
    this.data = data;
  }

  public int getType() {
    return this.itemType;
  }

  public void setType(int type) {
    this.itemType = type;
  }

  public String getMonthTitle() {
    return monthTitle;
  }

  public void setMonthTitle(String monthTitle) {
    this.monthTitle = monthTitle;
  }

  public Work getData() {
    return data;
  }

  public void setData(Work data) {
    this.data = data;
  }
}
