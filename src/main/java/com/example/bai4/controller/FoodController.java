package com.example.bai4.controller;

import com.example.bai4.model.Food;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/merchant/food")
public class FoodController {

    private static List<Food> inMemoryFoodDb = new ArrayList<>();

    // 1. Mở form thêm mới
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("food", new Food());
        return "food-add-form";
    }

    // 2. Xử lý lưu (POST)
    @PostMapping("/add")
    public String processAddFood(Food food,
                                 @RequestParam("image") MultipartFile file,
                                 RedirectAttributes redirectAttributes) {

        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng chọn ảnh!");
            return "redirect:/merchant/food/add";
        }

        try {
            String uploadDirPath = "E:/APP/TOMCAT/apache-tomcat-11.0.20/webapps/RikkeiFood_Temp/";
            File uploadDir = new File(uploadDirPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            // ==========================================
            // LOGIC BÀI 4: CHỐNG GHI ĐÈ BẰNG TIMESTAMP
            // ==========================================
            String originalName = file.getOriginalFilename();
            // Gắn số mili-giây hiện tại vào trước tên file
            String uniqueFileName = System.currentTimeMillis() + "_" + originalName;

            File destFile = new File(uploadDir, uniqueFileName);
            file.transferTo(destFile);

            // Lưu tên file duy nhất vào DB
            food.setImagePath(uniqueFileName);
            inMemoryFoodDb.add(food);

            // ==========================================
            // LOGIC BÀI 4: REDIRECT (CHỐNG LỖI F5)
            // ==========================================
            int savedIndex = inMemoryFoodDb.size() - 1; // Lấy ID (vị trí) của món vừa lưu

            // Dùng Flash Attribute để truyền thông báo thành công (chỉ sống 1 lần, F5 là mất)
            redirectAttributes.addFlashAttribute("message", "Thêm món ăn thành công!");

            // Redirect điều hướng trình duyệt sang GET /detail kèm theo ID
            return "redirect:/merchant/food/detail?id=" + savedIndex;

        } catch (IOException e) {
            redirectAttributes.addFlashAttribute("error", "Lưu file thất bại: " + e.getMessage());
            return "redirect:/merchant/food/add";
        }
    }

    // 3. Mở trang Chi tiết (GET)
    @GetMapping("/detail")
    public String showFoodDetail(@RequestParam("id") int id, Model model) {
        // Kiểm tra xem ID có hợp lệ không
        if (id >= 0 && id < inMemoryFoodDb.size()) {
            model.addAttribute("food", inMemoryFoodDb.get(id));
            return "food-detail";
        }
        // Nếu nhập ID vớ vẩn trên thanh URL, đá về trang thêm mới
        return "redirect:/merchant/food/add";
    }
}