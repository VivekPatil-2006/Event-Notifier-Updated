package com.example.eventapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Coordinator_security extends AppCompatActivity {

    private EditText p1, p2, p3, p4, p5, p6;
    private Button enterButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coordinator_security);

        p1 = findViewById(R.id.editTextText);
        p2 = findViewById(R.id.editTextText2);
        p3 = findViewById(R.id.editTextText3);
        p4 = findViewById(R.id.editTextText4);
        p5 = findViewById(R.id.editTextText5);
        p6 = findViewById(R.id.editTextText6);
        enterButton = findViewById(R.id.button);

        // Force dots instead of numbers
        setPasswordTransformation(p1, p2, p3, p4, p5, p6);

        // Add listeners for focus movement
        setEditTextListeners();

        // Handle button click
        enterButton.setOnClickListener(view -> {
            String enteredPassword = p1.getText().toString() +
                    p2.getText().toString() +
                    p3.getText().toString() +
                    p4.getText().toString() +
                    p5.getText().toString() +
                    p6.getText().toString();

            if (enteredPassword.equals("197678")) {
                startActivity(new Intent(Coordinator_security.this, viaCordinator.class));
                finish();
            } else {
                Toast.makeText(Coordinator_security.this, "Incorrect password. Try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setPasswordTransformation(EditText... editTexts) {
        for (EditText editText : editTexts) {
            editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
        }
    }

    private void setEditTextListeners() {
        addWatcher(p1, p2);
        addWatcher(p2, p3);
        addWatcher(p3, p4);
        addWatcher(p4, p5);
        addWatcher(p5, p6);

        // Handle backspace navigation
        addBackspaceHandler(p2, p1);
        addBackspaceHandler(p3, p2);
        addBackspaceHandler(p4, p3);
        addBackspaceHandler(p5, p4);
        addBackspaceHandler(p6, p5);
    }

    private void addWatcher(final EditText current, final EditText next) {
        current.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() == 1) {
                    next.requestFocus();
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void addBackspaceHandler(final EditText current, final EditText previous) {
        current.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                if (current.getText().toString().isEmpty()) {
                    previous.requestFocus();
                }
            }
            return false;
        });
    }
}
