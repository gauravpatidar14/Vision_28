package com.example.vision28.model;


import com.example.vision28.interfaces.ListItem;

public class Post implements ListItem{

  private String date;
  private String time;
  private String event;

  public Post() {
  }

  public Post(String date, String time, String event) {
    super();
    this.date = date;
    this.time = time;
    this.event = event;
  }

  public String getDate() {
    return date;
  }

  public void setDate(String date) {
    this.date = date;
  }

  public String getEvent() {
    return event;
  }

  public void setEvent(String event) {
    this.event = event;
  }

  public String getTime() {
    return this.time;
  }

  public void setTime(String time) {
    this.time = time;
  }


    @Override
    public int getItemType() {
       return TYPE_ITEM;
    }
}
