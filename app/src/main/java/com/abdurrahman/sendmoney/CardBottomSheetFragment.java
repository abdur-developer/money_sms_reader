package com.abdurrahman.sendmoney;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class CardBottomSheetFragment extends BottomSheetDialogFragment {


    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.bottom_sheet_cards, container, false);
        Button btnAddTransaction = view.findViewById(R.id.btnAddTransaction);
        EditText etMessage = view.findViewById(R.id.etMessage);
        Spinner spinner = view.findViewById(R.id.spinnerAccountType);
        btnAddTransaction.setOnClickListener(v -> {
            String message = etMessage.getText().toString();
            if (!message.isEmpty()) {
                SMSService.sendToServer(spinner.getSelectedItem().toString(), message, "input", getContext());
                dismiss();
            } else etMessage.setError("Please enter a message");
        });

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Bkash Personal", "Nagad Personal", "Rocket Personal"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        return view;
    }
}
