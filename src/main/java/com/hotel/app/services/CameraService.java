package com.hotel.app.services;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamEvent;
import com.github.sarxos.webcam.WebcamListener;
import com.github.sarxos.webcam.ds.javacv.JavaCvDriver;
import org.springframework.stereotype.Service;
import java.awt.*;
import java.awt.image.BufferedImage;

@Service
public class CameraService {
    public BufferedImage capturePassport(){
        Webcam.setDriver(new JavaCvDriver());

        Webcam webcam = Webcam.getWebcams()
                .stream()
                .filter(cam -> cam.getName().contains("Integrated"))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No Integrated camera fond"));

        webcam.setViewSize(new Dimension(1280, 720));

        webcam.addWebcamListener(new WebcamListener() {
            @Override
            public void webcamOpen(WebcamEvent webcamEvent) {
                System.out.println("Camera opened");
            }

            @Override
            public void webcamClosed(WebcamEvent webcamEvent) {
                System.out.println("Camera closed");
            }

            @Override
            public void webcamDisposed(WebcamEvent webcamEvent) {
                System.out.println("Camera disposed");
            }

            @Override
            public void webcamImageObtained(WebcamEvent webcamEvent) {
                System.out.println("Document photo taken");
            }
        });

        webcam.open();
        BufferedImage image = webcam.getImage(); // taking the image
        webcam.close();

        return image;

    }
}
