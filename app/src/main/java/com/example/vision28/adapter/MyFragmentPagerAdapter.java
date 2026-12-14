package com.example.vision28.adapter;

import android.content.Context;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import com.example.vision28.fragments.FarmFragment;
import com.example.vision28.fragments.MoneyFragment;

public class MyFragmentPagerAdapter extends FragmentPagerAdapter {
  String pageTitles[] = { "Farm", "Money" };

  public MyFragmentPagerAdapter(FragmentManager fm) {
    super(fm);
  }

  @Override
  public Fragment getItem(int p) {
    if (p == 0)
      return new FarmFragment();
    else
      return new MoneyFragment();
  }

  @Override
  public int getCount() {
    return pageTitles.length;
  }

  @Override
  public CharSequence getPageTitle(int position) {
    return pageTitles[position];
  }
}
