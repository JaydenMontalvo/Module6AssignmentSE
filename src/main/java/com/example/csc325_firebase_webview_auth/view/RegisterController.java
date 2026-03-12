package com.example.csc325_firebase_webview_auth.view;

import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class RegisterController {

    @FXML private TextField displayNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private TextField phoneField;
    @FXML private Label errorLabel;

    @FXML
    private void handleRegister() {
        String displayName = displayNameField.getText().trim();
        String email       = emailField.getText().trim();
        String password    = passwordField.getText();
        String phone       = phoneField.getText().trim();

        errorLabel.setText("");

        if (displayName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Name, email, and password are required.");
            return;
        }
        if (password.length() < 6) {
            errorLabel.setText("Password must be at least 6 characters.");
            return;
        }

        UserRecord.CreateRequest request = new UserRecord.CreateRequest()
                .setDisplayName(displayName)
                .setEmail(email)
                .setEmailVerified(false)
                .setPassword(password)
                .setDisabled(false);

        // Only add phone if provided
        if (!phone.isEmpty()) {
            request.setPhoneNumber(phone);
        }

        try {
            UserRecord userRecord = App.fauth.createUser(request);
            System.out.println("Registered user: " + userRecord.getUid());
            // Navigate to main app after successful registration
            App.setRoot("/files/AccessFBView.fxml");
        } catch (FirebaseAuthException ex) {
            errorLabel.setText("Registration failed: " + ex.getMessage());
        } catch (IOException ex) {
            ex.printStackTrace();
            errorLabel.setText("Navigation error.");
        }
    }

    @FXML
    private void goToLogin() {
        try {
            App.setRoot("/files/Login.fxml");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
