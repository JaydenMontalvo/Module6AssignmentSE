package com.example.csc325_firebase_webview_auth.view;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        errorLabel.setText("");

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter your email and password.");
            return;
        }

        // Firebase Admin SDK does not support password-based sign-in server-side.
        // We verify the user exists; in a real app you'd use the Firebase REST API
        // or Firebase Client SDK to authenticate with email/password.
        try {
            UserRecord userRecord = App.fauth.getUserByEmail(email);
            // User found — proceed to main app
            System.out.println("Signed in as: " + userRecord.getDisplayName());
            App.setRoot("/files/AccessFBView.fxml");
        } catch (FirebaseAuthException ex) {
            errorLabel.setText("No account found with that email. Please register.");
        } catch (IOException ex) {
            ex.printStackTrace();
            errorLabel.setText("Navigation error.");
        }
    }

    @FXML
    private void goToRegister() {
        try {
            App.setRoot("/files/Register.fxml");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}
