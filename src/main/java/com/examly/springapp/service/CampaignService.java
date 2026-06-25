package com.examly.springapp.service;

import com.examly.springapp.model.Campaign;
import com.examly.springapp.model.CampaignStatus;
import com.examly.springapp.repository.CampaignRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CampaignService {

    @Autowired
    private CampaignRepository campaignRepository;

    public Campaign createCampaign(Campaign campaign) {
        campaign.setCreatedAt(LocalDateTime.now());
        campaign.setCurrentAmount(0.0);
        
        // Determine initial status based on deadline evaluation
        if (campaign.getDeadline() != null && campaign.getDeadline().isBefore(LocalDate.now())) {
            campaign.setStatus(CampaignStatus.EXPIRED);
        } else {
            campaign.setStatus(CampaignStatus.ACTIVE);
        }
        
        return campaignRepository.save(campaign);
    }

    public List<Campaign> getAllCampaigns(String category, String statusStr) {
        // Evaluate and update deadline status constraints across entries synchronously
        List<Campaign> all = campaignRepository.findAll();
        LocalDate today = LocalDate.now();
        boolean updatedAny = false;

        for (Campaign c : all) {
            if (c.getStatus() == CampaignStatus.ACTIVE) {
                if (c.getDeadline() != null && c.getDeadline().isBefore(today)) {
                    c.setStatus(CampaignStatus.EXPIRED);
                    campaignRepository.save(c);
                    updatedAny = true;
                }
            }
        }
        
        // Return filtered list depending on input parameters
        if (category != null && statusStr != null) {
            CampaignStatus status = CampaignStatus.valueOf(statusStr.toUpperCase());
            return campaignRepository.findByCategoryAndStatus(category, status);
        } else if (category != null) {
            return campaignRepository.findByCategory(category);
        } else if (statusStr != null) {
            CampaignStatus status = CampaignStatus.valueOf(statusStr.toUpperCase());
            return campaignRepository.findByStatus(status);
        }
        
        return updatedAny ? campaignRepository.findAll() : all;
    }

    public Optional<Campaign> getCampaignById(Long id) {
        Optional<Campaign> campaignOpt = campaignRepository.findById(id);
        if (campaignOpt.isPresent()) {
            Campaign c = campaignOpt.get();
            if (c.getStatus() == CampaignStatus.ACTIVE && c.getDeadline() != null && c.getDeadline().isBefore(LocalDate.now())) {
                c.setStatus(CampaignStatus.EXPIRED);
                campaignRepository.save(c);
            }
        }
        return campaignOpt;
    }

    public Campaign saveCampaign(Campaign campaign) {
        return campaignRepository.save(campaign);
    }
}