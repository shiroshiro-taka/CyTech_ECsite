package com.example.CyTech_ECsite.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.CyTech_ECsite.model.SaleItem;
import com.example.CyTech_ECsite.service.SaleItemService;

@Controller
public class IndexController {

    private final SaleItemService saleItemService;

    public IndexController(SaleItemService saleItemService) {
        this.saleItemService = saleItemService;
    }

    @GetMapping("/")
    public String showIndex(Model model) {
        // 現在有効なセール商品を取得
        List<SaleItem> saleItems = saleItemService.getCurrentSaleItems();
        model.addAttribute("saleItems", saleItems);
        return "index"; 
    }
}
