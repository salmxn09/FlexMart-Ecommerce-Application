package com.flexmart.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.flexmart.entity.SellerProfile;
import com.flexmart.service.SellerAdminService;

@RestController
@RequestMapping("/api/admin/sellers")
@PreAuthorize("hasRole('ADMIN')")
public class SellerAdminController {

    private final SellerAdminService sellerAdminService;

    public SellerAdminController(
            SellerAdminService sellerAdminService) {
        this.sellerAdminService = sellerAdminService;
    }

    @GetMapping("/pending")
    public List<SellerProfile> getPendingSellers() {
        return sellerAdminService.getPendingSellers();
    }

    @PutMapping("/{id}/approve")
    public SellerProfile approveSeller(@PathVariable Long id) {
        return sellerAdminService.approveSeller(id);
    }

    @PutMapping("/{id}/reject")
    public SellerProfile rejectSeller(@PathVariable Long id) {
        return sellerAdminService.rejectSeller(id);
    }
}