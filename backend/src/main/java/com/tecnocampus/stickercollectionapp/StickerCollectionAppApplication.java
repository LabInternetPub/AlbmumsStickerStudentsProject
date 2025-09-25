package com.tecnocampus.stickercollectionapp;

import com.tecnocampus.stickercollectionapp.config.RsaKeyProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@EnableConfigurationProperties(RsaKeyProperties.class)
@SpringBootApplication
public class StickerCollectionAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(StickerCollectionAppApplication.class, args);
    }

}
