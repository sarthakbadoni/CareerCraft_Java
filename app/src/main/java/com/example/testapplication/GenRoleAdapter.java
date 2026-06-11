package com.example.testapplication;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class GenRoleAdapter extends BaseAdapter {

    Context context;
    ArrayList<String> roles;

    public GenRoleAdapter(Context context, ArrayList<String> roles){
        this.context = context;
        this.roles = roles;
    }

    @Override
    public int getCount() {
        return roles.size();
    }

    @Override
    public Object getItem(int i) {
        return roles.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup parent) {

        if(view == null){

            view = LayoutInflater.from(context)
                    .inflate(R.layout.item_gen_role,parent,false);

        }

        TextView roleName =
                view.findViewById(R.id.roleName);

        roleName.setText(roles.get(i));

        return view;
    }
}