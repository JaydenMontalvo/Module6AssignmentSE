package com.example.csc325_firebase_webview_auth.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.util.Duration;

import java.io.IOException;

public class SplashController {

    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        progressBar.setProgress(0);

        // Animate progress bar over 2.5 seconds then go to Login
        String[] messages = {"Initializing...", "Connecting to Firebase...", "Loading resources...", "Ready!"};
        double[] values = {0.0, 0.35, 0.70, 1.0};

        Timeline timeline = new Timeline();
        for (int i = 0; i < values.length; i++) {
            final int idx = i;
            KeyFrame kf = new KeyFrame(Duration.millis(600 * (i + 1)), e -> {
                progressBar.setProgress(values[idx]);
                statusLabel.setText(messages[idx]);
            });
            timeline.getKeyFrames().add(kf);
        }

        // After animation ends, switch to Login
        timeline.setOnFinished(e -> {
            try {
                Thread.sleep(300);
            } catch (InterruptedException ignored) {}
            Platform.runLater(() -> {
                try {
                    App.setRoot("/files/Login.fxml");
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });
        });

        timeline.play();
    }
}
