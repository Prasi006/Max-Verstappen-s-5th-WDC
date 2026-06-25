package com.examly.springapp.service;

import com.examly.springapp.model.Campaign;
import com.examly.springapp.model.CampaignStatus;
import com.examly.springapp.model.Donation;
import com.examly.springapp.repository.DonationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DonationService {

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private CampaignService campaignService;

    public Donation makeDonation(Long campaignId, Donation donation) {
        Campaign campaign = campaignService.getCampaignById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));

        if (campaign.getStatus() != CampaignStatus.ACTIVE) {
            throw new RuntimeException("Donations are only allowed on ACTIVE campaigns");
        }

        donation.setDonatedAt(LocalDateTime.now());
        donation.setCampaign(campaign);
        Donation savedDonation = donationRepository.save(donation);

        // Update real-time metric thresholds
        double newAmount = campaign.getCurrentAmount() + donation.getAmount();
        campaign.setCurrentAmount(newAmount);

        if (newAmount >= campaign.getGoalAmount()) {
            campaign.setStatus(CampaignStatus.COMPLETED);
        }

        campaignService.saveCampaign(campaign);
        return savedDonation;
    }

    public List<Donation> getDonationsByCampaignId(Long campaignId) {
        return donationRepository.findByCampaignId(campaignId);
    }
}