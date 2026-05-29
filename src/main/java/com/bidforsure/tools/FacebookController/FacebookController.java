package com.bidforsure.tools.FacebookController;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
public class FacebookController {
    @GetMapping("/webhook/whatsapp")
    public ResponseEntity<String> verifyWebhook(
        @RequestParam("hub.mode") String mode,
        @RequestParam("hub.verify_token") String token,
        @RequestParam("hub.challenge") String challenge) {
        if ("subscribe".equals(mode) &&
            "offleet_verify_token".equals(token)) {
            return ResponseEntity.ok(challenge);
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
    }

    @PostMapping("/webhook/whatsapp")
    public ResponseEntity<Void> receiveWebhook(
        @RequestBody String payload) {
        System.out.println(payload);
        return ResponseEntity.ok().build();
    }
}
