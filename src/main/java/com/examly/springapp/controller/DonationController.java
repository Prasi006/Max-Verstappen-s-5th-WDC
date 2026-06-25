package com.examly.springapp.controller;

import com.examly.springapp.model.Donation;
import com.examly.springapp.service.DonationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
public class DonationController {

    @Autowired
    private DonationService donationService;

    @PostMapping("/{campaignId}/donations")
    public ResponseEntity<?> makeDonation(@PathVariable Long campaignId, @RequestBody Donation donation) {
        try {
            Donation createdDonation = donationService.makeDonation(campaignId, donation);
            return new ResponseEntity<>(createdDonation, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @GetMapping("/{campaignId}/donations")
    public ResponseEntity<List<Donation>> getDonationsForCampaign(@PathVariable Long campaignId) {
        List<Donation> donations = donationService.getDonationsByCampaignId(campaignId);
        return new ResponseEntity<>(donations, HttpStatus.OK);
    }
}