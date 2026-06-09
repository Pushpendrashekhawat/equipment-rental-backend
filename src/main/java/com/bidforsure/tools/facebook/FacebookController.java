package com.bidforsure.tools.facebook;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
public class FacebookController {

    @Value("${webhook.whatsapp.verify-token}")
    private String whatsappVerifyToken;

    @GetMapping("/webhook/whatsapp")
    public ResponseEntity<String> verifyWebhook(
        @RequestParam("hub.mode") String mode,
        @RequestParam("hub.verify_token") String token,
        @RequestParam("hub.challenge") String challenge) {

        if ("subscribe".equals(mode) && whatsappVerifyToken.equals(token)) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @PostMapping("/webhook/whatsapp")
    public ResponseEntity<Void> receiveWebhook(@RequestBody String payload) {
        log.debug("WhatsApp webhook payload received: {}", payload);
        return ResponseEntity.ok().build();
    }
}
